package com.jsmacrosce.jsmacros.client.api.classes.inventory;

import com.jsmacrosce.jsmacros.client.api.classes.inventory.LocalCommandBuilder.Definition;
import com.jsmacrosce.jsmacros.client.util.CommandCompat;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.Suggestion;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

//? if >=26.4 {
/*import com.mojang.brigadier.StringReader;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.SignableCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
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
        var original = builder.definition();
        check(original.children().stream().map(Definition::name).toList().equals(List.of("old", "sibling")), "branches");
        registry.put(original, null, null, null);
        var execution = new CommandDispatcher<Integer>();
        registry.install(execution, null);
        check(execution.getRoot().getChild("probe").getChild("old") != null, "register before connection");

        AtomicInteger calls = new AtomicInteger();
        var command = new Definition("probe", null, List.of(
                new Definition("first", context -> StringArgumentType.word(), List.of(
                        new Definition("second", context -> StringArgumentType.word(), List.of(), context -> calls.incrementAndGet(),
                                (context, suggestions) -> suggestions.suggest(context.getArgument("first", String.class)).buildFuture())),
                        null, null)), null, null);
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
        registry.install(reconnect, null);
        check(reconnect.getRoot().getChild("probe") == null, "removed command stays removed after reconnect");
        reconnect.register(LiteralArgumentBuilder.literal("probe"));
        try {
            registry.put(original, reconnect, completion, null);
            throw new AssertionError("accepted a colliding foreign root");
        } catch (IllegalArgumentException expected) {
            check(reconnect.getRoot().getChild("probe").getChildren().isEmpty(), "collision leaves foreign nodes intact");
        }
        System.out.println("ClientCommands: branching, typed completion, registration, replacement, removal and collision checks passed");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    //? if >=26.4 {
    /*private static void checkStackArgument() throws Exception {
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
