package com.jsmacrosce.jsmacros.core.library.impl;

import com.jsmacrosce.jsmacros.core.MethodWrapper;
import com.jsmacrosce.jsmacros.core.event.BaseEvent;
import com.jsmacrosce.jsmacros.core.event.EventDispatch;
import com.jsmacrosce.jsmacros.core.event.EventFilterer;
import com.jsmacrosce.jsmacros.core.language.BaseScriptContext;
import com.jsmacrosce.jsmacros.core.language.EventContainer;

final class CallbackRegistration extends ScriptRegistration {
    private final EventFilterer filter;
    private final boolean once;

    CallbackRegistration(BaseScriptContext<?> creator, String event, boolean joined, EventFilterer filter,
                         MethodWrapper<BaseEvent, EventContainer<?>, Object, ?> callback, boolean once) {
        super(creator, event, joined, callback);
        this.filter = filter;
        this.once = once;
    }

    private boolean claim(BaseEvent occurrence) {
        if (context.isScriptStopRequested() || context.isContextClosed()) return false;
        if (filter != null) {
            occurrence.beginDelivery(null, false);
            try {
                if (!filter.test(occurrence)) return false;
            } finally {
                occurrence.endDelivery(null);
            }
        }
        // Two dispatchers can have snapshots containing the same one-shot listener.
        // Only the one that successfully removes it gets to start a callback.
        return once ? runner.eventRegistry.removeListener(event, this) : runner.eventRegistry.contains(event, this);
    }

    @Override
    public EventContainer<?> dispatch(EventDispatch dispatch) {
        if (!claim(dispatch.event())) return null;
        EventContainer<?> handle = dispatch.open(context);
        if (!handle.isLocked()) return null;
        try {
            Thread override = getWrapper().overrideThread();
            runner.threadPool.runTask(() -> {
                Thread.currentThread().setName(toString());
                invoke(dispatch.event(), handle, dispatch.joined());
            }, worker -> handle.setLockThread(override == null ? worker : override));
            return handle;
        } catch (Throwable failure) {
            handle.releaseLock();
            throw failure;
        }
    }

    @Override
    public void triggerInline(BaseEvent occurrence) {
        if (!claim(occurrence)) return;
        EventContainer<?> handle = EventDispatch.direct(occurrence, true).open(context);
        invoke(occurrence, handle, true);
    }

    private void invoke(BaseEvent occurrence, EventContainer<?> handle, boolean joined) {
        try {
            if (!handle.accept() || context.isScriptStopRequested()) return;
            occurrence.beginDelivery(handle, joined);
            try {
                getWrapper().invokeEvent(occurrence, handle, joined);
            } finally {
                occurrence.endDelivery(handle);
            }
        } catch (Throwable failure) {
            off();
            if (!context.isScriptStopException(failure)) runner.profile.logError(failure);
        } finally {
            handle.releaseLock();
        }
    }

    @Override
    public String toString() {
        return (once ? "Once" : "") + super.toString();
    }
}
