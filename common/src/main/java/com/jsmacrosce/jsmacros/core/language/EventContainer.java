package com.jsmacrosce.jsmacros.core.language;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.core.MethodWrapper;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;

/** Tracks an event delivery's lock and callbacks queued until its release. A delivery may be joined or read-only.
 * @param <T> associated script-context type
 * @since 1.4.0
 */
@DocletCategory("Scripting/Events and Event Handling")
public class EventContainer<T extends BaseScriptContext<?>> {
    private enum Phase { PENDING, FILTERING, ACCEPTED, RELEASED }

    private final T ctx;
    private volatile Thread lockThread;
    private Phase phase = Phase.PENDING;
    private boolean joinedMain;
    private Future<?> deadline;
    private boolean joined;

    private final List<Runnable> then = new ArrayList<>();
    private final List<Runnable> releaseHooks = new ArrayList<>();

    /** Stores the supplied context reference and starts locked with no lock thread or queued callbacks.
     * @param ctx context associated with this container; may be {@code null}
     */
    public EventContainer(T ctx) {
        this.ctx = ctx;
    }

    /** Returns whether this container's event lock is still held.
     * @return {@code true} until the first release
     */
    public synchronized boolean isLocked() {
        return phase != Phase.RELEASED;
    }

    /** Reports whether dispatch waits on this container before the raiser continues.
     * @return {@code true} when this delivery is joined
     * @since 2.2.0
     */
    @ApiStatus.Internal
    @DocletIgnore
    public synchronized boolean isJoined() {
        return joined;
    }

    /** Marks whether dispatch waits on this container before the raiser continues.
     * @param joined whether this delivery is joined
     * @since 2.2.0
     */
    @ApiStatus.Internal
    @DocletIgnore
    public synchronized void setJoined(boolean joined) {
        this.joined = joined;
    }

    // Admission precedes publication, even for a wait whose consumer is still busy.
    @DocletIgnore
    public boolean prepare(boolean joined, boolean joinedMain) {
        synchronized (this) {
            if (!isLocked()) return false;
            if (ctx == null || ctx.admit(this)) {
                this.joined = joined;
                if (joinedMain && !this.joinedMain) {
                    this.joinedMain = true;
                    if (lockThread != null) trackMainThread();
                }
                return true;
            }
        }
        releaseLock();
        return false;
    }

    @DocletIgnore
    public synchronized void setDeadline(Future<?> deadline) {
        if (!isLocked()) deadline.cancel(false);
        else {
            if (this.deadline != null) this.deadline.cancel(false);
            this.deadline = deadline;
        }
    }

    @DocletIgnore
    public synchronized boolean filterOn(Thread thread) {
        if (phase != Phase.PENDING) return false;
        setLockThread(thread);
        phase = Phase.FILTERING;
        return true;
    }

    @DocletIgnore
    public synchronized boolean accept() {
        if (phase != Phase.PENDING && phase != Phase.FILTERING) return false;
        phase = Phase.ACCEPTED;
        return true;
    }

    /** Registers a callback to run once when the lock is released; runs immediately when already released.
     * @param hook callback to run on release
     * @since 2.2.0
     */
    @ApiStatus.Internal
    @DocletIgnore
    public void onRelease(Runnable hook) {
        synchronized (this) {
            if (isLocked()) {
                releaseHooks.add(hook);
                return;
            }
        }
        runReleaseHook(hook);
    }

    /** Sets the lock thread; while locked and when a context is present, registers this container in its event map.
     * A non-null thread can be assigned only while no non-null thread has been assigned; assigning {@code null} leaves it assignable.
     * @param lockThread thread associated with the lock; may be {@code null}
     */
    public synchronized void setLockThread(Thread lockThread) {
        if (this.lockThread != null) {
            throw new AssertionError("Cannot change lock thread of context container once assigned!");
        }
        this.lockThread = lockThread;
        if (isLocked() && ctx != null && lockThread != null) {
            ctx.events.put(lockThread, (EventContainer) this);
            if (joinedMain) trackMainThread();
        }
    }

