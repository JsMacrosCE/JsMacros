package com.jsmacrosce.jsmacros.client.mixin.access;

import com.jsmacrosce.doclet.DocletIgnore;

import net.minecraft.client.gui.screens.inventory.LoomScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.jsmacrosce.jsmacros.client.access.ILoomScreen;
import org.jetbrains.annotations.ApiStatus;

@Mixin(LoomScreen.class)
@ApiStatus.Internal
@DocletIgnore
public class MixinLoomScreen implements ILoomScreen {

    //? if >=26.4 {
    /*@Shadow private boolean showingPatterns;
    *///?} else {
    @Shadow
    private boolean displayPatterns;
    //?}

    @Override
    public boolean jsmacros_canApplyDyePattern() {
        //? if >=26.4 {
        /*return showingPatterns;
        *///?} else {
        return displayPatterns;
        //?}
    }

}
