package com.jsmacrosce.jsmacros.fabric.client.api.classes;

import com.jsmacrosce.jsmacros.client.api.classes.inventory.CommandBuilder;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.CommandManager;
import com.jsmacrosce.jsmacros.client.api.helper.CommandNodeHelper;
import com.mojang.brigadier.CommandDispatcher;

public class CommandManagerFabric extends CommandManager {
    @Override
    protected <C> CommandDispatcher<C> autocomplete(CommandDispatcher<C> dispatcher) {
        return CommandBuilderFabric.COMMANDS.autocomplete(dispatcher);
    }

    @Override
    public CommandBuilder createCommandBuilder(String name) {
        return new CommandBuilderFabric(name);
    }

    @Override
    public CommandNodeHelper unregisterCommand(String command) throws IllegalAccessException {
        return CommandBuilderFabric.COMMANDS.unregister(command);
    }

    @Override
    public void reRegisterCommand(CommandNodeHelper node) {
        CommandBuilderFabric.COMMANDS.restore(node);
    }
}
