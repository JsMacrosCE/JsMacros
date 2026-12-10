package com.jsmacrosce.jsmacros.forge.client.mixins;

//? if >=26.4 {
/*import com.jsmacrosce.jsmacros.forge.client.api.classes.CommandBuilderForge.LocalSuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.neoforged.neoforge.client.ClientCommandHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Function;

@MixinEnvironment("neoforge")
@Mixin(value = ClientCommandHandler.class, remap = false)
public class MixinClientCommandHandler {
    @ModifyArg(
            method = "mergeServerCommands(Lcom/mojang/brigadier/CommandDispatcher;Lnet/minecraft/commands/CommandBuildContext;)Lnet/minecraft/commands/SuggestionBox;",
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/server/command/CommandHelper;mergeCommandNode(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/tree/CommandNode;Ljava/util/Map;Lnet/minecraft/server/permissions/PermissionSetSupplier;Lcom/mojang/brigadier/Command;Ljava/util/function/Function;)V"),
            index = 5
    )
    private static Function<SuggestionProvider<CommandSourceStack>, SuggestionProvider<SuggestionContext>> jsmacros_keepLocalSuggestions(
            Function<SuggestionProvider<CommandSourceStack>, SuggestionProvider<SuggestionContext>> convert) {
        // NeoForge's default converter expects a serializable vanilla suggestion; scripts run locally.
        return provider -> provider instanceof LocalSuggestionProvider local ? local.callback()::suggest : convert.apply(provider);
    }
}
*///?}
