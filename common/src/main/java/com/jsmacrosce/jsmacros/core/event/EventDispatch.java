package com.jsmacrosce.jsmacros.core.event;

import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.core.EventLockWatchdog;
import com.jsmacrosce.jsmacros.core.language.BaseScriptContext;
import com.jsmacrosce.jsmacros.core.language.EventContainer;

// Capture the decision on the raising thread. A delayed callback must not re-read
// mutable custom event flags or infer a main-thread dependency from its worker.
@DocletIgnore
public record EventDispatch(BaseEvent event, boolean joined, boolean joinedMain,
                            IEventListener listener, long maxTime) {
    public static EventDispatch direct(BaseEvent event, boolean joined) {
        return new EventDispatch(event, joined, false, null, -1);
    }

    public <C extends BaseScriptContext<?>> EventContainer<C> open(C context) {
        EventContainer<C> handle = new EventContainer<>(context);
        prepare(handle);
        return handle;
    }

    public void prepare(EventContainer<?> handle) {
        if (handle.prepare(joined, joinedMain) && maxTime >= 0) {
            EventLockWatchdog.startWatchdog(event.runner, handle, listener, maxTime);
        }
    }
}
