package com.jsmacrosce.jsmacros.core.language;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.core.Core;
import com.jsmacrosce.jsmacros.core.MethodWrapper;
import com.jsmacrosce.jsmacros.core.config.ScriptTrigger;
import com.jsmacrosce.jsmacros.core.event.BaseEvent;
import com.jsmacrosce.jsmacros.core.event.EventDispatch;
import com.jsmacrosce.jsmacros.core.extensions.Extension;
import com.jsmacrosce.jsmacros.core.library.BaseLibrary;
import com.jsmacrosce.jsmacros.core.service.EventService;

import java.io.File;
import java.nio.file.FileSystemException;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Base implementation for script-language integrations. Triggered scripts run on the runner's thread pool and their contexts are closed after execution unless kept alive.
 *
 * @param <U> language-specific runtime context type parameter
 * @param <T> script context type used by this language implementation
 * @since 1.1.3
 */
@DocletCategory("Scripting/Script Execution")
public abstract class BaseLanguage<U, T extends BaseScriptContext<U>> {
    protected final Core<?, ?> runner;
    /** The extension associated with this language implementation. */
    public final Extension extension;

    /** Prepares the worker before script execution. Hook failures follow the script's error and cleanup paths. */
    public Runnable preThread = () -> {
    };

    /** Stores the extension and runner references used by this language implementation.
     * @param extension extension associated with this language
     * @param runner core used for execution and library lookup
     */
    public BaseLanguage(Extension extension, Core<?, ?> runner) {
        this.runner = runner;
        this.extension = extension;
    }

    /** Schedules execution of a configured script trigger. The script file is resolved against the runner's macro folder when relative and checked for existence and regular-file status on the worker thread. The returned container is created before queuing and does not represent a script result; missing or directory paths disable the original trigger and are reported through {@code catcher} when supplied. Failures while copying the trigger or creating its context occur before queuing.
     * @param macro trigger configuration; its settings are copied for execution, while its enabled flag is disabled if the resolved file is missing or a directory
     * @param event triggering event, or {@code null}
     * @param then optional callback run after normal execution, or {@code null}; callback failures are logged directly
     * @param catcher optional handler for execution or file-check failures; failures thrown by it are logged
     * @return container holding the created context and its trigger lock
     */
    public final EventContainer<T> trigger(ScriptTrigger macro, BaseEvent event, Runnable then,
                                           Consumer<Throwable> catcher) {
        return trigger(macro, event, then, catcher, null);
    }

    @DocletIgnore
    public final EventContainer<T> trigger(ScriptTrigger macro, BaseEvent event, Runnable then,
                                           Consumer<Throwable> catcher, EventDispatch dispatch) {

        final ScriptTrigger staticMacro = macro.copy();
        final Thread ct = Thread.currentThread();
        final File file;
        if (macro.scriptFile.isAbsolute()) {
            file = macro.scriptFile.toFile();
        } else {
            file = runner.config.macroFolder.toPath().resolve(macro.scriptFile).toFile();
        }
        EventDispatch delivery = dispatch != null ? dispatch : EventDispatch.direct(event,
                event != null && staticMacro.joinRequested && runner.eventRegistry.isJoinable(event));
        EventContainer<T> ctx = new EventContainer<>(createContext(event, file));
        runner.threadPool.runTask(() -> {
            Thread t = Thread.currentThread();
            try {
                preThread.run();
                if (event == null) {
                    t.setName(String.format("RunScript:{\"creator\":\"%s\"}", ct.getName()));
                } else {
                    t.setName(String.format("Script:{\"trigger\":\"%s\", \"event\":\"%s\", \"file\":\"%s\"}", staticMacro.triggerType, staticMacro.event, staticMacro.scriptFile));
                }
                if (file.exists() && file.isFile()) {
                    if (!ctx.accept()) return;
                    if (event != null) event.beginDelivery(ctx, delivery.joined());
                    try {
                        exec(ctx, staticMacro, event);
                    } finally {
                        if (event != null) event.endDelivery(ctx);
                    }
                    try {
                        if (then != null) {
                            then.run();
                        }
                    } catch (Throwable e) {
                        runner.profile.logError(e);
                    }
                } else {
                    macro.enabled = false;
                    if (staticMacro.scriptFile == null) {
                        throw new RuntimeException("No script file was selected for trigger" + staticMacro.event + "!");
                    } else {
                        throw new FileSystemException("file \"" + file.getPath() + "\" does not exist or is a directory!");
                    }
                }
            } catch (Throwable e) {
                if (ctx.getCtx().isScriptStopException(e)) {
                    notifyStopped(ctx.getCtx(), then, null);
                } else {
                    try {
                        if (catcher != null) {
                            catcher.accept(e);
                        } else {
                            throw e;
                        }
                    } catch (Throwable f) {
                        runner.profile.logError(f);
                    }
                }
            } finally {
                ctx.getCtx().unbindThread(Thread.currentThread());

                if (event instanceof EventService && !ctx.getCtx().isScriptStopRequested()) {
                    runner.services.markCrashed(((EventService) event).serviceName);
                }

                ctx.releaseLock();

                ctx.getCtx().clearSyncObject();
                if (!ctx.getCtx().shouldKeepAlive()) {
                    ctx.getCtx().closeContext();
                }
            }
        }, worker -> prepareWorker(ctx, worker, delivery));
        return ctx;
    }

