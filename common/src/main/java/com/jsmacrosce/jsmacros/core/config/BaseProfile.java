package com.jsmacrosce.jsmacros.core.config;

import org.slf4j.Logger;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.core.Core;
import com.jsmacrosce.jsmacros.core.EventLockWatchdog;
import com.jsmacrosce.jsmacros.core.event.BaseEvent;
import com.jsmacrosce.jsmacros.core.event.BaseEventRegistry;
import com.jsmacrosce.jsmacros.core.event.IEventListener;
import com.jsmacrosce.jsmacros.core.event.impl.EventCustom;
import com.jsmacrosce.jsmacros.core.event.impl.EventProfileLoad;
import com.jsmacrosce.jsmacros.core.event.impl.EventWrappedScript;
import com.jsmacrosce.jsmacros.core.language.BaseScriptContext;
import com.jsmacrosce.jsmacros.core.language.EventContainer;
import com.jsmacrosce.jsmacros.core.library.impl.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Manages a core's active profile and the event and library registries initialized for it.
 * @author Wagyourtail
 * @since 1.2.7
 */
@DocletCategory("Scripting/Configuration and Profiles")
public abstract class BaseProfile {
    /** Core associated with this profile. */
    public final Core<?, ?> runner;
    /** Logger supplied for this profile's diagnostics. */
    public final Logger LOGGER;
    /**
     * Threads joined during joined-main event dispatch, removed after their callbacks are awaited or interrupted.
     * This mutable set is neither a thread stack nor a record of all running threads.
     */
    public final Set<Thread> joinedThreadStack = Collections.synchronizedSet(new HashSet<>());

    /** Current profile name, or {@code null} until one is assigned; this name is used as the save key. */
    public String profileName;

    /**
     * Stores the supplied core and logger references; registry setup and profile loading are performed by {@code init(String)}.
     * @param runner core associated with this profile
     * @param logger logger for profile diagnostics
     */
    public BaseProfile(Core runner, Logger logger) {
        this.runner = runner;
        this.LOGGER = logger;
    }

    /** Reports a failure through this profile's error-handling implementation.
     * @param ex failure to report
     */
    public abstract void logError(Throwable ex);

    /**
     * Returns this profile's core event registry.
     * @return the registry
     * @since 1.2.2
     */
    @DocletIgnore
    @Deprecated
    public BaseEventRegistry getRegistry() {
        return runner.eventRegistry;
    }

    /**
     * Reports whether the current thread's joined-event stack permits joined dispatch.
     * @return {@code true} if joined dispatch is permitted for the current thread
     * @since 1.6.0
     */
    public abstract boolean checkJoinedThreadStack();

    /**
     * Loads the named profile, creating and persisting an empty profile when its name is absent from configuration.
     * @param profileName name of the profile to load or create
     * @since 1.0.9
     */
    public void loadOrCreateProfile(String profileName) {
        runner.eventRegistry.clearMacros();
        if (runner.config.getOptions(CoreConfigV2.class).profiles.containsKey(profileName)) {
            loadProfile(profileName);
        } else {
            runner.config.getOptions(CoreConfigV2.class).profiles.put(profileName, new ArrayList<>());
            loadProfile(profileName);
            runner.config.saveConfig();
        }
    }

    /**
     * Replaces registered script triggers with those stored for the named profile and fires its profile-load event.
     * Triggers are cleared even when no data exists.
     * @param pName name of the profile to load
     * @return {@code true} if profile data exists and was loaded; {@code false} otherwise
     * @since 1.5.0
     */
    protected boolean loadProfile(String pName) {
        runner.eventRegistry.clearMacros();
        final List<ScriptTrigger> rawProfile = runner.config.getOptions(CoreConfigV2.class).profiles.get(pName);
        if (rawProfile == null) {
            LOGGER.warn("profile \"" + pName + "\" does not exist or is broken/null");
            return false;
        }
        renameCurrentProfile(pName);
        for (ScriptTrigger rawmacro : rawProfile) {
            runner.eventRegistry.addScriptTrigger(rawmacro);
        }
        new EventProfileLoad(this, pName).trigger();

        return true;
    }

    /**
     * Saves the registered script triggers under the current profile name and persists the configuration.
     * @since 1.0.0
     */
    public void saveProfile() {
        runner.config.getOptions(CoreConfigV2.class).profiles.put(getCurrentProfileName(), runner.eventRegistry.getScriptTriggers());
        runner.config.saveConfig();
    }

