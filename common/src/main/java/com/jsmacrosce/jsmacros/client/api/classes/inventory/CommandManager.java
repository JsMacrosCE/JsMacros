package com.jsmacrosce.jsmacros.client.api.classes.inventory;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.api.helper.CommandNodeHelper;
import com.jsmacrosce.jsmacros.client.util.CommandCompat;
import com.jsmacrosce.jsmacros.core.MethodWrapper;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Provides access to the client's command tree, command builders, and command autocomplete.
 * Obtain the shared instance with {@code Chat.getCommandManager()}.
 * <pre>
 * // list the commands in the current client command tree
 * for (const name of Chat.getCommandManager().getValidCommands()) {
 *   Chat.log(name);
 * }
 * // register one of our own
 * const command = Chat.getCommandManager().createCommandBuilder("hello");
 * command.literalArg("world")
 * .executes(JavaWrapper.methodToJava(function (ctx) {
 *   Chat.log("hello world");
 *   return true;
 * }));
 * command.register();
 * </pre>
 * @since 1.7.0
 */
@DocletCategory("Commands")
public abstract class CommandManager {
    /**
     * Shared command manager installed by the loader. Scripts should obtain it through
     * {@code Chat.getCommandManager()}.
     * @since 1.7.0
     */
    @ApiStatus.Internal
    @DocletIgnore
    public static CommandManager instance;
    private static final Minecraft mc = Minecraft.getInstance();

    @ApiStatus.Internal
    @DocletIgnore
    public static <C> CommandDispatcher<C> autocompleteDispatcher(CommandDispatcher<C> dispatcher) {
        return instance == null ? dispatcher : instance.autocomplete(dispatcher);
    }

    protected <C> CommandDispatcher<C> autocomplete(CommandDispatcher<C> dispatcher) {
        return dispatcher;
    }

    /**
     * @return names of the root command tree's direct children; empty when no connection is available
     * @since 1.7.0
     */
    public List<String> getValidCommands() {
        ClientPacketListener nh = Minecraft.getInstance().getConnection();
        if (nh == null) {
            return ImmutableList.of();
        }
        return autocompleteDispatcher(CommandCompat.completionDispatcher(nh)).getRoot().getChildren().stream()
                .map(CommandNode::getName).collect(Collectors.toList());
    }

    /**
     * Creates a builder for a client command. Call {@link CommandBuilder#register()} or
     * {@link CommandBuilder#forceRegister()} on the builder to register it.
     * @param name command name, without a leading slash
     * @return a builder initialized for that command
     * @since 1.7.0
     */
    public abstract CommandBuilder createCommandBuilder(String name);

    /**
     * Removes the JsMacros registration for this name, if one exists. The script command stays
     * removed on later connections. A same-named server or other mod command is left in place
     * or revealed if the script replaced it. If there is no JsMacros registration, this removes
     * the named command from the client's command lists without removing it from the server.
     * @param command name of the command to remove
     * @return a helper for the removed command node, for use with {@link #reRegisterCommand(CommandNodeHelper)}
     * @throws IllegalAccessException if the command cannot be reached for removal
     * @since 1.7.0
     */
    public abstract CommandNodeHelper unregisterCommand(String command) throws IllegalAccessException;

    /**
     * Re-registers a command previously removed with {@link #unregisterCommand(String)}.
     * Commands created by this manager can be restored after reconnecting. For a command from
     * the server or another mod, call this before disconnecting or before the server sends a
     * new command list. After either, this method ignores the saved node. A newer
     * registration is kept in place and causes an exception. Only a saved forced registration
     * can take over a name currently used by a server command or another mod.
     * @param node helper returned by {@link #unregisterCommand(String)}
     * @throws IllegalArgumentException if the name is taken and the saved command cannot replace it
     * @since 1.7.0
     */
    public abstract void reRegisterCommand(CommandNodeHelper node);

    /**
     * Requests autocomplete suggestions and passes their text values to the callback when the
     * asynchronous request completes. Requires a player to be present. The callback is skipped if
     * the connection changes before the request runs or before the suggestions arrive.
     * @param commandPart partial command text to complete
     * @param callback receives the list of suggested completion text when the request completes
     * @throws IllegalStateException if no client player is available
     * @since 1.8.2
     */
    public void getArgumentAutocompleteOptions(String commandPart, MethodWrapper<List<String>, Object, Object, ?> callback) {
        var player = mc.player;
        if (player == null) throw new IllegalStateException("Command autocomplete requires a player");
        ClientPacketListener connection = player.connection;
        mc.execute(() -> {
            if (mc.getConnection() != connection) return;
            CommandCompat.suggestions(connection, commandPart).thenAccept(result -> {
                if (mc.getConnection() == connection) {
                    callback.accept(result.getList().stream().map(Suggestion::getText).collect(Collectors.toList()));
                }
            });
        });
    }
}
