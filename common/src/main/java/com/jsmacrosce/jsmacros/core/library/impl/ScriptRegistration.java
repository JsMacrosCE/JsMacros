package com.jsmacrosce.jsmacros.core.library.impl;

import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.core.Core;
import com.jsmacrosce.jsmacros.core.MethodWrapper;
import com.jsmacrosce.jsmacros.core.event.BaseEvent;
import com.jsmacrosce.jsmacros.core.event.EventDispatch;
import com.jsmacrosce.jsmacros.core.language.BaseScriptContext;
import com.jsmacrosce.jsmacros.core.language.EventContainer;

import java.lang.ref.WeakReference;

// A service can register a callback from another script. Keep the registering
// context separate from the context that owns the callback and its deliveries.
@DocletIgnore
public abstract class ScriptRegistration implements FJsMacros.ScriptEventListener {
    final Core<?, ?> runner;
    final String event;
    final BaseScriptContext<?> context;
    private final WeakReference<BaseScriptContext<?>> creator;
    private final String creatorName = Thread.currentThread().getName();
    private final boolean requestJoined;
    private final MethodWrapper<BaseEvent, EventContainer<?>, Object, ?> callback;

    ScriptRegistration(BaseScriptContext<?> creator, String event, boolean requestJoined,
                       MethodWrapper<BaseEvent, EventContainer<?>, Object, ?> callback) {
        this.runner = creator.runner;
        this.creator = new WeakReference<>(creator);
        this.event = event;
        this.requestJoined = requestJoined;
        this.callback = callback;
        this.context = callback == null || callback.getCtx() == null ? creator : callback.getCtx();
    }

    final void register() {
        BaseScriptContext<?> source = creator.get();
        if (source == null) throw new BaseScriptContext.ScriptContextClosedException("Context closed");
        source.registerScriptListener(event, this);
        if (context != source) {
            synchronized (context) {
                if (!context.isScriptStopRequested() && runner.eventRegistry.contains(event, this)) {
                    context.eventListeners.put(this, event);
                }
            }
            if (context.isContextClosed() || context.isScriptStopRequested()) off();
        }
    }

    @Override
    public final EventContainer<?> trigger(BaseEvent occurrence) {
        return dispatch(EventDispatch.direct(occurrence, requestJoined && runner.eventRegistry.isJoinable(occurrence)));
    }

    @Override
    public final boolean joinRequested() {
        return requestJoined;
    }

    @Override
    public final void off() {
        runner.eventRegistry.removeListener(event, this);
    }

    public final void removed() {
        BaseScriptContext<?> source = creator.get();
        if (source != null) {
            synchronized (source) {
                source.eventListeners.remove(this);
            }
        }
        if (context != source) {
            synchronized (context) {
                context.eventListeners.remove(this);
            }
        }
        onRemoved();
    }

    void onRemoved() {
    }

    @Override
    public final String getCreatorName() {
        return creatorName;
    }

    @Override
    public final MethodWrapper<BaseEvent, EventContainer<?>, Object, ?> getWrapper() {
        return callback;
    }

    @Override
    public final BaseScriptContext<?> getCtx() {
        return context;
    }

    @Override
    public String toString() {
        return "ScriptEventListener:{\"creator\":\"" + creatorName + "\", \"event\":\"" + event + "\"}";
    }
}
