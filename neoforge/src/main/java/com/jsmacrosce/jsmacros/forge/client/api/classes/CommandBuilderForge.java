package com.jsmacrosce.jsmacros.forge.client.api.classes;

import com.jsmacrosce.jsmacros.client.api.classes.inventory.ClientCommandRegistry;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.LocalCommandBuilder;
import com.jsmacrosce.jsmacros.client.util.CommandCompat;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.neoforge.client.ClientCommandHandler;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

//? if >=26.4 {
/*import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
*///?}

public class CommandBuilderForge extends LocalCommandBuilder {
    //? if >=26.4 {
    /*static final ClientCommandRegistry<CommandSourceStack> COMMANDS = new ClientCommandRegistry<>(
            ClientCommandHandler::getDispatcher, CommandCompat::stackArgument, LocalSuggestionProvider::new);
    *///?} else {
    static final ClientCommandRegistry<CommandSourceStack> COMMANDS = new ClientCommandRegistry<>(
            ClientCommandHandler::getDispatcher, CommandCompat::nativeArgument, callback -> callback::suggest);
    //?}

    public CommandBuilderForge(String name) {
        super(name, COMMANDS);
    }

    public static void onRegisterEvent(RegisterClientCommandsEvent event) {
        COMMANDS.install(event.getDispatcher(), event.getBuildContext());
    }

    //? if >=26.4 {
    /*public record LocalSuggestionProvider(LocalSuggestions callback) implements SuggestionProvider<CommandSourceStack> {
        @Override
        public CompletableFuture<Suggestions> getSuggestions(CommandContext<CommandSourceStack> context,
                SuggestionsBuilder builder) throws CommandSyntaxException {
            return callback.suggest(context, builder);
        }
    }
    *///?}
}