    /** Schedules execution of source text using the supplied language identifier; {@code fakeFile} supplies origin metadata, and {@code BaseLanguage} itself does not read or check it (the {@link #createContext(BaseEvent, File)} implementation may). Unlike the file-trigger overload, failures from {@code then} are passed to {@code catcher}.
     * @param lang language identifier passed to the implementation's execution hook
     * @param script source text to execute
     * @param fakeFile origin file metadata, or {@code null}
     * @param event triggering event, or {@code null}
     * @param then optional callback run after normal execution
     * @param catcher optional handler for execution or completion-callback failures
     * @return container holding the created context and its trigger lock
     */
    public final EventContainer<T> trigger(String lang, String script, File fakeFile, BaseEvent event, Runnable then, Consumer<Throwable> catcher) {
        return trigger(lang, script, fakeFile, event, then, catcher, null);
    }

    @DocletIgnore
    public final EventContainer<T> trigger(String lang, String script, File fakeFile, BaseEvent event, Runnable then, Consumer<Throwable> catcher, EventDispatch dispatch) {
        final Thread ct = Thread.currentThread();
        EventContainer<T> ctx = new EventContainer<>(createContext(event, fakeFile));
        runner.threadPool.runTask(() -> {
            Thread t = Thread.currentThread();
            boolean executionFinished = false;
            try {
                preThread.run();
                t.setName(String.format("RunScript:{\"creator\":\"%s\", \"start\":\"%d\"}", ct.getName(), System.currentTimeMillis()));

                if (ctx.getCtx().isContextClosed()) return;

                // This overload runs arbitrary source for a caller; it is not an event delivery,
                // so leave the event's modification state to the dispatch that produced it.
                exec(ctx, lang, script, event);
                executionFinished = true;

                if (then != null) {
                    then.run();
                }
            } catch (Throwable e) {
                if (!executionFinished && ctx.getCtx().isScriptStopException(e)) {
                    notifyStopped(ctx.getCtx(), then, catcher);
                } else {
                    try {
                        if (catcher != null) {
                            catcher.accept(e);
                        } else {
                            throw e;
                        }
                    } catch (Throwable f) {
                        // Skip logging if this is a result of `BaseScriptContext.closeContext(true)`
                        if (!"Context execution was cancelled.".equals(f.getMessage()) || !ctx.getCtx().preventLog) {
                            runner.profile.logError(f);
                        }
                    }
                }
            } finally {
                ctx.getCtx().unbindThread(Thread.currentThread());

                ctx.releaseLock();

                ctx.getCtx().clearSyncObject();
                if (!ctx.getCtx().shouldKeepAlive()) {
                    ctx.getCtx().closeContext();
                }
            }
        }, worker -> prepareWorker(ctx, worker, dispatch));
        return ctx;
    }

