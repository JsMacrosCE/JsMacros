package com.jsmacrosce.jsmacros.core;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;

import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.jsmacros.core.event.IEventListener;
import com.jsmacrosce.jsmacros.core.language.EventContainer;

/**
 * Monitors an event-container lock and closes its script context if the lock remains held at the timed check.
 */
@DocletCategory("Scripting/Events and Event Handling")
public class EventLockWatchdog {

    private static final ScheduledThreadPoolExecutor deadlines = new ScheduledThreadPoolExecutor(1,
            Thread.ofPlatform().daemon().inheritInheritableThreadLocals(false).name("JsMacros event deadlines").factory());

    static {
        deadlines.setRemoveOnCancelPolicy(true);
    }

    /**
     * Limits how long the caller waits. If the deadline releases the lock first, a worker
     * turns off the listener, closes its context and logs a {@link WatchdogException}.
     * @param lock container with a script context
     * @param listener listener to turn off, or {@code null} for a standalone task
     * @param maxTime time limit in milliseconds
     */
    public static void startWatchdog(@NotNull EventContainer<?> lock, @Nullable IEventListener listener, long maxTime) {
        startWatchdog(lock.getCtx().runner, lock, listener, maxTime);
    }

    // A third-party listener may return a standalone lock without a script context.
    @DocletIgnore
    public static void startWatchdog(Core<?, ?> runner, EventContainer<?> lock, IEventListener listener, long maxTime) {
        lock.setDeadline(deadlines.schedule(() -> expire(runner, lock, listener, maxTime), maxTime, TimeUnit.MILLISECONDS));
    }

    static void expire(Core<?, ?> runner, EventContainer<?> lock, IEventListener listener, long maxTime) {
        Runnable cleanup = lock.revoke();
        if (cleanup == null) return;
        // A release hook may need the very script turn that timed out. Neither
        // cancellation nor the next deadline can depend on that hook returning.
        runner.threadPool.runTask(cleanup);
        runner.threadPool.runTask(() -> {
            try {
                if (listener != null) listener.off();
            } finally {
                try {
                    if (lock.getCtx() != null) lock.getCtx().closeContext();
                } finally {
                    runner.profile.logError(new WatchdogException(String.format(
                            "Script \n\"%s\"\n joined longer than allowed time of %d ms.", listener, maxTime)));
                }
            }
        });
    }

    /** Diagnostic runtime exception used when a joined-script lock is still held at the watchdog's timed check. */
    public static class WatchdogException extends RuntimeException {
        /** Constructs a watchdog diagnostic with the supplied message, which may be {@code null}.
         * @param message diagnostic message
         */
        public WatchdogException(String message) {
            super(message);
        }

    }

}
