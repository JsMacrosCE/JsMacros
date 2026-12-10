package com.jsmacrosce.jsmacros.forge.client.api.classes;

import com.jsmacrosce.jsmacros.client.api.classes.inventory.CommandBuilder;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.CommandManager;
import com.jsmacrosce.jsmacros.client.api.helper.CommandNodeHelper;

public class CommandManagerForge extends CommandManager {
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
