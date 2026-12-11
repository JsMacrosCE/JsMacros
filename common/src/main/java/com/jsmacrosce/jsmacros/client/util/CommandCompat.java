package com.jsmacrosce.jsmacros.client.util;

import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.CommandManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.suggestion.Suggestions;
//? if >=26.4 {
/*import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandBox;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.LongArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.ValidationWrapper;
*///?}
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.CommandBuildContext;

import java.util.concurrent.CompletableFuture;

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

    public static CommandBuildContext buildContext(ClientPacketListener connection) {
        //? if >=26.4 {
        /*return CommandBuildContext.simple(connection.enabledFeatures());
        *///?} else {
        return CommandBuildContext.simple(connection.registryAccess(), connection.enabledFeatures());
        //?}
    }

    //? if >=26.4 {
    /*public static SuggestionBox autocompleteBox(SuggestionBox original) {
        var view = CommandManager.autocompleteDispatcher(original.dispatcher);
        return view == original.dispatcher ? original : new SuggestionBox(view);
    }
    *///?}

    // Brigadier requires the source type to match the dispatcher, so keep the typed connection calls here.
    public static CompletableFuture<Suggestions> suggestions(ClientPacketListener connection, String commandPart) {
        //? if >=26.4 {
        /*return autocompleteBox(connection.commandSuggestions())
                .parse(commandPart, connection.getSuggestionsProvider()).computeSuggestions();
        *///?} else {
        var dispatcher = CommandManager.autocompleteDispatcher(connection.getCommands());
        return dispatcher.getCompletionSuggestions(dispatcher.parse(commandPart, connection.getSuggestionsProvider()));
        //?}
    }

    public static ArgumentType<?> nativeArgument(ArgumentType<?> type) {
        //? if >=26.4 {
        /*return switch (type) {
            case BoolArgumentType ignored -> BooleanArgument.bool();
            case IntegerArgumentType integer -> IntegerArgument.integer(integer.getMinimum(), integer.getMaximum());
            case LongArgumentType longType -> LongArgument.longArg(longType.getMinimum(), longType.getMaximum());
            case DoubleArgumentType doubleType -> DoubleArgument.doubleArg(doubleType.getMinimum(), doubleType.getMaximum());
            case StringArgumentType string -> switch (string.getType()) {
                case SINGLE_WORD -> StringArgument.word();
                case QUOTABLE_PHRASE -> StringArgument.string();
                case GREEDY_PHRASE -> StringArgument.greedyString();
            };
            default -> type;
        };
        *///?} else {
        return type;
        //?}
    }

    // A loader that executes Brigadier with a CommandSourceStack must supply the client parse context
    // when the native argument needs one. Earlier versions parse the native argument directly.
    public static ArgumentType<?> stackArgument(ArgumentType<?> type) {
        //? if >=26.4 {
        /*var argument = nativeArgument(type);
        return argument instanceof SerializableArgument.ContextfulBrigadierWrapper<?> wrapper
                ? new StackArgument<>(wrapper.argument()) : argument;
        *///?} else {
        return nativeArgument(type);
        //?}
    }

    //? if >=26.4 {
    /*private record StackArgument<T>(SerializableArgument<T> argument) implements SerializableArgument.BrigadierWrapper<T> {
        @Override
        public T parse(StringReader reader) throws CommandSyntaxException {
            return argument.parse(reader, CommandBox.grabParseContext());
        }

        @Override
        public <S> T parse(StringReader reader, S source) throws CommandSyntaxException {
            if (source instanceof CommandSourceStack stack) {
                var features = stack.enabledFeatures();
                return argument.parse(reader, new ParseContext.Simple(stack.permissions(),
                        stack.holderLookups().filterFeatures(features), features, ValidationWrapper.Provider.LAZY));
            }
            return argument.toBrigadier().parse(reader, source);
        }
    }
    *///?}
}
