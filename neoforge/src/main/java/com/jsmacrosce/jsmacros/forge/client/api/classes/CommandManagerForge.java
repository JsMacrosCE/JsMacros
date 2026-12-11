package com.jsmacrosce.jsmacros.forge.client.api.classes;

import com.jsmacrosce.jsmacros.client.api.classes.inventory.CommandBuilder;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.CommandManager;
import com.jsmacrosce.jsmacros.client.api.helper.CommandNodeHelper;
import com.mojang.brigadier.CommandDispatcher;

public class CommandManagerForge extends CommandManager {
    @Override
    protected <C> CommandDispatcher<C> autocomplete(CommandDispatcher<C> dispatcher) {
        return CommandBuilderForge.COMMANDS.autocomplete(dispatcher);
    }

    @Override
    public CommandBuilder createCommandBuilder(String name) {
        return new CommandBuilderForge(name);
    }

    @Override
    public CommandNodeHelper unregisterCommand(String command) throws IllegalAccessException {
        return CommandBuilderForge.COMMANDS.unregister(command);
    }

    @Override
    public void reRegisterCommand(CommandNodeHelper node) {
        CommandBuilderForge.COMMANDS.restore(node);
    }
}
