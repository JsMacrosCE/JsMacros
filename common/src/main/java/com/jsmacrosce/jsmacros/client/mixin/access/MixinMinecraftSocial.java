package com.jsmacrosce.jsmacros.client.mixin.access;

import com.jsmacrosce.doclet.DocletIgnore;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
@DocletIgnore
public interface MixinMinecraftSocial {
    @Invoker("isMultiplayerServer")
    boolean jsmacros_isMultiplayerServer();

    //? if >=26.2 {
    /*@Invoker("toggleFriendsScreen")
    boolean jsmacros_toggleFriendsScreen();
    *///?}
}
