package com.jsmacrosce.jsmacros.graal.language.impl;

import com.jsmacrosce.doclet.DocletIgnore;
import com.oracle.truffle.api.TruffleContext;
import com.oracle.truffle.api.TruffleSafepoint;
import com.oracle.truffle.api.instrumentation.TruffleInstrument;
import org.graalvm.polyglot.Engine;
import org.graalvm.polyglot.Instrument;

import java.util.function.BooleanSupplier;

// The polyglot Context API can leave a context, but only Truffle can suspend a host
// call and arrange for it to re-enter safely when the script is cancelled.
@DocletIgnore
@TruffleInstrument.Registration(id = ScriptTaskInstrument.ID, name = "JsMacros script tasks",
        services = ScriptTaskInstrument.class)
public final class ScriptTaskInstrument extends TruffleInstrument {
    static final String ID = "jsmacros-tasks";
    private Env env;

    @Override
    protected void onCreate(Env env) {
        this.env = env;
        env.registerService(this);
    }

    static TruffleContext currentContext(Engine engine) {
        Instrument instrument = engine.getInstruments().get(ID);
        if (instrument == null) throw new IllegalStateException("Missing JsMacros Truffle instrument " + ID);
        return instrument.lookup(ScriptTaskInstrument.class).env.getEnteredContext();
    }

    interface BlockingOperation {
        void run(BooleanSupplier cancelled) throws InterruptedException;
    }

    static void suspend(TruffleContext context, BlockingOperation operation) throws InterruptedException {
        SleepInterrupter interrupter = new SleepInterrupter();
        Boolean completed = context.leaveAndEnter(null, interrupter, op -> {
            op.run(() -> interrupter.interruptedByTruffle);
            return true;
        }, operation);
        // Truffle restores the flag for a Java interrupt. Translate just that outcome
        // back to the usual InterruptedException contract for the next sleep.
        if (completed == null) {
            Thread.interrupted();
            throw new InterruptedException();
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
