package com.jsmacrosce.jsmacros.client.api.classes.inventory;

import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.ClientCommandRegistry.Registration;
import com.jsmacrosce.jsmacros.client.api.helper.CommandContextHelper;
import com.jsmacrosce.jsmacros.core.MethodWrapper;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandBuildContext;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

@DocletIgnore
public class LocalCommandBuilder extends CommandBuilder {
    private final ClientCommandRegistry<?> registry;
    private final Object owner = new Object();
    private final List<Node> branch = new ArrayList<>();
    private final Node root;

    protected LocalCommandBuilder(String name, ClientCommandRegistry<?> registry) {
        this.registry = registry;
        root = new Node(name, null);
        branch.add(root);
    }

    @Override
    protected void argument(String name, Supplier<ArgumentType<?>> type) {
        argument(name, context -> type.get());
    }

    @Override
    protected void argument(String name, Function<CommandBuildContext, ArgumentType<?>> type) {
        append(new Node(name, type));
    }

    @Override
    public CommandBuilder literalArg(String name) {
        append(new Node(name, null));
        return this;
    }

    private void append(Node node) {
        branch.getLast().children.add(node);
        branch.add(node);
    }

    @Override
    public CommandBuilder executes(MethodWrapper<CommandContextHelper, Object, Object, ?> callback) {
        branch.getLast().execute = context -> internalExecutes(context, callback);
        return this;
    }

    @Override
    protected <S> void suggests(SuggestionProvider<S> provider) {
        // Retain the Java extension point. Built-in script callbacks use the wildcard context below.
        localSuggestions((context, builder) -> invokeLegacyProvider(provider, context, builder));
    }

    @SuppressWarnings("unchecked")
    private static <S> CompletableFuture<Suggestions> invokeLegacyProvider(SuggestionProvider<S> provider,
            CommandContext<?> context, SuggestionsBuilder builder) throws CommandSyntaxException {
        return provider.getSuggestions((CommandContext<S>) context, builder);
    }

    @Override
    protected void localSuggestions(LocalSuggestions suggestions) {
        Node current = branch.getLast();
        if (current.type == null) {
            throw new AssertionError("SuggestionProvider can only be used on non-literal arguments");
        }
        current.suggestions = suggestions;
    }

    @Override
    public CommandBuilder or() {
        if (branch.size() == 1) {
            throw new AssertionError("Can't use or() on the head of the command");
        }
        branch.removeLast();
        return this;
    }

    @Override
    public CommandBuilder or(int depth) {
        int index = Math.max(1, depth);
        if (index < branch.size()) {
            branch.subList(index, branch.size()).clear();
        }
        return this;
    }

    @Override
    public CommandBuilder register() {
        return register(false);
    }

    @Override
    public CommandBuilder forceRegister() {
        return register(true);
    }

    private CommandBuilder register(boolean forced) {
        Definition next = definition();
        registry.register(new Registration(next, owner, forced));
        or(1);
        return this;
    }

    Definition definition() {
        return root.snapshot();
    }

    @Override
    public CommandBuilder unregister() throws IllegalAccessException {
        registry.unregister(root.name, owner);
        return this;
    }

    private static final class Node {
        private final String name;
        private final Function<CommandBuildContext, ArgumentType<?>> type;
        private final List<Node> children = new ArrayList<>();
        private ToIntFunction<CommandContext<?>> execute;
        private LocalSuggestions suggestions;

        private Node(String name, Function<CommandBuildContext, ArgumentType<?>> type) {
            this.name = name;
            this.type = type;
        }

        private Definition snapshot() {
            return new Definition(name, type, children.stream().map(Node::snapshot).toList(), execute, suggestions);
        }
    }

    record Definition(String name, Function<CommandBuildContext, ArgumentType<?>> type, List<Definition> children,
            ToIntFunction<CommandContext<?>> execute, LocalSuggestions suggestions) {
        <S> LiteralArgumentBuilder<S> build(CommandBuildContext context, Projection<S> projection) {
            return (LiteralArgumentBuilder<S>) buildNode(context, projection);
        }

        private <S> ArgumentBuilder<S, ?> buildNode(CommandBuildContext context, Projection<S> projection) {
            ArgumentBuilder<S, ?> result;
            if (type == null) {
                result = LiteralArgumentBuilder.literal(name);
            } else {
                var argument = buildArgument(projection.arguments.apply(type.apply(context)), projection);
                if (suggestions != null) {
                    argument.suggests(projection.suggestions.apply(suggestions));
                }
                result = argument;
            }
            if (execute != null) {
                if (projection.executes) {
                    result.executes(execute::applyAsInt);
                } else {
                    result.executes(ignored -> 0);
                }
            }
            for (Definition child : children) {
                result.then(child.buildNode(context, projection));
            }
            return result;
        }

        private <S, T> RequiredArgumentBuilder<S, T> buildArgument(ArgumentType<T> argument, Projection<S> projection) {
            return RequiredArgumentBuilder.argument(name, argument);
        }
    }

    record Projection<S>(boolean executes, Function<ArgumentType<?>, ArgumentType<?>> arguments,
            Function<LocalSuggestions, SuggestionProvider<S>> suggestions) {
    }
}
