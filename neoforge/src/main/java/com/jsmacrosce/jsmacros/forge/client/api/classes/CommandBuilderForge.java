package com.jsmacrosce.jsmacros.forge.client.api.classes;

import com.jsmacrosce.jsmacros.client.api.classes.inventory.ClientCommandRegistry;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.LocalCommandBuilder;
import com.jsmacrosce.jsmacros.client.util.CommandCompat;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.neoforge.client.ClientCommandHandler;

public class CommandBuilderForge extends LocalCommandBuilder {
    static final ClientCommandRegistry<CommandSourceStack> COMMANDS = new ClientCommandRegistry<>(
            ClientCommandHandler::getDispatcher, CommandCompat::stackArgument, callback -> callback::suggest);

    public CommandBuilderForge(String name) {
        super(name, COMMANDS);
    }

    public static boolean consumeRejectedReplacement(boolean handled, String command) {
        return COMMANDS.consumeRejectedReplacement(handled, command);
    }

    public static <C> void install(CommandDispatcher<C> completion, CommandBuildContext context) {
        COMMANDS.install(ClientCommandHandler.getDispatcher(), completion, context);
    }
}
