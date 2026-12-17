package com.jsmacrosce.jsmacros.graal.language.impl;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;

import com.oracle.truffle.api.TruffleContext;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.PolyglotException;
import com.jsmacrosce.PrioryFiFoTaskQueue;
import com.jsmacrosce.jsmacros.core.Core;
import com.jsmacrosce.jsmacros.core.event.BaseEvent;
import com.jsmacrosce.jsmacros.core.language.BaseScriptContext;

import java.io.File;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** Holds the runtime context and task queue for a Graal script. Scripts obtain it from the {@code context} global:
 * <pre>
 * const ctx = context.getCtx();
 * Chat.log(ctx.isMultiThreaded());
 * </pre>
 */
@DocletCategory("Scripting/Script Execution")
public class GraalScriptContext extends BaseScriptContext<Context> {
    /** Live per-context queue of wrapped threads, ordered using their stored priorities. */
    public final PrioryFiFoTaskQueue<WrappedThread> tasks = new PrioryFiFoTaskQueue<>(GraalScriptContext::getThreadPriority);

    // The queue determines whose turn it is. During cancellation Truffle wakes suspended
    // calls together, so they still need exclusive access while unwinding outside queue order.
    private final ReentrantLock runtimeLock = new ReentrantLock();
    private TruffleContext truffleContext;
    private final ThreadLocal<Task> active = new ThreadLocal<>();

    // One task may take several turns. Keep its exact queue entry for each turn, since
    // a cancelled task can finish while another task is at the head.
    private final class Task {
        WrappedThread entry;

        void enqueue(int priority) {
            entry = new WrappedThread(Thread.currentThread(), priority);
            tasks.add(entry);
        }

        void yieldTurn() {
            synchronized (tasks) {
                if (entry == null) return;
                if (tasks.peek() == entry) {
                    tasks.poll();
                    tasks.notifyAll();
                } else {
                    tasks.remove(entry);
                }
                entry = null;
            }
        }
    }

    /** Initializes the context with its owner and optional triggering event and script file.
     * @param runner owning core
     * @param event triggering event, or {@code null} if none
     * @param file script file, or {@code null} if none
     */
    public GraalScriptContext(Core<?, ?> runner, BaseEvent event, File file) {
        super(runner, event, file);
    }

    /** Closes the assigned Graal runtime, cancelling execution still in progress. The base context
     * calls this for the published runtime, and for a runtime built after the context closed. */
    @Override
    protected void closeRuntime(Context ctx) {
        synchronized (tasks) {
            tasks.notifyAll();
        }
        if (ctx == null) return;
        // A script can stop itself. Graal leaves its entry during close and waits for
        // suspended calls, which need the lock to re-enter and unwind.
        if (runtimeLock.isHeldByCurrentThread()) runtimeLock.unlock();
        ctx.close(true);
    }

    /**
     * Recognizes Graal's cancellation and the host exceptions it wraps. A stop thrown from guest
     * code reaches Java as a {@code PolyglotException}; when that exception represents a host
     * exception, the stop itself is in {@link PolyglotException#asHostException()} rather than in
     * the cause chain, so checking the cause chain alone misses it.
     */
    @Override
    protected boolean isLanguageCancellation(Throwable failure) {
        if (isCancellation(failure)) {
            return true;
        }
        return failure instanceof PolyglotException exception
                && exception.isHostException()
                && containsCancellation(exception.asHostException());
    }

