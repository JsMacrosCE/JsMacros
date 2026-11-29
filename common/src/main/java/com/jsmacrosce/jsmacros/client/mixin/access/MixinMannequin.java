package com.jsmacrosce.jsmacros.client.mixin.access;

import com.jsmacrosce.doclet.DocletIgnore;
import org.jetbrains.annotations.ApiStatus;

//? if >=1.21.10 {
/*import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.decoration.Mannequin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Mannequin.class)
@ApiStatus.Internal
@DocletIgnore
public interface MixinMannequin {

    @Invoker("getImmovable")
    boolean jsmacros$getImmovable();

    @Invoker("getDescription")
    Component jsmacros$getDescription();

}
*///?} else {
@ApiStatus.Internal
@DocletIgnore
public interface MixinMannequin {
}
//?}
