package com.jsmacrosce.jsmacros.client.api.classes.inventory;

import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.JsMacrosClient;
import com.jsmacrosce.jsmacros.client.access.CommandNodeAccessor;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.CommandBuilder.LocalSuggestions;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.LocalCommandBuilder.Definition;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.LocalCommandBuilder.Projection;
import com.jsmacrosce.jsmacros.client.api.helper.CommandNodeHelper;
import com.jsmacrosce.jsmacros.client.util.CommandCompat;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.CommandBuildContext;

import java.lang.ref.WeakReference;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletionException;
import java.util.function.Function;
import java.util.function.Supplier;

/** Keeps script commands across connections and publishes new nodes for each connection. */
@DocletIgnore
public final class ClientCommandRegistry<S> {
    private final Map<String, Definition> definitions = new LinkedHashMap<>();
    private final Supplier<CommandDispatcher<S>> executionDispatcher;
    private final Projection<S> execution;

    public ClientCommandRegistry(Supplier<CommandDispatcher<S>> executionDispatcher,
            Function<ArgumentType<?>, ArgumentType<?>> arguments, Function<LocalSuggestions, SuggestionProvider<S>> suggestions) {
        this.executionDispatcher = executionDispatcher;
        this.execution = new Projection<>(true, arguments, suggestions);
    }

    public synchronized void install(CommandDispatcher<S> dispatcher, CommandBuildContext context) {
        for (Definition definition : definitions.values()) {
            if (dispatcher.getRoot().getChild(definition.name()) == null) {
                dispatcher.register(definition.build(context, execution));
            }
        }
    }

    void register(Definition definition) {
        try {
            onClientThread(() -> {
                put(definition);
                return null;
            });
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot replace command " + definition.name(), e);
        }
    }

    private void put(Definition definition) throws IllegalAccessException {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) {
            put(definition, null, null, null);
        } else {
            put(definition, executionDispatcher.get(), CommandCompat.completionDispatcher(connection),
                    CommandCompat.buildContext(connection));
        }
    }

    synchronized <C> void put(Definition definition, CommandDispatcher<S> dispatcher,
            CommandDispatcher<C> completion, CommandBuildContext context) throws IllegalAccessException {
        String name = definition.name();
        if (dispatcher != null && completion != null) {
            if (!definitions.containsKey(name)
                    && (dispatcher.getRoot().getChild(name) != null || completion.getRoot().getChild(name) != null)) {
                throw new IllegalArgumentException("A command named " + name + " already exists");
            }
            var executable = definition.build(context, execution).build();
            var suggestions = definition.build(context, ClientCommandRegistry.<C>completionProjection()).build();
            // Compile both copies before changing either live tree.
            CommandNodeAccessor.remove(dispatcher.getRoot(), name);
            CommandNodeAccessor.remove(completion.getRoot(), name);
            dispatcher.getRoot().addChild(executable);
            completion.getRoot().addChild(suggestions);
        }
        definitions.put(name, definition);
    }

    private static <C> Projection<C> completionProjection() {
        return new Projection<>(false, CommandCompat::nativeArgument, callback -> callback::suggest);
    }

    void unregister(Definition registration) throws IllegalAccessException {
        onClientThread(() -> {
            synchronized (this) {
                if (definitions.get(registration.name()) == registration) {
                    remove(registration.name());
                }
            }
            return null;
        });
    }

    public CommandNodeHelper unregister(String name) throws IllegalAccessException {
        return onClientThread(() -> remove(name));
    }

    private CommandNodeHelper remove(String name) throws IllegalAccessException {
        var connection = Minecraft.getInstance().getConnection();
        var dispatcher = connection == null ? null : executionDispatcher.get();
        var completion = connection == null ? null : CommandCompat.completionDispatcher(connection);
        return remove(name, dispatcher, completion);
    }

    synchronized CommandNodeHelper remove(String name, CommandDispatcher<S> dispatcher,
            CommandDispatcher<?> completion) throws IllegalAccessException {
        CommandNode<?> executable = dispatcher == null ? null : CommandNodeAccessor.remove(dispatcher.getRoot(), name);
        CommandNode<?> suggestions = completion == null ? null : CommandNodeAccessor.remove(completion.getRoot(), name);
        Definition definition = definitions.remove(name);
        return definition == null && executable == null && suggestions == null ? null
                : new RemovedCommand(suggestions, executable, definition, completion, dispatcher);
    }

    public void restore(CommandNodeHelper node) {
        try {
            onClientThread(() -> {
                if (node instanceof RemovedCommand removed && removed.definition != null) {
                    put(removed.definition);
                } else {
                    restoreNodes(node);
                }
                return null;
            });
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot restore command", e);
        }
    }

    private void restoreNodes(CommandNodeHelper node) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) return;
        var completion = CommandCompat.completionDispatcher(connection);
        var dispatcher = executionDispatcher.get();
        if (node instanceof RemovedCommand removed
                && (removed.completion.get() != completion || removed.execution.get() != dispatcher)) {
            return;
        }
        restoreNode(dispatcher, node.fabric);
        restoreNode(completion, node.getRaw());
    }

    @SuppressWarnings("unchecked")
    private static <C> void restoreNode(CommandDispatcher<C> dispatcher, CommandNode<?> node) {
        if (dispatcher != null && node != null && dispatcher.getRoot().getChild(node.getName()) == null) {
            dispatcher.getRoot().addChild((CommandNode<C>) node);
        }
    }

    @FunctionalInterface
    private interface Change<T> {
        T apply() throws IllegalAccessException;
    }

    private static <T> T onClientThread(Change<T> change) throws IllegalAccessException {
        // In a joined callback the client is already waiting for this thread.
        if (JsMacrosClient.clientCore.profile.checkJoinedThreadStack()) return change.apply();
        try {
            return Minecraft.getInstance().submit(() -> {
                try {
                    return change.apply();
                } catch (IllegalAccessException e) {
                    throw new CompletionException(e);
                }
            }).join();
        } catch (CompletionException e) {
            if (e.getCause() instanceof IllegalAccessException failure) throw failure;
            if (e.getCause() instanceof RuntimeException failure) throw failure;
            throw e;
        }
    }

    @DocletIgnore
    private static final class RemovedCommand extends CommandNodeHelper {
        private final Definition definition;
        private final WeakReference<CommandDispatcher<?>> completion;
        private final WeakReference<CommandDispatcher<?>> execution;

        private RemovedCommand(CommandNode<?> suggestions, CommandNode<?> executable, Definition definition,
                CommandDispatcher<?> completion, CommandDispatcher<?> execution) {
            super(suggestions, executable);
            this.definition = definition;
            this.completion = new WeakReference<>(completion);
            this.execution = new WeakReference<>(execution);
        }
    }
}
