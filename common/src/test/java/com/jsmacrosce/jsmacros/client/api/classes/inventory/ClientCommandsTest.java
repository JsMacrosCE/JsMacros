package com.jsmacrosce.jsmacros.client.api.classes.inventory;

import com.jsmacrosce.jsmacros.api.math.Pos2D;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.ClientCommandRegistry.Registration;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.LocalCommandBuilder.Definition;
import com.jsmacrosce.jsmacros.client.api.helper.CommandContextHelper;
import com.jsmacrosce.jsmacros.client.util.CommandCompat;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.suggestion.Suggestion;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.arguments.coordinates.Vec2Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

//? if >=1.21.11 {
/*import net.minecraft.server.permissions.PermissionSet;
*///?}

//? if >=26.4 {
/*import com.mojang.brigadier.StringReader;
import net.minecraft.SharedConstants;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.commands.arguments.ValidationWrapper;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.SignableCommand;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
*///?}

public final class ClientCommandsTest {
    public static void main(String[] args) throws Exception {
        //? if >=26.4 {
        /*SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        *///?}
        var registry = new ClientCommandRegistry<Integer>(() -> null, CommandCompat::nativeArgument, callback -> callback::suggest);
        var builder = new LocalCommandBuilder("probe", registry);
        builder.literalArg("old").wordArg("value").or(1).literalArg("sibling");
        var original = new Registration(builder.definition(), new Object(), false);
        check(original.definition().children().stream().map(Definition::name).toList().equals(List.of("old", "sibling")), "branches");
        registry.put(original, null, null, null);
        var execution = new CommandDispatcher<Integer>();
        registry.install(execution, null, null);
        check(execution.getRoot().getChild("probe").getChild("old") != null, "register before connection");

        AtomicInteger calls = new AtomicInteger();
        var command = new Registration(new Definition("probe", null, List.of(
                new Definition("first", context -> StringArgumentType.word(), List.of(
                        new Definition("second", context -> StringArgumentType.word(), List.of(), context -> calls.incrementAndGet(),
                                (context, suggestions) -> suggestions.suggest(context.getArgument("first", String.class)).buildFuture())),
                        null, null)), null, null), new Object(), false);
        var completion = new CommandDispatcher<String>();
        registry.put(command, execution, completion, null);
        check(execution.getRoot().getChild("probe").getChild("old") == null, "replacement does not merge old branches");
        check(execution.execute("probe stone stone", 1) == 1, "executes against its native source");
        check(completion.getCompletionSuggestions(completion.parse("probe stone ", "source")).join().getList().stream()
                .map(Suggestion::getText).toList().equals(List.of("stone")), "completion reads an earlier argument on another source");
        check(completion.execute("probe stone stone", "source") == 0 && calls.get() == 1, "completion never executes the script");
        //? if >=26.4 {
        /*check(!SignableCommand.of(completion.parse("probe stone stone", "source")).requiresSignature(),
                "vanilla understands primitive arguments in the completion tree");
        checkStackArgument();
        *///?}
        check(registry.remove("probe", execution, completion) != null, "remove registered definition");
        var reconnect = new CommandDispatcher<Integer>();
        registry.install(reconnect, null, null);
        check(reconnect.getRoot().getChild("probe") == null, "removed command stays removed after reconnect");
        checkVec2Argument();
        checkPatternArguments();
        checkCollisions(original, command);
        checkSuspendedRemoval(original);
        checkForcedReplacement(command);
        //? if >=26.4 {
        /*checkServerSigning(original);
        *///?}
        System.out.println("ClientCommands: branching, typed completion, registration, replacement, removal and restore checks passed");
    }

