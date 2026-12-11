package com.jsmacrosce.jsmacros.client.mixin.access;

import com.jsmacrosce.doclet.DocletIgnore;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.jetbrains.annotations.ApiStatus;

/**
 * @author Etheradon
 * @since 1.8.4
 */
@Mixin(AbstractFurnaceMenu.class)
@ApiStatus.Internal
@DocletIgnore
public interface MixinAbstractFurnaceScreenHandler {

    @Invoker("canSmelt")
    boolean invokeIsSmeltable(ItemStack itemStack);

    @Invoker
    boolean invokeIsFuel(ItemStack itemStack);

    @Accessor("data")
    ContainerData getPropertyDelegate();

    //? if >=26.3 {
    /*@Accessor("container")
    Container jsmacros_getContainer();
    *///?}

}