    private void trackMainThread() {
        if (ctx != null) ctx.runner.profile.joinMain(lockThread, this);
    }

    /** Returns the associated script context, or {@code null} if none was supplied.
     * @return associated context, possibly {@code null}
     */
    public T getCtx() {
        return ctx;
    }

    /** Returns the associated thread, or {@code null} before assignment.
     * @return lock thread
     */
    public Thread getLockThread() {
        return lockThread;
    }

    /** Waits for release and any callbacks already queued by waiters.
     * If already released, the callback runs immediately. Callback failures are logged.
     * @param then optional callback, which must be a {@link MethodWrapper} when called from a bound thread
     * @throws InterruptedException if the waiting thread is interrupted
     * @since 1.4.0
     */
    public void awaitLock(Runnable then) throws InterruptedException {
        if (ctx != null && ctx.threads.contains(Thread.currentThread()) && then != null && !(then instanceof MethodWrapper)) {
            throw new AssertionError("For your safety, please use MethodWrapper in scripts.");
        }
        synchronized (this) {
            if (isLocked()) {
                if (then != null) this.then.add(then);
                // Callbacks queued by public waiters run before those waiters return.
                while (isLocked() || !this.then.isEmpty()) wait();
                return;
            }
        }
        if (then != null) runReleaseHook(then);
    }

    @DocletIgnore
    public void awaitDispatch() {
        try {
            synchronized (this) {
                while (isLocked()) wait();
            }
        } catch (InterruptedException interrupted) {
            try {
                releaseLock();
            } finally {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Releases the lock once and runs queued callbacks in registration order.
     * Callback failures are logged and do not prevent later callbacks from running.
     *
     * @since 1.4.0
     */
    public void releaseLock() {
        Runnable cleanup = revoke();
        if (cleanup != null) cleanup.run();
    }

    // A callback can itself wait for another dispatcher. Wake every dispatcher
    // before calling any user code when a subscription or context shuts down.
    @DocletIgnore
    public static void releaseAll(Iterable<? extends EventContainer<?>> handles) {
        List<Runnable> callbacks = new ArrayList<>();
        for (EventContainer<?> handle : handles) {
            Runnable cleanup = handle.revoke();
            if (cleanup != null) callbacks.add(cleanup);
        }
        callbacks.forEach(Runnable::run);
    }

    // The watchdog competes for exactly the same transition. It can wake the game
    // immediately and leave potentially blocking callbacks to a worker.
    @DocletIgnore
    public synchronized Runnable revoke() {
        if (!isLocked()) return null;
        phase = Phase.RELEASED;
        if (deadline != null) deadline.cancel(false);
        if (ctx != null) {
            if (lockThread != null) {
                ctx.events.remove(lockThread, this);
                if (joinedMain) ctx.runner.profile.leaveMain(lockThread, this);
            }
            ctx.forget(this);
        }
        notifyAll();
        return () -> {
            try {
                then.forEach(this::runReleaseHook);
                releaseHooks.forEach(this::runReleaseHook);
            } finally {
                synchronized (this) {
                    then.clear();
                    releaseHooks.clear();
                    notifyAll();
                }
            }
        };
    }

    private void runReleaseHook(Runnable hook) {
        try {
            hook.run();
        } catch (Throwable t) {
            if (ctx != null) {
                ctx.runner.profile.logError(t);
            } else {
                t.printStackTrace();
            }
        }
    }

    /** Returns a diagnostic string containing the current lock state and lock-thread name; it is not a serialization format.
     * Thread names are not escaped. With no assigned thread, the name is {@code "null"}; for example, {@code ContextContainer:{"locked": true, "lockThread": "null"}}.
     * @return diagnostic text in the form {@code ContextContainer:{"locked": boolean, "lockThread": "name"}}
     */
    @Override
    public String toString() {
        return String.format("ContextContainer:{\"locked\": %s, \"lockThread\": \"%s\"}", isLocked(), lockThread == null ? null : lockThread.getName());
    }

}
