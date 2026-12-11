package com.jsmacrosce.jsmacros.client.util;

import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.core.Core;
import net.minecraft.client.Minecraft;

import java.util.function.Supplier;

@DocletIgnore
public final class ClientThread {
    private ClientThread() {
    }

    public static <T> T await(Core<?, ?> runner, Supplier<T> action) {
        // The client thread is already waiting for a joined callback.
        if (runner.profile.checkJoinedThreadStack()) return action.get();

        return Minecraft.getInstance().submit(action).join();
    }
}
