package com.jsmacrosce.jsmacros.client.mixin.access;

import com.jsmacrosce.doclet.DocletIgnore;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.jetbrains.annotations.ApiStatus;

/**
 * Exposes the synchronized sniffer state, which Minecraft keeps on a private getter.
 */
@Mixin(Sniffer.class)
@ApiStatus.Internal
@DocletIgnore
public interface MixinSniffer {

    @Invoker("getState")
    Sniffer.State jsmacros$getState();

}
