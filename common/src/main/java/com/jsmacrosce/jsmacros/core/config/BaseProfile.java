package com.jsmacrosce.jsmacros.core.config;

import org.slf4j.Logger;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.core.Core;
import com.jsmacrosce.jsmacros.core.event.EventDispatch;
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
import java.util.HashMap;
import java.util.Map;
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

    // Preserve an existing dependency (including a thread marked by the host)
    // when nested or overlapping deliveries release in either order.
    private final Map<Thread, Set<EventContainer<?>>> mainWaits = new HashMap<>();

    @DocletIgnore
    public void joinMain(Thread thread, EventContainer<?> owner) {
        synchronized (joinedThreadStack) {
            if (!mainWaits.containsKey(thread) && !joinedThreadStack.add(thread)) return;
            mainWaits.computeIfAbsent(thread, ignored -> new HashSet<>()).add(owner);
        }
    }

    @DocletIgnore
    public void leaveMain(Thread thread, EventContainer<?> owner) {
        synchronized (joinedThreadStack) {
            Set<EventContainer<?>> owners = mainWaits.get(thread);
            if (owners != null && owners.remove(owner) && owners.isEmpty()) {
                mainWaits.remove(thread);
                joinedThreadStack.remove(thread);
            }
        }
    }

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
            String name = event instanceof EventCustom custom ? custom.eventName : event.getEventName();
            dispatch(name, event);
            if (!runner.config.getOptions(CoreConfigV2.class).anythingIgnored.contains(name)) {
                dispatch("ANYTHING", event);
            }
        } finally {
            event.endDispatch();
        }
    }

    private void dispatch(String name, BaseEvent event) {
        for (IEventListener listener : runner.eventRegistry.getListeners(name)) {
            if (listener.joinRequested() && runner.eventRegistry.isJoinable(event)) {
                runJoinedEventListener(event, checkJoinedThreadStack(), listener);
            } else {
                // Third-party listeners can run synchronously on the raising thread.
                event.beginDelivery(null, false);
                try {
                    listener.dispatch(EventDispatch.direct(event, false));
                } finally {
                    event.endDelivery(null);
                }
            }
        }
    }

    protected void runJoinedEventListener(BaseEvent event, boolean joinedMain, IEventListener listener) {
        if (listener instanceof FJsMacros.ScriptEventListener script) {
            BaseScriptContext<?> ctx = script.getCtx();
            if (ctx != null && !ctx.isMultiThreaded() && ctx.getBoundThreads().contains(Thread.currentThread())) {
                throw new IllegalThreadStateException("Cannot join " + listener + " on its own context.");
            }
        }
        EventDispatch dispatch = new EventDispatch(event, true, joinedMain, listener,
                runner.config.getOptions(CoreConfigV2.class).maxLockTime);
        EventContainer<?> handle = listener.dispatch(dispatch);
        if (handle != null) handle.awaitDispatch();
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
