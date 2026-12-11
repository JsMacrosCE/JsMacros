package com.jsmacrosce.jsmacros.client.api.classes.inventory;

import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.JsMacrosClient;
import com.jsmacrosce.jsmacros.client.access.CommandNodeAccessor;
import com.jsmacrosce.jsmacros.client.access.IChatHud;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.CommandBuilder.LocalSuggestions;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.LocalCommandBuilder.Definition;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.LocalCommandBuilder.Projection;
import com.jsmacrosce.jsmacros.client.api.helper.CommandNodeHelper;
import com.jsmacrosce.jsmacros.client.util.ClientThread;
import com.jsmacrosce.jsmacros.client.util.CommandCompat;
import com.jsmacrosce.jsmacros.client.util.GuiCompat;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.CompletionException;
import java.util.function.Function;
import java.util.function.Supplier;

/** Keeps script commands across connections and publishes new nodes for each connection. */
@DocletIgnore
public final class ClientCommandRegistry<S> {
    private final Map<String, Registration> registrations = new LinkedHashMap<>();
    private final Map<CommandDispatcher<?>, Map<String, Publication>> installed = new WeakHashMap<>();
    private final Supplier<CommandDispatcher<S>> executionDispatcher;
    private final Projection<S> execution;

    public ClientCommandRegistry(Supplier<CommandDispatcher<S>> executionDispatcher,
            Function<ArgumentType<?>, ArgumentType<?>> arguments, Function<LocalSuggestions, SuggestionProvider<S>> suggestions) {
        this.executionDispatcher = executionDispatcher;
        this.execution = new Projection<>(true, arguments, suggestions);
    }

