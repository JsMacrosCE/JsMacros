package com.jsmacrosce.jsmacros.fabric.client.mixins.access;

import com.jsmacrosce.jsmacros.fabric.client.api.classes.CommandBuilderFabric;
import com.jsmacrosce.jsmacros.client.util.CommandCompat;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.fabricmc.fabric.impl.command.client.ClientCommandInternals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=26.4 {
/*import net.minecraft.client.multiplayer.ClientPacketListener;
*///?} else {
import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

@MixinEnvironment("fabric")
@Mixin(value = ClientCommandInternals.class, remap = false)
public class MixinClientCommandInternals {
    @ModifyReturnValue(method = "executeCommand", at = @At("RETURN"))
    private static boolean jsmacros_consumeRejectedReplacement(boolean handled, String command) {
        return CommandBuilderFabric.consumeRejectedReplacement(handled, command);
    }

    // Older Fabric versions merge completions only when the server sends a command packet.
    //? if <26.4 {
    @Inject(method = "finalizeInit", at = @At("TAIL"))
    private static void jsmacros_installBeforeCommandList(CallbackInfo ci) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            CommandBuilderFabric.installBeforeCommandList(connection);
        }
    }
    //?}

    //? if >=26.4 {
    /*@WrapMethod(method = "addCommands", remap = false)
    private static void jsmacros_refreshCompletion(ClientPacketListener connection, Operation<Void> original) {
        CommandBuilderFabric.refreshCompletion(connection, CommandCompat.completionDispatcher(connection),
                () -> original.call(connection));
    }
    *///?} else {
    @WrapMethod(method = "addCommands", remap = false)
    private static void jsmacros_refreshCompletion(CommandDispatcher<FabricClientCommandSource> completion,
            FabricClientCommandSource source, Operation<Void> original) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) {
            original.call(completion, source);
        } else {
            CommandBuilderFabric.refreshCompletion(connection, completion, () -> original.call(completion, source));
        }
    }
    //?}
}
