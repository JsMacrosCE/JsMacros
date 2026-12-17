package com.jsmacrosce.jsmacros.graal.library.impl;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Value;
import com.jsmacrosce.doclet.DocletReplaceParams;
import com.jsmacrosce.jsmacros.core.MethodWrapper;
import com.jsmacrosce.jsmacros.core.language.BaseLanguage;
import com.jsmacrosce.jsmacros.core.language.BaseScriptContext;
import com.jsmacrosce.jsmacros.core.library.IFWrapper;
import com.jsmacrosce.jsmacros.core.library.Library;
import com.jsmacrosce.jsmacros.core.library.PerExecLanguageLibrary;
import com.jsmacrosce.jsmacros.graal.language.impl.GraalLanguageDefinition;
import com.jsmacrosce.jsmacros.graal.language.impl.GraalScriptContext;

/**
 * Wraps script callbacks for use as Java {@link MethodWrapper}s through the {@code JavaWrapper} library.
 * <p>
 * Graal contexts are entered by one thread at a time. Calls through these wrappers are coordinated
 * by a priority queue; asynchronous wrappers schedule void callbacks on the script thread pool,
 * while calls that need a result run synchronously.
 *
 * @author Wagyourtail
 * @since 1.2.5, re-named from {@code consumer} in 1.4.0
 */
@Library(value = "JavaWrapper", languages = GraalLanguageDefinition.class)
@SuppressWarnings("unused")
public class FWrapper extends PerExecLanguageLibrary<Context, GraalScriptContext> implements IFWrapper<Value> {

    /**
     * Initializes this per-execution Java wrapper library for a Graal script context and language.
     * The supplied context, language class, and the context's runner are retained by the library;
     * construction does not create a language instance or start callback execution.
     *
     * @param ctx non-null script context associated with this library
     * @param language language implementation class associated with the context
     */
    public FWrapper(GraalScriptContext ctx, Class<? extends BaseLanguage<Context, GraalScriptContext>> language) {
        super(ctx, language);
    }

    /**
     * Wraps a callable for Java use; each wrapper call executes the script function synchronously and returns its result.
     *
     * @param c executable script function
     * @param <A> type of the first callback argument
     * @param <B> type of the second callback argument
     * @param <R> callback result type
     * @return wrapper that invokes {@code c} and returns its result
     * @since 1.3.2
     */
    @Override
    @DocletReplaceParams("c: (arg0: A, arg1: B) => R | void")
    public <A, B, R> MethodWrapper<A, B, R, GraalScriptContext> methodToJava(Value c) {
        return new JSMethodWrapper<>(c, true, 5);
    }

    /**
     * Wraps a callable for Java use. Calls that only need the callback to run, such as
     * {@code accept} and {@code run}, are scheduled on the script thread pool and return
     * immediately; their failures are logged. Calls that need a result, such as {@code apply},
     * {@code test}, {@code get}, and {@code compare}, run synchronously on the caller and
     * return or throw the result.
     *
     * <p>A scheduled callback joins the script queue from the pool worker that runs it, so two
     * callbacks submitted by one script may start in either order. Priority decides which queued
     * callback runs next; it does not make separate submissions start in submission order.
     *
     * @param c executable script function
     * @param <A> type of the first callback argument
     * @param <B> type of the second callback argument
     * @param <R> callback result type
     * @return wrapper that schedules void callbacks and runs result-returning calls synchronously
     * @since 1.3.2
     */
    @Override
    @DocletReplaceParams("c: (arg0: A, arg1: B) => R | void")
    public <A, B, R> MethodWrapper<A, B, R, GraalScriptContext> methodToJavaAsync(Value c) {
        return new JSMethodWrapper<>(c, false, 5);
    }

    /**
     * Wraps a callable for asynchronous execution with an explicit queue priority. The other
     * asynchronous overloads use priority 5. As with the no-priority form, only void callbacks
     * are scheduled; calls that need a result run synchronously. Priority orders callbacks that
     * are already queued; it does not order the submissions that put them there.
     *
     * @param priority queue priority used to order callback execution
     * @param c executable script function
     * @param <A> type of the first callback argument
     * @param <B> type of the second callback argument
     * @param <R> callback result type
     * @return wrapper that schedules void callbacks, with their failures logged; result-returning calls run synchronously
     */
    @Override
    public <A, B, R> MethodWrapper<A, B, R, ?> methodToJavaAsync(int priority, Value c) {
        return new JSMethodWrapper<>(c, false, priority);
    }

    /** Yields the current script task while the supplied sleep operation runs, then rejoins the queue at its existing priority.
     * @throws InterruptedException if the task is interrupted while waiting to resume
     */
    @Override
    public void deferCurrentTask() throws InterruptedException {
        ctx.wrapSleep(() -> {
        });
    }

    /** Yields the current script task while the supplied sleep operation runs, then rejoins the queue with an adjusted priority.
     * @param priorityAdjust amount added to the current task priority
     * @throws InterruptedException if the task is interrupted while waiting to resume
     */
    @Override
    public void deferCurrentTask(int priorityAdjust) throws InterruptedException {
        ctx.wrapSleep(priorityAdjust, () -> {
        });
    }

    /**
     * @return the current script task's queue priority
     */
    @Override
    public int getCurrentPriority() {
        return ctx.currentPriority();
    }

    /** Closes the current script context, including its Graal context.
     *
     * @since 1.2.2
     */
    @Override
    public void stop() {
        ctx.closeContext();
    }

    private class JSMethodWrapper<T, U, R> extends MethodWrapper<T, U, R, GraalScriptContext> {
        private final Value fn;
        public final boolean await;
        public final int priority;

        JSMethodWrapper(Value fn, boolean await, int priority) {
            super(FWrapper.this.ctx);
            if (!fn.canExecute()) {
                throw new AssertionError("c is not executable");
            }
            this.fn = fn;
            this.await = await;
            this.priority = priority;
        }

        private void innerAccept(Object... args) {
            if (await) {
                innerApply(args);
                return;
            }

            if (ctx.isContextClosed()) {
                throw new BaseScriptContext.ScriptContextClosedException("Context closed");
            }

            runner.threadPool.runTask(() -> runAsync(args));
        }

        private void runAsync(Object... args) {
            try {
                ctx.runTask(priority, () -> {
                    fn.executeVoid(args);
                    return null;
                });
            } catch (Throwable ex) {
                if (!ctx.isScriptStopException(ex)) runner.profile.logError(ex);
            }
        }

        private <R2> R2 innerApply(Object... args) {
            return ctx.runTask(priority, () -> (R2) fn.execute(args).as(Object.class));
        }

        @Override
        public void invokeEvent(T event, U handle, boolean joined) {
            // Keep the normal async error policy, but use the event's existing worker.
            if (await || joined) innerApply(event, handle);
            else runAsync(event, handle);
        }

        @Override
        public void accept(T t) {
            innerAccept(t);
        }

        @Override
        public void accept(T t, U u) {
            innerAccept(t, u);
        }

        @Override
        public R apply(T t) {
            return innerApply(t);
        }

        @Override
        public R apply(T t, U u) {
            return innerApply(t, u);
        }

        @Override
        public boolean test(T t) {
            return innerApply(t);
        }

        @Override
        public boolean test(T t, U u) {
            return innerApply(t, u);
        }

        @Override
        public void run() {
            innerAccept();
        }

        @Override
        public int compare(T o1, T o2) {
            return innerApply(o1, o2);
        }

        @Override
        public R get() {
            return innerApply();
        }

    }

}