    public synchronized <C> void install(CommandDispatcher<S> dispatcher, CommandDispatcher<C> completion,
            CommandBuildContext context) {
        try {
            for (Registration registration : registrations.values()) {
                String name = registration.definition.name();
                if (!registration.forced && hasCollision(name, dispatcher, completion)) {
                    removeInstalled(dispatcher, name);
                    removeInstalled(completion, name);
                } else {
                    publish(registration, dispatcher, completion, context);
                }
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot install script commands", e);
        }
    }

    public synchronized <C> void refresh(CommandDispatcher<C> completion, CommandBuildContext context, Runnable merge) {
        var dispatcher = executionDispatcher.get();
        try {
            // Fabric copies active client commands into the server's completion tree. Keep our
            // nodes out of that merge so a same-named server command is left intact.
            removeInstalled(dispatcher);
            removeInstalled(completion);
            merge.run();
            install(dispatcher, completion, context);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot refresh script commands", e);
        }
    }

    void register(Registration registration) {
        try {
            onClientThread(() -> {
                var connection = Minecraft.getInstance().getConnection();
                put(registration, liveExecution(connection), liveCompletion(connection),
                        connection == null ? null : CommandCompat.buildContext(connection));
                return null;
            });
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot replace command " + registration.definition.name(), e);
        }
    }

    synchronized <C> void put(Registration registration, CommandDispatcher<S> dispatcher,
            CommandDispatcher<C> completion, CommandBuildContext context) throws IllegalAccessException {
        String name = registration.definition.name();
        if (!registration.forced && hasCollision(name, dispatcher, completion)) {
            throw new IllegalArgumentException("A command named " + name + " already exists");
        }
        publish(registration, dispatcher, completion, context);
        registrations.put(name, registration);
    }

    private <C> void publish(Registration registration, CommandDispatcher<S> dispatcher,
            CommandDispatcher<C> completion, CommandBuildContext context) throws IllegalAccessException {
        // Build both nodes before changing either live tree.
        Definition definition = registration.definition;
        var executable = dispatcher == null ? null : definition.build(context, execution).build();
        var suggestions = completion == null ? null : definition.build(context, ClientCommandRegistry.<C>completionProjection()).build();
        replaceInstalled(dispatcher, executable, false);
        replaceInstalled(completion, suggestions, registration.forced);
    }

    private boolean hasCollision(String name, CommandDispatcher<?> execution, CommandDispatcher<?> completion) {
        return hasForeignNode(execution, name) || hasForeignNode(completion, name);
    }

    private boolean hasForeignNode(CommandDispatcher<?> dispatcher, String name) {
        var node = child(dispatcher, name);
        var publication = publication(dispatcher, name);
        return node != null && (publication == null || publication.node != node || publication.displaced != null);
    }

    private Publication publication(CommandDispatcher<?> dispatcher, String name) {
        var commands = installed.get(dispatcher);
        return commands == null ? null : commands.get(name);
    }

    private <C> void replaceInstalled(CommandDispatcher<C> dispatcher, CommandNode<C> node, boolean autocompleteOnly) throws IllegalAccessException {
        if (node == null) return;
        String name = node.getName();
        removeInstalled(dispatcher, name);
        CommandNode<C> displaced = null;
        // The client still needs the original command node to validate and sign server-bound input.
        if (!autocompleteOnly) {
            displaced = CommandNodeAccessor.remove(dispatcher.getRoot(), name);
            dispatcher.getRoot().addChild(node);
        }
        installed.computeIfAbsent(dispatcher, ignored -> new LinkedHashMap<>())
                .put(name, new Publication(node, displaced, autocompleteOnly));
    }

    public synchronized <C> CommandDispatcher<C> autocomplete(CommandDispatcher<C> dispatcher) {
        var commands = installed.get(dispatcher);
        if (commands == null || commands.values().stream().noneMatch(Publication::autocompleteOnly)) return dispatcher;
        var view = new CommandDispatcher<C>();
        for (var node : dispatcher.getRoot().getChildren()) {
            var publication = commands.get(node.getName());
            if (publication == null || !publication.autocompleteOnly) view.getRoot().addChild(node);
        }
        for (var publication : commands.values()) {
            if (publication.autocompleteOnly) addChild(view, publication.node);
        }
        return view;
    }

    public boolean consumeRejectedReplacement(boolean handled, String input) {
        if (handled) return true;
        var usage = replacementUsage(executionDispatcher.get(), input);
        if (usage == null) return false;
        var chat = (IChatHud) GuiCompat.hud(Minecraft.getInstance()).getChat();
        var message = CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().create().getRawMessage();
        chat.jsmacros_addMessageBypass(ComponentUtils.fromMessage(message).copy().withStyle(ChatFormatting.RED));
        for (String line : usage) {
            chat.jsmacros_addMessageBypass(Component.literal(line).withStyle(ChatFormatting.GRAY));
        }
        return true;
    }

    synchronized List<String> replacementUsage(CommandDispatcher<S> dispatcher, String input) {
        int separator = input.indexOf(' ');
        String name = separator == -1 ? input : input.substring(0, separator);
        var registration = registrations.get(name);
        var publication = publication(dispatcher, name);
        var node = child(dispatcher, name);
        if (registration == null || !registration.forced || publication == null
                || node != publication.node) return null;
        return Arrays.stream(dispatcher.getAllUsage(node, null, false))
                .map(usage -> usage.isEmpty() ? "/" + name : "/" + name + " " + usage)
                .toList();
    }

    private void removeInstalled(CommandDispatcher<?> dispatcher) throws IllegalAccessException {
        var commands = installed.get(dispatcher);
        if (commands != null) {
            for (String name : List.copyOf(commands.keySet())) {
                removeInstalled(dispatcher, name);
            }
        }
    }

    private CommandNode<?> removeInstalled(CommandDispatcher<?> dispatcher, String name) throws IllegalAccessException {
        var publication = forgetInstalled(dispatcher, name);
        if (publication == null) return null;
        if (!publication.autocompleteOnly && child(dispatcher, name) == publication.node) {
            CommandNodeAccessor.remove(dispatcher.getRoot(), name);
            addChild(dispatcher, publication.displaced);
        }
        return publication.node;
    }

    private Publication forgetInstalled(CommandDispatcher<?> dispatcher, String name) {
        var commands = installed.get(dispatcher);
        return commands == null ? null : commands.remove(name);
    }

    private static <C> Projection<C> completionProjection() {
        return new Projection<>(false, CommandCompat::nativeArgument, callback -> callback::suggest);
    }

    void unregister(String name, Object owner) throws IllegalAccessException {
        onClientThread(() -> {
            var connection = Minecraft.getInstance().getConnection();
            unregister(name, owner, liveExecution(connection), liveCompletion(connection));
            return null;
        });
    }

    synchronized void unregister(String name, Object owner, CommandDispatcher<S> dispatcher,
            CommandDispatcher<?> completion) throws IllegalAccessException {
        var current = registrations.get(name);
        if (current != null && current.owner == owner) {
            removeInstalled(dispatcher, name);
            removeInstalled(completion, name);
            registrations.remove(name);
        }
    }

    public CommandNodeHelper unregister(String name) throws IllegalAccessException {
        return onClientThread(() -> remove(name));
    }

    private CommandNodeHelper remove(String name) throws IllegalAccessException {
        var connection = Minecraft.getInstance().getConnection();
        return remove(name, liveExecution(connection), liveCompletion(connection));
    }

    synchronized CommandNodeHelper remove(String name, CommandDispatcher<S> dispatcher,
            CommandDispatcher<?> completion) throws IllegalAccessException {
        Registration registration = registrations.get(name);
        CommandNode<?> executable;
        CommandNode<?> suggestions;
        if (registration != null && registration.forced) {
            executable = removeInstalled(dispatcher, name);
            suggestions = removeInstalled(completion, name);
        } else {
            executable = dispatcher == null ? null : CommandNodeAccessor.remove(dispatcher.getRoot(), name);
            suggestions = completion == null ? null : CommandNodeAccessor.remove(completion.getRoot(), name);
            forgetInstalled(dispatcher, name);
            forgetInstalled(completion, name);
        }
        registrations.remove(name);
        return registration == null && executable == null && suggestions == null ? null
                : new RemovedCommand(name, suggestions, executable, registration, completion, dispatcher);
    }

    public void restore(CommandNodeHelper node) {
        try {
            onClientThread(() -> {
                var connection = Minecraft.getInstance().getConnection();
                restore(node, liveExecution(connection), liveCompletion(connection),
                        connection == null ? null : CommandCompat.buildContext(connection));
                return null;
            });
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot restore command", e);
        }
    }

    synchronized <C> void restore(CommandNodeHelper node, CommandDispatcher<S> dispatcher, CommandDispatcher<C> completion,
            CommandBuildContext context) throws IllegalAccessException {
        if (!(node instanceof RemovedCommand removed)) {
            restoreNode(dispatcher, node.fabric);
            restoreNode(completion, node.getRaw());
            return;
        }
        boolean sameTrees = removed.completion.get() == completion && removed.execution.get() == dispatcher;
        if (!sameTrees && removed.registration == null) return;

        String name = removed.name;
        if (registrations.containsKey(name)) {
            throw new IllegalArgumentException("A command named " + name + " already exists");
        }
        if (removed.registration != null) {
            put(removed.registration, dispatcher, completion, context);
        } else {
            if (child(dispatcher, name) != null || child(completion, name) != null) {
                throw new IllegalArgumentException("A command named " + name + " already exists");
            }
            restoreNode(dispatcher, node.fabric);
            restoreNode(completion, node.getRaw());
        }
    }

    private CommandDispatcher<S> liveExecution(ClientPacketListener connection) {
        return connection == null ? null : executionDispatcher.get();
    }

    private static CommandDispatcher<?> liveCompletion(ClientPacketListener connection) {
        return connection == null ? null : CommandCompat.completionDispatcher(connection);
    }

    private static <C> CommandNode<C> child(CommandDispatcher<C> dispatcher, String name) {
        return dispatcher == null ? null : dispatcher.getRoot().getChild(name);
    }

    private static void restoreNode(CommandDispatcher<?> dispatcher, CommandNode<?> node) {
        if (node != null && child(dispatcher, node.getName()) == null) {
            addChild(dispatcher, node);
        }
    }

    @SuppressWarnings("unchecked")
    private static <C> void addChild(CommandDispatcher<C> dispatcher, CommandNode<?> node) {
        if (dispatcher != null && node != null) dispatcher.getRoot().addChild((CommandNode<C>) node);
    }

    record Registration(Definition definition, Object owner, boolean forced) {}

    private record Publication(CommandNode<?> node, CommandNode<?> displaced, boolean autocompleteOnly) {}

    @FunctionalInterface
    private interface Change<T> {
        T apply() throws IllegalAccessException;
    }

    private static <T> T onClientThread(Change<T> change) throws IllegalAccessException {
        try {
            return ClientThread.await(JsMacrosClient.clientCore, () -> {
                try {
                    return change.apply();
                } catch (IllegalAccessException e) {
                    throw new CompletionException(e);
                }
            });
        } catch (CompletionException e) {
            if (e.getCause() instanceof IllegalAccessException failure) throw failure;
            if (e.getCause() instanceof RuntimeException failure) throw failure;
            throw e;
        }
    }

    @DocletIgnore
    private static final class RemovedCommand extends CommandNodeHelper {
        private final String name;
        private final Registration registration;
        private final WeakReference<CommandDispatcher<?>> completion;
        private final WeakReference<CommandDispatcher<?>> execution;

        private RemovedCommand(String name, CommandNode<?> suggestions, CommandNode<?> executable, Registration registration,
                CommandDispatcher<?> completion, CommandDispatcher<?> execution) {
            super(suggestions, executable);
            this.name = name;
            this.registration = registration;
            this.completion = new WeakReference<>(completion);
            this.execution = new WeakReference<>(execution);
        }
    }
}