    private void prepareWorker(EventContainer<T> handle, Thread worker, EventDispatch dispatch) {
        T context = handle.getCtx();
        context.setMainThread(worker);
        handle.setLockThread(worker);
        if (dispatch != null) dispatch.prepare(handle);
        // A very short deadline may have already closed this run.
        synchronized (context) {
            if (!context.closed) runner.addContext(handle);
        }
    }

    private void notifyStopped(BaseScriptContext<?> stoppedContext, Runnable then, Consumer<Throwable> catcher) {
        if (then == null) return;
        // A completion callback owned by the stopped run cannot run after that context closes;
        // invoking it only produces a "Context closed" failure in the profile. Callbacks owned by
        // a still-open caller (such as the parent that started a stopped child) do run.
        if (then instanceof MethodWrapper<?, ?, ?, ?> callback
                && callback.getCtx() != null
                && callback.getCtx().isContextClosed()) {
            return;
        }
        // The stopped runtime may still cancel its worker even after the Java interrupt is cleared.
        runner.threadPool.runTask(() -> {
            try {
                then.run();
            } catch (Throwable failure) {
                // A callback wrapper behind a Java lambda can also report the same closed
                // context; nothing can run there, so the completion notification is dropped.
                if (failure instanceof BaseScriptContext.ScriptContextClosedException) {
                    return;
                }
                // The failure handler can be a callback of the same closed run. It cannot
                // receive the failure, but a real failure must still reach the profile.
                if (catcher instanceof MethodWrapper<?, ?, ?, ?> wrapper
                        && wrapper.getCtx() != null
                        && wrapper.getCtx().isContextClosed()) {
                    if (!stoppedContext.isScriptStopException(failure)) {
                        runner.profile.logError(failure);
                    }
                    return;
                }
                try {
                    if (catcher != null) catcher.accept(failure);
                    else throw failure;
                } catch (Throwable reported) {
                    if (reported instanceof BaseScriptContext.ScriptContextClosedException) {
                        return;
                    }
                    runner.profile.logError(reported);
                }
            }
        });
    }

    /** Retrieves shared, per-language, and per-execution libraries applicable to this context. Shared and per-language instances are reused; per-execution instances are constructed for this call. A per-execution library constructor failure propagates as a {@link RuntimeException}.
     * @param context context used to construct and select per-execution libraries
     * @return map of applicable library names to instances
     */
    public Map<String, BaseLibrary> retrieveLibs(T context) {
        return runner.libraryRegistry.getLibraries(this, context);
    }

    /** Retrieves the shared and per-language library instances without constructing per-execution libraries.
     * @return map of library names to shared or per-language instances
     */
    public Map<String, BaseLibrary> retrieveOnceLibs() {
        return runner.libraryRegistry.getOnceLibraries(this);
    }

    /** Creates new per-execution library instances for this call. A library constructor failure propagates as a {@link RuntimeException}.
     * @param context context used to construct and select per-execution libraries
     * @return map of per-execution library names to instances
     */
    public Map<String, BaseLibrary> retrievePerExecLibs(T context) {
        return runner.libraryRegistry.getPerExecLibraries(this, context);
    }

    /**
     * Executes a trigger script.
     *
     * @since 1.6.0
     */
    protected abstract void exec(EventContainer<T> ctx, ScriptTrigger macro, BaseEvent event) throws Exception;

    /**
     * Executes a source string using the requested language identifier.
     *
     * @since 1.7.0
     */
    protected abstract void exec(EventContainer<T> ctx, String lang, String script, BaseEvent event) throws Exception;

    /** Creates the language-specific script context used by trigger execution. Implementations are expected to return a non-null context.
     * @param event triggering event, or {@code null}
     * @param file origin file, or {@code null} for source-string execution
     * @return non-null context for the script run
     */
    public abstract T createContext(BaseEvent event, File file);

}
