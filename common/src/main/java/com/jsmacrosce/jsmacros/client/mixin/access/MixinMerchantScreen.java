package com.jsmacrosce.jsmacros.client.mixin.access;

import com.jsmacrosce.doclet.DocletIgnore;

import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import com.jsmacrosce.jsmacros.client.access.IMerchantScreen;
import org.jetbrains.annotations.ApiStatus;

@Mixin(MerchantScreen.class)
@ApiStatus.Internal
@DocletIgnore
public abstract class MixinMerchantScreen implements IMerchantScreen {

    //? if >=26.4 {
    /*@Invoker("selectTrade")
    public abstract void jsmacros_invokeSelectTrade(int index);

    @Invoker("tryRepeatTrade")
    public abstract boolean jsmacros_tryRepeatTrade();

    @Accessor("hasSelectedTrade")
    public abstract boolean jsmacros_hasSelectedTrade();

    @Accessor("selectedOfferIndex")
    public abstract int jsmacros_getSelectedOfferIndex();
    *///?} else {
    @Shadow
    private int shopItem;

    @Shadow
    protected abstract void postButtonClick();
    //?}

    @Override
    public void jsmacros_selectIndex(int index) {
        //? if >=26.4 {
        /*jsmacros_invokeSelectTrade(index);
        *///?} else {
        shopItem = index;
        postButtonClick();
        //?}
    }

}
