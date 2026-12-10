package com.jsmacrosce.jsmacros.fabric.client.api.classes;

import com.jsmacrosce.jsmacros.client.api.classes.inventory.ClientCommandRegistry;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.LocalCommandBuilder;
import com.jsmacrosce.jsmacros.client.util.CommandCompat;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

public class CommandBuilderFabric extends LocalCommandBuilder {
    static final ClientCommandRegistry<FabricClientCommandSource> COMMANDS = new ClientCommandRegistry<>(
            ClientCommandManager::getActiveDispatcher, CommandCompat::nativeArgument, callback -> callback::suggest);

    public CommandBuilderFabric(String name) {
        super(name, COMMANDS);
    }

    public static void registerEvent() {
        ClientCommandRegistrationCallback.EVENT.register(COMMANDS::install);
    }
}
