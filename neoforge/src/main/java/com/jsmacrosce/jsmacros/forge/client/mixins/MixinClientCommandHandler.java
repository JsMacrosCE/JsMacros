package com.jsmacrosce.jsmacros.forge.client.mixins;

import com.jsmacrosce.jsmacros.forge.client.api.classes.CommandBuilderForge;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.brigadier.CommandDispatcher;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.commands.CommandBuildContext;
//? if >=26.4 {
/*import net.minecraft.commands.SuggestionBox;
*///?}
import net.neoforged.neoforge.client.ClientCommandHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@MixinEnvironment("neoforge")
@Mixin(value = ClientCommandHandler.class, remap = false)
public class MixinClientCommandHandler {
    @ModifyReturnValue(method = "runCommand", at = @At("RETURN"))
    private static boolean jsmacros_consumeRejectedReplacement(boolean handled, String command) {
        return CommandBuilderForge.consumeRejectedReplacement(handled, command);
    }

    // Install after NeoForge merges the loader's commands so collisions are visible in both trees.
    //? if >=26.4 {
    /*@Inject(method = "mergeServerCommands(Lcom/mojang/brigadier/CommandDispatcher;Lnet/minecraft/commands/CommandBuildContext;)Lnet/minecraft/commands/SuggestionBox;", at = @At("RETURN"))
    private static void jsmacros_install(CommandDispatcher<?> server, CommandBuildContext context,
            CallbackInfoReturnable<SuggestionBox> cir) {
        CommandBuilderForge.install(cir.getReturnValue().dispatcher, context);
    }
    *///?} else {
    @Inject(method = "mergeServerCommands", at = @At("RETURN"))
    private static void jsmacros_install(CommandDispatcher<?> server, CommandBuildContext context,
            CallbackInfoReturnable<CommandDispatcher<?>> cir) {
        CommandBuilderForge.install(cir.getReturnValue(), context);
    }
    //?}
}