    private static void checkVec2Argument() throws Exception {
        var dispatcher = new CommandDispatcher<CommandSourceStack>();
        var captured = new AtomicReference<Object>();
        dispatcher.register(LiteralArgumentBuilder.<CommandSourceStack>literal("vec")
                .then(RequiredArgumentBuilder.<CommandSourceStack, Coordinates>argument("pos", Vec2Argument.vec2())
                        .executes(context -> {
                            captured.set(CommandContextHelper.convertCoordinates(context, "pos",
                                    context.getArgument("pos", Coordinates.class), context.getSource()));
                            return 1;
                        })));
        var source = commandSource();
        check(dispatcher.execute("vec 10 20", source) == 1, "vec2 argument executes");
        checkPosition(captured.get(), 10.5, 20.5, "integer vec2 values are centered");
        check(dispatcher.execute("vec 10.25 20.75", source) == 1, "decimal vec2 argument executes");
        checkPosition(captured.get(), 10.25, 20.75, "decimal vec2 values are not rounded to a block position");
        //? if >=26.4 {
        /*check(dispatcher.execute("vec ^ ^", source) == 1, "26.4 vec2 accepts local coordinates");
        *///?}
    }

    private static void checkPatternArguments() throws Exception {
        var registry = new ClientCommandRegistry<CommandSourceStack>(() -> null,
                CommandCompat::nativeArgument, callback -> callback::suggest);
        var builder = new LocalCommandBuilder("patternProbe", registry);
        builder.patternArg("word", "(ab)c", "");
        builder.regexArgType("groups", "(ab)c", "");
        var built = builder.definition();
        var captured = new AtomicReference<Object[]>();
        var word = built.children().get(0);
        var groups = word.children().get(0);
        var executableGroups = new Definition(groups.name(), groups.type(), groups.children(), context -> {
            captured.set(new Object[]{context.getArgument("word", String.class),
                    context.getArgument("groups", String[].class)});
            return 1;
        }, groups.suggestions());
        var executableWord = new Definition(word.name(), word.type(), List.of(executableGroups),
                word.execute(), word.suggestions());
        var definition = new Definition(built.name(), built.type(), List.of(executableWord),
                built.execute(), built.suggestions());
        var dispatcher = new CommandDispatcher<CommandSourceStack>();
        registry.put(new Registration(definition, new Object(), false), null, null, null);
        registry.install(dispatcher, null, null);
        check(dispatcher.execute("patternProbe abc abc", commandSource()) == 1, "pattern argument executes");
        check("abc".equals(captured.get()[0]), "patternArg returns the matched text");
        check(Arrays.equals((String[]) captured.get()[1], new String[]{"abc", "ab"}),
                "regexArgType still returns the original capture groups");
    }

    private static void checkPosition(Object value, double x, double z, String message) {
        check(value instanceof Pos2D position && position.x == x && position.y == z, message);
    }

    private static CommandSourceStack commandSource() {
        //? if >=26.3 {
        /*return new CommandSourceStack(CommandSource.NULL, Vec3.ZERO, Vec2.ZERO, null,
                PermissionSet.NO_PERMISSIONS, Component.literal("test"), null);
        *///?} else if >=1.21.11 {
        /*return new CommandSourceStack(CommandSource.NULL, Vec3.ZERO, Vec2.ZERO, null,
                PermissionSet.NO_PERMISSIONS, "test", Component.literal("test"), null, null);
        *///?} else {
        return new CommandSourceStack(CommandSource.NULL, Vec3.ZERO, Vec2.ZERO, null,
                0, "test", Component.literal("test"), null, null);
        //?}
    }

