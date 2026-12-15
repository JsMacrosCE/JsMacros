package com.jsmacrosce.jsmacros.client.mixin.access;

import com.jsmacrosce.doclet.DocletCategory;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=26.4 {
/*import com.jsmacrosce.jsmacros.client.util.CommandCompat;
import net.minecraft.commands.SuggestionBox;
*///?} else {
import com.jsmacrosce.jsmacros.client.api.classes.inventory.CommandManager;
import com.mojang.brigadier.CommandDispatcher;
//?}

@Mixin(CommandSuggestions.class)
@DocletCategory("Commands")
public class MixinCommandSuggestions {
    // Keep the replacement view local to autocomplete. Network sends still see the server's definition.
    //? if >=26.4 {
    /*@WrapOperation(method = {"updateCommandInfo", "fillNodeUsage"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;commandSuggestions()Lnet/minecraft/commands/SuggestionBox;"))
    private SuggestionBox jsmacros_autocomplete(ClientPacketListener connection, Operation<SuggestionBox> original) {
        return CommandCompat.autocompleteBox(original.call(connection));
    }
    *///?} else {
    @WrapOperation(method = {"updateCommandInfo", "fillNodeUsage"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;getCommands()Lcom/mojang/brigadier/CommandDispatcher;"))
    private <C> CommandDispatcher<C> jsmacros_autocomplete(ClientPacketListener connection, Operation<CommandDispatcher<C>> original) {
        return CommandManager.autocompleteDispatcher(original.call(connection));
    }
    //?}
}
