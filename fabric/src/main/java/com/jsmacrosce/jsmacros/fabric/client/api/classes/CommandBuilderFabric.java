package com.jsmacrosce.jsmacros.fabric.client.api.classes;

import com.jsmacrosce.jsmacros.client.api.classes.inventory.ClientCommandRegistry;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.LocalCommandBuilder;
import com.jsmacrosce.jsmacros.client.util.CommandCompat;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;

public class CommandBuilderFabric extends LocalCommandBuilder {
    static final ClientCommandRegistry<FabricClientCommandSource> COMMANDS = new ClientCommandRegistry<>(
            ClientCommandManager::getActiveDispatcher, CommandCompat::nativeArgument, callback -> callback::suggest);

    public CommandBuilderFabric(String name) {
        super(name, COMMANDS);
    }

    public static boolean consumeRejectedReplacement(boolean handled, String command) {
        return COMMANDS.consumeRejectedReplacement(handled, command);
    }

    //? if <26.4 {
    public static void installBeforeCommandList(ClientPacketListener connection) {
        COMMANDS.install(ClientCommandManager.getActiveDispatcher(), CommandCompat.completionDispatcher(connection),
                CommandCompat.buildContext(connection));
    }
    //?}

    public static <C> void refreshCompletion(ClientPacketListener connection, CommandDispatcher<C> completion, Runnable merge) {
        COMMANDS.refresh(completion, CommandCompat.buildContext(connection), merge);
    }
}
