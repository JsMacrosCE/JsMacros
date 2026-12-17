package com.jsmacrosce.jsmacros.core.library.impl;

import com.jsmacrosce.jsmacros.core.MethodWrapper;
import com.jsmacrosce.jsmacros.core.event.BaseEvent;
import com.jsmacrosce.jsmacros.core.event.EventDispatch;
import com.jsmacrosce.jsmacros.core.language.BaseScriptContext;
import com.jsmacrosce.jsmacros.core.language.EventContainer;
import com.jsmacrosce.jsmacros.core.library.impl.FJsMacros.EventAndContext;

import java.util.ArrayDeque;
import java.util.List;

// Only the waiting task runs the predicate. Producers may include that same task
// firing an event from the before-wait hook, so they must never wait for a verdict.
final class EventWait extends ScriptRegistration {
    private static final int LIMIT = 1024;
    private boolean overflow;
    private final MethodWrapper<BaseEvent, Object, Boolean, ?> filter;
    private final ArrayDeque<EventAndContext<?>> pending = new ArrayDeque<>();
    private EventAndContext<?> current;
    private boolean closed;

    EventWait(BaseScriptContext<?> context, String event, boolean joined,
              MethodWrapper<BaseEvent, Object, Boolean, ?> filter) {
        super(context, event, joined, null);
        this.filter = filter;
    }

    @Override
    public EventContainer<?> dispatch(EventDispatch dispatch) {
        synchronized (this) {
            if (closed) return null;
            if (filter == null && !joinRequested() && (current != null || !pending.isEmpty())) return null;
            if (pending.size() == LIMIT) {
                // Interrupted dispatchers can withdraw candidates while a filter runs.
                pending.removeIf(candidate -> !candidate.context.isLocked());
            }
            if (pending.size() < LIMIT) {
                EventContainer<?> handle = dispatch.open(context);
                if (!handle.isLocked()) return null;
                pending.addLast(new EventAndContext<>(dispatch.event(), handle));
                notifyAll();
                return dispatch.joined() ? handle : null;
            }
            overflow = true;
            closed = true;
        }
        off();
        return null;
    }

    EventAndContext<?> await(MethodWrapper<Object, Object, Object, ?> before) throws InterruptedException {
        register();
        try {
            try {
                if (before != null) before.run();
            } finally {
                context.releaseBoundEventIfPresent(Thread.currentThread());
            }
            while (true) {
                EventAndContext<?> candidate = take();
                EventContainer<?> handle = candidate.context;
                if (!handle.filterOn(Thread.currentThread())) continue;
                if (matches(candidate) && claim(candidate)) {
                    context.keepDelivery(candidate.event, handle);
                    return candidate;
                }
                handle.releaseLock();
                // A nested wait in the predicate can leave a different result bound.
                context.releaseBoundEventIfPresent(Thread.currentThread());
            }
        } finally {
            off();
        }
    }

    private EventAndContext<?> take() throws InterruptedException {
        while (true) {
            synchronized (this) {
                checkOpen();
                current = pending.pollFirst();
                if (current != null) return current;
            }
            // Dropping the turn can run the producer before the Java wait starts.
            context.wrapSleep(() -> {
                synchronized (this) {
                    while (!closed && pending.isEmpty()) wait();
                }
            });
        }
    }

    private boolean matches(EventAndContext<?> candidate) {
        if (filter == null) return true;
        candidate.event.beginDelivery(candidate.context, false);
        try {
            return filter.test(candidate.event);
        } catch (Throwable failure) {
            throw new RuntimeException("Error thrown in filter", failure);
        } finally {
            candidate.event.endDelivery(candidate.context);
        }
    }

    // Lock order is subscription then delivery. Release callbacks never run under
    // either monitor. Removal can reach the active filter right up to this claim.
    private synchronized boolean claim(EventAndContext<?> candidate) throws InterruptedException {
        checkOpen();
        if (!candidate.context.accept()) return false;
        current = null;
        closed = true;
        return true;
    }

    private void checkOpen() throws InterruptedException {
        if (overflow) {
            throw new IllegalStateException("waitForEvent(" + event + ") was cancelled because the queue reached "
                    + "its limit of " + LIMIT + " pending events and another event arrived. "
                    + "Events arrived faster than the script could process them. "
                    + "Check for slow filters, blocking operations, or excessive event generation.");
        }
        if (closed || Thread.interrupted()) throw new InterruptedException();
    }

    @Override
    void onRemoved() {
        List<EventContainer<?>> losers;
        synchronized (this) {
            closed = true;
            if (current != null) pending.addFirst(current);
            current = null;
            losers = pending.stream().<EventContainer<?>>map(candidate -> candidate.context).toList();
            pending.clear();
            notifyAll();
        }
        EventContainer.releaseAll(losers);
    }

    @Override
    public String toString() {
        return "WaitForEventListener:{\"creator\":\"" + getCreatorName() + "\", \"event\":\"" + event + "\"}";
    }
}
