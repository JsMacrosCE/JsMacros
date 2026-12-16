package com.jsmacrosce.jsmacros.graal.language.impl;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;

import com.oracle.truffle.api.TruffleContext;
import com.oracle.truffle.api.TruffleSafepoint;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.PolyglotException;
import com.jsmacrosce.PrioryFiFoTaskQueue;
import com.jsmacrosce.jsmacros.core.Core;
import com.jsmacrosce.jsmacros.core.event.BaseEvent;
import com.jsmacrosce.jsmacros.core.language.BaseScriptContext;

import java.io.File;
import java.util.concurrent.locks.ReentrantLock;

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

    /** Enters the runtime for the current task. A concurrent stop can close the runtime
     * between selecting the task and entering it. */
    public void enterRuntime() {
        if (isContextClosed()) throw new ScriptContextClosedException("Context closed");
        runtimeLock.lock();
        try {
            if (closed) throw new ScriptContextClosedException("Context closed");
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
    public void finishTask() {
        synchronized (tasks) {
            WrappedThread head = tasks.peek();
            if (head != null && head.thread == Thread.currentThread()) {
                advanceQueue();
            } else {
                // Cancellation can finish a queued task before its turn.
                for (WrappedThread task : tasks) {
                    if (task.thread == Thread.currentThread()) {
                        tasks.remove(task);
                        break;
                    }
                }
            }
        }
    }

    private WrappedThread advanceQueue() {
        WrappedThread current = tasks.poll();
        WrappedThread next = tasks.peek();
        if (next != null) next.notifyReady();
        return current;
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

    /** Assigns and binds the main thread through the base context, then enqueues it with stored priority 5.
     * This does not start the thread or change its Java thread priority.
     * @param t thread to assign and bind
     */
    @Override
    public void setMainThread(Thread t) {
        super.setMainThread(t);
        WrappedThread w = new WrappedThread(t, 5);
        tasks.add(w);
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
        if (!runtimeLock.isHeldByCurrentThread()) throw new IllegalStateException("No active script task");
        if (truffleContext == null) {
            truffleContext = ScriptTaskInstrument.currentContext(getContext().getEngine());
        }
        SleepInterrupter interrupter = new SleepInterrupter();
        Boolean completed = truffleContext.leaveAndEnter(null, interrupter, operation -> {
            WrappedThread current = advanceQueue();
            runtimeLock.unlock();
            try {
                operation.run();
            } finally {
                resumeTask(current.priority + changePriority, interrupter);
            }
            return true;
        }, sleep);
        // Truffle restores the interrupt flag on an ordinary Java interruption. Consume
        // it when translating back to InterruptedException so the next wait can proceed.
        if (completed == null) {
            Thread.interrupted();
            throw new InterruptedException();
        }
    }

    private void resumeTask(int priority, SleepInterrupter interrupter) throws InterruptedException {
        try {
            WrappedThread task = new WrappedThread(Thread.currentThread(), priority);
            tasks.add(task);
            // An ordinary interrupt must not let a task run ahead of the queue. Only Truffle
            // knows when it is safe to bypass a task that is itself waiting in close(true).
            boolean interrupted = false;
            while (tasks.peek() != task && !interrupter.interruptedByTruffle) {
                try {
                    task.waitUntilReady();
                } catch (InterruptedException e) {
                    interrupted = true;
                }
            }
            if (interrupted) throw new InterruptedException();
        } finally {
            runtimeLock.lock();
        }
    }

    private static final class SleepInterrupter implements TruffleSafepoint.Interrupter {
        private volatile boolean interruptedByTruffle;

        @Override
        public void interrupt(Thread thread) {
            interruptedByTruffle = true;
            THREAD_INTERRUPT.interrupt(thread);
        }

        @Override
        public void resetInterrupted() {
            THREAD_INTERRUPT.resetInterrupted();
        }
    }
}