    /** Walks a host exception and its causes for a cancellation, including a nested polyglot wrapper. */
    private static boolean containsCancellation(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof InterruptedException
                    || cause instanceof BaseScriptContext.ScriptContextClosedException
                    || isCancellation(cause)) {
                return true;
            }
            if (cause.getCause() == cause) {
                return false;
            }
        }
        return false;
    }

    /**
     * Recognizes the shapes Graal uses for a cancelled execution. Closing a context can throw its
     * internal CancelExecution, a ThreadDeath, or deliver it as a PolyglotException that does not
     * report itself as cancelled; in both cases the public identity is the message. It can also
     * reach Java wrapped in another exception.
     */
    private static boolean isCancellation(Throwable failure) {
        if (failure instanceof PolyglotException exception) {
            return exception.isCancelled() || exception.isInterrupted() || isCancelledMessage(failure);
        }
        return failure instanceof ThreadDeath && isCancelledMessage(failure);
    }

    /** Checks the message Graal attaches to a context closed during execution. */
    private static boolean isCancelledMessage(Throwable failure) {
        return failure.getMessage() != null
                && failure.getMessage().startsWith("Context execution was cancelled");
    }

    private void checkTaskAdmission() {
        // A service can request its own stop, then yield the runtime to its stop hooks.
        // Work already in the queue must not run ahead of those hooks.
        if (closed || isScriptStopRequested() && !runner.services.isStoppingOnCurrentThread(this)) {
            throw new ScriptContextClosedException("Context closed");
        }
    }

    /** Enters the runtime for the current task. A concurrent stop can close the runtime
     * between selecting the task and entering it. */
    public void enterRuntime() {
        if (isContextClosed()) throw new ScriptContextClosedException("Context closed");
        runtimeLock.lock();
        try {
            checkTaskAdmission();
            getContext().enter();
        } catch (Throwable failure) {
            runtimeLock.unlock();
            if (closed && (failure instanceof PolyglotException || failure instanceof IllegalStateException)) {
                throw new ScriptContextClosedException("Context closed");
            }
            throw failure;
        }
    }

    @DocletIgnore
    public void leaveRuntime() {
        // A self-stop already released the lock and left the context.
        if (!runtimeLock.isHeldByCurrentThread()) return;
        try {
            getContext().leave();
        } catch (IllegalStateException alreadyLeft) {
            if (!closed) throw alreadyLeft;
        } finally {
            runtimeLock.unlock();
        }
    }

    @DocletIgnore
    public int currentPriority() {
        return active.get().entry.priority;
    }

    @DocletIgnore
    public <R> R runTask(int priority, Supplier<R> body) {
        if (isContextClosed()) throw new ScriptContextClosedException("Context closed");
        checkTaskAdmission();
        if (active.get() != null) return body.get();

        Task task = new Task();
        boolean bound = bindCallerThread();
        try {
            synchronized (tasks) {
                if (closed) throw new ScriptContextClosedException("Context closed");
                task.enqueue(priority);
                try {
                    while (!closed && tasks.peek() != task.entry) tasks.wait();
                } catch (InterruptedException interrupted) {
                    throw new RuntimeException(interrupted);
                }
            }
            enterRuntime();
            try {
                active.set(task);
                return body.get();
            } finally {
                active.remove();
                leaveRuntime();
            }
        } finally {
            task.yieldTurn();
            if (bound) unbindThread(Thread.currentThread());
        }
    }

    /** Selects a queue priority from a wrapped thread's stored priority.
     * @param thread wrapped thread whose queue priority to inspect
     * @return the negated stored priority; negating {@code Integer.MIN_VALUE} leaves it unchanged
     */
    public static int getThreadPriority(Object thread) {
        return -((WrappedThread) thread).priority;
    }

    /** Reports that this context does not advertise concurrent execution on multiple threads.
     * @return {@code false} because this context does not advertise concurrent execution
     */
    @Override
    public boolean isMultiThreaded() {
        return false;
    }

    /** Lets other tasks run while this task waits, keeping its current priority.
     * @param sleep blocking Java operation that must not call back into the script
     */
    @Override
    public void wrapSleep(SleepRunnable sleep) throws InterruptedException {
        wrapSleep(0, sleep);
    }

    /** Lets other tasks run while this task waits. The calling task rejoins the queue
     * at its adjusted priority before resuming, even if the operation was interrupted.
     * Cancellation can bypass the queue to let the script shut down.
     * @param changePriority amount added to the current priority using Java integer arithmetic
     * @param sleep blocking Java operation that must not call back into the script
     */
    public void wrapSleep(int changePriority, SleepRunnable sleep) throws InterruptedException {
        if (isContextClosed()) throw new ScriptContextClosedException("Context closed");
        Task task = active.get();
        if (task == null) throw new IllegalStateException("No active script task");
        if (truffleContext == null) {
            truffleContext = ScriptTaskInstrument.currentContext(getContext().getEngine());
        }
        int priority = task.entry.priority + changePriority;
        ScriptTaskInstrument.suspend(truffleContext, cancelled -> {
            active.remove();
            task.yieldTurn();
            runtimeLock.unlock();
            try {
                sleep.run();
            } finally {
                resume(task, priority, cancelled);
            }
        });
        if (closed) throw new ScriptContextClosedException("Context closed");
    }

    private void resume(Task task, int priority, BooleanSupplier cancelled) throws InterruptedException {
        boolean interrupted = false;
        try {
            synchronized (tasks) {
                task.enqueue(priority);
                // Only Truffle knows when a self-stopping caller has left the runtime.
                // An ordinary interrupt (even from closeContext) must wait for a turn.
                while (!cancelled.getAsBoolean() && tasks.peek() != task.entry) {
                    try {
                        tasks.wait();
                    } catch (InterruptedException e) {
                        interrupted = true;
                    }
                }
            }
        } finally {
            runtimeLock.lock();
            active.set(task);
        }
        if (interrupted) throw new InterruptedException();
    }
}
