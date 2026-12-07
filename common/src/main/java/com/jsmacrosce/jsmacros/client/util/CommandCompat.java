package com.jsmacrosce.jsmacros.client.util;

import com.jsmacrosce.doclet.DocletIgnore;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.client.multiplayer.ClientPacketListener;

@DocletIgnore
public final class CommandCompat {
    private CommandCompat() {
    }

    public static CommandDispatcher<?> completionDispatcher(ClientPacketListener connection) {
        //? if >=26.4 {
        /*return connection.commandSuggestions().dispatcher;
        *///?} else {
        return connection.getCommands();
        //?}
    }
}
