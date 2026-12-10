package com.jsmacrosce.jsmacros.client.util;

import com.jsmacrosce.doclet.DocletIgnore;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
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
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.LongArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.ValidationWrapper;
*///?}
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;

@DocletIgnore
public final class CommandCompat {
    private CommandCompat() {
    }

    //? if >=26.4 {
    /*public static CommandDispatcher<SharedSuggestionProvider> completionDispatcher(ClientPacketListener connection) {
    *///?} else if >1.21.5 {
    public static CommandDispatcher<ClientSuggestionProvider> completionDispatcher(ClientPacketListener connection) {
    //?} else {
    /*public static CommandDispatcher<SharedSuggestionProvider> completionDispatcher(ClientPacketListener connection) {
    *///?}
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

    // A loader that executes Brigadier with a CommandSourceStack must supply the client parse context.
    //? if >=26.4 {
    /*public static ArgumentType<?> stackArgument(ArgumentType<?> type) {
        var argument = nativeArgument(type);
        return argument instanceof SerializableArgument.ContextfulBrigadierWrapper<?> wrapper
                ? new StackArgument<>(wrapper.argument()) : argument;
    }

    private record StackArgument<T>(SerializableArgument<T> argument) implements SerializableArgument.BrigadierWrapper<T> {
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