    private static void checkCollisions(Registration original, Registration replacement) throws Exception {
        String name = original.definition().name();
        var execution = new CommandDispatcher<Integer>();
        var completion = new CommandDispatcher<String>();
        var registry = new ClientCommandRegistry<>(() -> execution, CommandCompat::nativeArgument, callback -> callback::suggest);
        registry.put(original, null, null, null);
        registry.install(execution, completion, null);
        check(execution.getRoot().getChild(name).getChild("old") != null, "offline registration publishes on join");

        var serverTree = new CommandDispatcher<String>();
        var server = serverTree.register(LiteralArgumentBuilder.literal(name));
        registry.refresh(serverTree, null, () -> {
            check(execution.getRoot().getChild(name) == null, "loader must not copy scripts into a server command");
            check(serverTree.getRoot().getChild(name) == server, "loader gets the original server node");
        });
        check(execution.getRoot().getChild(name) == null && serverTree.getRoot().getChild(name) == server,
                "a name conflict suspends the saved script command");
        try {
            registry.put(replacement, execution, serverTree, null);
            throw new AssertionError("a new registration took a server command's name");
        } catch (IllegalArgumentException expected) {
            check(execution.getRoot().getChild(name) == null && serverTree.getRoot().getChild(name) == server,
                    "a rejected registration leaves both trees intact");
        }

        var newCompletion = new CommandDispatcher<String>();
        registry.refresh(newCompletion, null, () -> {});
        check(execution.getRoot().getChild(name).getChild("old") != null, "a saved command returns when the name is free");
        registry.put(replacement, execution, newCompletion, null);
        registry.unregister(name, original.owner(), execution, newCompletion);
        check(execution.getRoot().getChild(name).getChild("first") != null, "old builder leaves the replacement installed");
        var removed = registry.remove(name, execution, newCompletion);
        try {
            registry.restore(removed, execution, serverTree, null);
            throw new AssertionError("a restore took a server command's name");
        } catch (IllegalArgumentException expected) {
            check(serverTree.getRoot().getChild(name) == server, "a rejected restore preserves the server node");
        }
        registry.restore(removed, execution, newCompletion, null);
        registry.unregister(name, replacement.owner(), execution, newCompletion);
        check(execution.getRoot().getChild(name) == null, "the original builder can remove a restored registration");

        var otherModTree = new CommandDispatcher<Integer>();
        var otherMod = otherModTree.register(LiteralArgumentBuilder.literal(name));
        registry.put(original, null, null, null);
        registry.install(otherModTree, newCompletion, null);
        check(otherModTree.getRoot().getChild(name) == otherMod && newCompletion.getRoot().getChild(name) == null,
                "an offline registration does not replace another mod's command on join");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static void checkSuspendedRemoval(Registration script) throws Exception {
        String name = script.definition().name();
        var execution = new CommandDispatcher<Integer>();
        var completion = new CommandDispatcher<String>();
        var mod = execution.register(LiteralArgumentBuilder.literal(name));
        var server = completion.register(LiteralArgumentBuilder.literal(name));
        var registry = new ClientCommandRegistry<>(() -> execution, CommandCompat::nativeArgument, callback -> callback::suggest);
        registry.put(script, null, null, null);
        registry.install(execution, completion, null);

        var suspended = registry.remove(name, execution, completion);
        check(suspended != null && execution.getRoot().getChild(name) == mod && completion.getRoot().getChild(name) == server,
                "removing a suspended registration leaves both foreign nodes alone");
        try {
            registry.restore(suspended, execution, completion, null);
            throw new AssertionError("restoring a suspended registration took a foreign command's name");
        } catch (IllegalArgumentException expected) {
            check(execution.getRoot().getChild(name) == mod && completion.getRoot().getChild(name) == server,
                    "a rejected restore leaves both foreign nodes alone");
        }

        var foreign = registry.remove(name, execution, completion);
        check(execution.getRoot().getChild(name) == null && completion.getRoot().getChild(name) == null,
                "removing by name still removes foreign nodes when there is no JsMacros registration");
        registry.restore(foreign, execution, completion, null);
        check(execution.getRoot().getChild(name) == mod && completion.getRoot().getChild(name) == server,
                "foreign nodes can still be restored to the same dispatchers");

        var reconnect = new CommandDispatcher<String>();
        registry.restore(suspended, new CommandDispatcher<Integer>(), reconnect, null);
        check(reconnect.getRoot().getChild(name).getChild("old") != null, "the saved registration can be restored when the name is free");
    }

    private static void checkForcedReplacement(Registration script) throws Exception {
        String name = script.definition().name();
        var execution = new CommandDispatcher<Integer>();
        var completion = new CommandDispatcher<String>();
        var registry = new ClientCommandRegistry<>(() -> execution, CommandCompat::nativeArgument, callback -> callback::suggest);
        var mod = execution.register(LiteralArgumentBuilder.<Integer>literal(name).executes(ignored -> 99));
        var server = completion.register(LiteralArgumentBuilder.<String>literal(name).then(LiteralArgumentBuilder.literal("server")));
        var forced = new Registration(script.definition(), script.owner(), true);
        registry.put(forced, null, null, null);
        registry.install(execution, completion, null);

        check(execution.getRoot().getChild(name) != mod && execution.execute("probe stone stone", 1) != 99,
                "forced registration replaces another mod's execution");
        check(registry.replacementUsage(execution, "probe incomplete").equals(List.of("/probe <first> <second>"))
                && registry.replacementUsage(execution, "probes incomplete") == null, "only the replaced name consumes rejected input");
        var suggestions = registry.autocomplete(completion);
        check(suggestions.getRoot().getChild(name).getChild("server") == null, "autocomplete does not merge the original branches");
        check(suggestions.getCompletionSuggestions(suggestions.parse("probe stone ", "source")).join().getList().stream()
                .map(Suggestion::getText).toList().equals(List.of("stone")), "replacement publishes typed autocomplete");
        check(completion.getRoot().getChild(name) == server, "publishing autocomplete leaves the server node intact");

        var refreshed = new CommandDispatcher<String>();
        var updatedServer = refreshed.register(LiteralArgumentBuilder.<String>literal(name).then(LiteralArgumentBuilder.literal("updated")));
        registry.refresh(refreshed, null, () -> {
            check(execution.getRoot().getChild(name) == mod, "the loader merges the original mod command");
            check(refreshed.getRoot().getChild(name) == updatedServer, "refresh has the updated server node");
        });
        check(registry.autocomplete(refreshed).getRoot().getChild(name).getChild("first") != null,
                "the replacement stays active after refresh");
        var removed = registry.remove(name, execution, refreshed);
        check(execution.getRoot().getChild(name) == mod && registry.autocomplete(refreshed) == refreshed,
                "removal by name reveals both originals");
        check(registry.replacementUsage(execution, "probe incomplete") == null, "the original can run again after removal");
        registry.restore(removed, execution, refreshed, null);
        registry.unregister(name, forced.owner(), execution, refreshed);
        check(execution.getRoot().getChild(name) == mod && registry.autocomplete(refreshed).getRoot().getChild(name) == updatedServer,
                "the restored registration can be removed by its builder");
    }

    //? if >=26.4 {
    /*private static void checkServerSigning(Registration script) throws Exception {
        var execution = new CommandDispatcher<Integer>();
        var completion = new CommandDispatcher<ParseContext>();
        var registry = new ClientCommandRegistry<>(() -> execution, CommandCompat::nativeArgument, callback -> callback::suggest);
        registry.put(script, null, null, null);
        completion.register(LiteralArgumentBuilder.<ParseContext>literal(script.definition().name())
                .then(RequiredArgumentBuilder.argument("message", MessageArgument.message())));
        registry.refresh(completion, null, () -> {});
        var context = new ParseContext.Simple(PermissionSet.NO_PERMISSIONS, RegistryAccess.EMPTY,
                FeatureFlags.DEFAULT_FLAGS, ValidationWrapper.Provider.LAZY);
        var parsed = completion.parse("probe hello world", context);
        check(SignableCommand.of(parsed).getArgument("message") != null, "a collision preserves the server's signed message argument");
        registry.put(new Registration(script.definition(), script.owner(), true), execution, completion, null);
        check(registry.autocomplete(completion).getRoot().getChild("probe").getChild("message") == null,
                "forced autocomplete hides the original signed argument");
        check(SignableCommand.of(completion.parse("probe hello world", context)).getArgument("message") != null,
                "forced registration leaves the server's signed argument intact");
    }

    private static void checkStackArgument() throws Exception {
        var source = new CommandSourceStack(CommandSource.NULL, Vec3.ZERO, Vec2.ZERO, null,
                PermissionSet.NO_PERMISSIONS, Component.literal("test"), null) {
            @Override
            public HolderLookup.Provider holderLookups() {
                return RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
            }

            @Override
            public FeatureFlagSet enabledFeatures() {
                return FeatureFlags.DEFAULT_FLAGS;
            }
        };
        var argument = CommandCompat.stackArgument(ItemArgument.item());
        var item = (ItemInput) argument.parse(new StringReader("minecraft:stone"), source);
        check(item.item().value() == Items.STONE, "registry argument accepts the NeoForge execution source type");
    }
    *///?}
}
