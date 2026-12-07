package com.jsmacrosce.jsmacros.fabric.client.api.classes;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.CommandBuildContext;
import com.jsmacrosce.Pair;
import com.jsmacrosce.jsmacros.client.access.CommandNodeAccessor;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.CommandBuilder;
import com.jsmacrosce.jsmacros.client.api.helper.CommandContextHelper;
import com.jsmacrosce.jsmacros.client.util.CommandCompat;
import com.jsmacrosce.jsmacros.core.MethodWrapper;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;
import java.util.function.Function;
import java.util.function.Supplier;

public class CommandBuilderFabric extends CommandBuilder {
    private static final Map<String, Function<CommandBuildContext, ArgumentBuilder<FabricClientCommandSource, ?>>> commands = new HashMap<>();

    private final String name;
    private final Stack<Pair<Boolean, Function<CommandBuildContext, ArgumentBuilder<FabricClientCommandSource, ?>>>> pointer = new Stack<>();

    public CommandBuilderFabric(String name) {
        Function<CommandBuildContext, ArgumentBuilder<FabricClientCommandSource, ?>> head = (a) -> ClientCommandManager.literal(name);
        this.name = name;
        pointer.push(new Pair<>(false, head));
    }

    @Override
    protected void argument(String name, Supplier<ArgumentType<?>> type) {
        pointer.push(new Pair<>(true, (e) -> ClientCommandManager.argument(name, type.get())));
    }

    @Override
    protected void argument(String name, Function<CommandBuildContext, ArgumentType<?>> type) {
        pointer.push(new Pair<>(true, (e) -> ClientCommandManager.argument(name, type.apply(e))));
    }

    @Override
    public CommandBuilder literalArg(String name) {
        pointer.push(new Pair<>(false, (e) -> ClientCommandManager.literal(name)));
        return this;
    }

    @Override
    public CommandBuilder executes(MethodWrapper<CommandContextHelper, Object, Object, ?> callback) {
        Pair<Boolean, Function<CommandBuildContext, ArgumentBuilder<FabricClientCommandSource, ?>>> arg = pointer.pop();
        pointer.push(new Pair<>(arg.getT(), arg.getU().andThen((e) -> e.executes((ctx) -> internalExecutes(ctx, callback)))));
        return this;
    }

    @Override
    protected <S> void suggests(SuggestionProvider<S> suggestionProvider) {
        Pair<Boolean, Function<CommandBuildContext, ArgumentBuilder<FabricClientCommandSource, ?>>> arg = pointer.pop();
        if (!arg.getT()) {
            throw new AssertionError("SuggestionProvider can only be used on non-literal arguments");
        }
        pointer.push(new Pair<>(true, arg.getU().andThen((e) -> ((RequiredArgumentBuilder) e).suggests(suggestionProvider))));
    }

    @Override
    public CommandBuilder or() {
        if (pointer.size() > 1) {
            Function<CommandBuildContext, ArgumentBuilder<FabricClientCommandSource, ?>> oldarg = pointer.pop().getU();
            Pair<Boolean, Function<CommandBuildContext, ArgumentBuilder<FabricClientCommandSource, ?>>> arg = pointer.pop();
            Function<CommandBuildContext, ArgumentBuilder<FabricClientCommandSource, ?>> u = arg.getU();
            pointer.push(new Pair<>(arg.getT(), (ctx) -> u.andThen((e) -> e.then(oldarg.apply(ctx))).apply(ctx)));
        } else {
            throw new AssertionError("Can't use or() on the head of the command");
        }
        return this;
    }

    @Override
    public CommandBuilder or(int argLevel) {
        argLevel = Math.max(1, argLevel);
        while (pointer.size() > argLevel) {
            Function<CommandBuildContext, ArgumentBuilder<FabricClientCommandSource, ?>> oldarg = pointer.pop().getU();
            Pair<Boolean, Function<CommandBuildContext, ArgumentBuilder<FabricClientCommandSource, ?>>> arg = pointer.pop();
            Function<CommandBuildContext, ArgumentBuilder<FabricClientCommandSource, ?>> u = arg.getU();
            pointer.push(new Pair<>(arg.getT(), (ctx) -> u.andThen((e) -> e.then(oldarg.apply(ctx))).apply(ctx)));
        }
        return this;
    }

    @Override
    public CommandBuilder register() {
        or(1);
        CommandDispatcher<FabricClientCommandSource> dispatcher = ClientCommandManager.getActiveDispatcher();
        Function<CommandBuildContext, ArgumentBuilder<FabricClientCommandSource, ?>> head = pointer.pop().getU();
        if (dispatcher != null) {
            ClientPacketListener networkHandler = Minecraft.getInstance().getConnection();
            if (networkHandler != null) {
                //? if >=26.4 {
                /*CommandBuildContext context = CommandBuildContext.simple(networkHandler.enabledFeatures());
                *///?} else {
                CommandBuildContext context = CommandBuildContext.simple(networkHandler.registryAccess(), networkHandler.enabledFeatures());
                //?}
                LiteralArgumentBuilder lb = (LiteralArgumentBuilder) head.apply(context);
                dispatcher.register(lb);
                ((CommandDispatcher) CommandCompat.completionDispatcher(networkHandler)).register(lb);
            }
        }
        commands.put(name, head);
        return this;
    }

    @Override
    public CommandBuilder unregister() throws IllegalAccessException {
        CommandDispatcher<FabricClientCommandSource> dispatcher = ClientCommandManager.getActiveDispatcher();
        if (dispatcher != null) {
            CommandNodeAccessor.remove(dispatcher.getRoot(), name);
        }
        ClientPacketListener p = Minecraft.getInstance().getConnection();
        if (p != null) {
            CommandDispatcher<?> cd = CommandCompat.completionDispatcher(p);
            CommandNodeAccessor.remove(cd.getRoot(), name);
        }
        commands.remove(name);
        return this;
    }

    public static void registerEvent() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            for (Function<CommandBuildContext, ArgumentBuilder<FabricClientCommandSource, ?>> command : commands.values()) {
                dispatcher.register((LiteralArgumentBuilder<FabricClientCommandSource>) command.apply(registryAccess));
            }
        });
    }

}