    /**
     * Dispatches an event to its named listeners and, unless ignored, to {@code ANYTHING} listeners.
     * A listener is joined only when it requests joined handling and the event permits joining;
     * joined callbacks are awaited. A listener that does not request joining receives a read-only
     * delivery that dispatch does not wait for and cannot change the event.
     * @param event event to dispatch
     * @since 1.2.7
     */
    public void triggerEvent(BaseEvent event) {
        event.beginDispatch(Thread.currentThread());
        try {
            boolean joinedMain = checkJoinedThreadStack();
            boolean joinable = runner.eventRegistry.isJoinable(event);
            if (event instanceof EventCustom custom) {
                for (IEventListener macro : runner.eventRegistry.getListeners(custom.eventName)) {
                    if (macro.joinRequested() && joinable) {
                        runJoinedEventListener(event, joinedMain, macro);
                    } else {
                        triggerReadOnly(event, macro);
                    }
                }

                if (!runner.config.getOptions(CoreConfigV2.class).anythingIgnored.contains(custom.eventName)) {
                    for (IEventListener macro : runner.eventRegistry.getListeners("ANYTHING")) {
                        if (macro.joinRequested() && joinable) {
                            runJoinedEventListener(event, joinedMain, macro);
                        } else {
                            triggerReadOnly(event, macro);
                        }
                    }
                }
            } else {
                String eventName = event.getEventName();
                for (IEventListener macro : runner.eventRegistry.getListeners(eventName)) {
                    if (macro.joinRequested() && joinable) {
                        runJoinedEventListener(event, joinedMain, macro);
                    } else {
                        triggerReadOnly(event, macro);
                    }
                }

                if (!runner.config.getOptions(CoreConfigV2.class).anythingIgnored.contains(eventName)) {
                    for (IEventListener macro : runner.eventRegistry.getListeners("ANYTHING")) {
                        if (macro.joinRequested() && joinable) {
                            runJoinedEventListener(event, joinedMain, macro);
                        } else {
                            triggerReadOnly(event, macro);
                        }
                    }
                }
            }
        } finally {
            event.endDispatch();
        }
    }

    /** Runs a listener that did not request joined handling. The delivery is marked read-only for
     * synchronous third-party listeners; built-in listeners set their own marker around the actual
     * callback, which may run later on another thread. */
    private void triggerReadOnly(BaseEvent event, IEventListener macroListener) {
        event.beginDelivery(null, false);
        try {
            macroListener.trigger(event);
        } finally {
            event.endDelivery();
        }
    }

    protected void runJoinedEventListener(BaseEvent event, boolean joinedMain, IEventListener macroListener) {
        if (macroListener instanceof FJsMacros.ScriptEventListener) {
            BaseScriptContext<?> ctx = ((FJsMacros.ScriptEventListener) macroListener).getCtx();
            if (ctx != null && ctx.getBoundThreads().contains(Thread.currentThread()) && !ctx.isMultiThreaded()) {
                if (!macroListener.joinRequested()) {
                    ((FJsMacros.ScriptEventListener) macroListener).triggerInline(event);
                    return;
                }
                throw new IllegalThreadStateException("Cannot join " + macroListener + " on same context as it's creation.");
            }
        }
        EventContainer<?> t = macroListener.trigger(event);
        if (t == null) {
            return;
        }
        try {
            synchronized (t) {
                if (!t.isLocked()) return;
                t.setJoined(true);
                // A queued wait binds its thread when filtering begins. An earlier
                // delivery may still own the thread until then.
                if (joinedMain && t.getLockThread() != null) {
                    joinedThreadStack.add(t.getLockThread());
                }
                EventLockWatchdog.startWatchdog(t, macroListener, runner.config.getOptions(CoreConfigV2.class).maxLockTime);
                while (t.isLocked()) t.awaitLock(null);
            }
        } catch (InterruptedException interrupted) {
            // Once dispatch resumes, the listener must lose write access to this event.
            t.releaseLock();
            Thread.currentThread().interrupt();
        }
    }

    /** Initializes registries, then loads or creates the default profile.
     * @param defaultProfile name of the profile to load or create
     */
    public void init(String defaultProfile) {
        initRegistries();
        loadOrCreateProfile(defaultProfile);
    }

    /** Returns the current stored profile name.
     * @return current name, or {@code null} before one is assigned
     */
    public String getCurrentProfileName() {
        return profileName;
    }

    /** Assigns the current profile name without renaming a configured profile entry or persisting configuration.
     * @param profile new current profile name
     */
    public void renameCurrentProfile(String profile) {
        profileName = profile;
    }

    /**
     * Registers the core's default events and libraries during profile initialization. Override to register
     * additional entries; this initialization hook is not intended for script invocation.
     */
    protected void initRegistries() {
        runner.eventRegistry.addEvent("ANYTHING", true, true);
        runner.eventRegistry.addEvent(EventProfileLoad.class);
        runner.eventRegistry.addEvent(EventWrappedScript.class);

        runner.libraryRegistry.addLibrary(FJsMacros.class);
        runner.libraryRegistry.addLibrary(FFS.class);
        runner.libraryRegistry.addLibrary(FGlobalVars.class);
        runner.libraryRegistry.addLibrary(FReflection.class);
        runner.libraryRegistry.addLibrary(FRequest.class);
        runner.libraryRegistry.addLibrary(FTime.class);
        runner.libraryRegistry.addLibrary(FColor.class);
    }

}
