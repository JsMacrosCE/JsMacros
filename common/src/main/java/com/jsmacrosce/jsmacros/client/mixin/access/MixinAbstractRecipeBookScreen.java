package com.jsmacrosce.jsmacros.client.mixin.access;

//? if >=26.4 {
/*import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.access.IAbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import org.jetbrains.annotations.ApiStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractRecipeBookScreen.class)
@ApiStatus.Internal
@DocletIgnore
public abstract class MixinAbstractRecipeBookScreen implements IAbstractRecipeBookScreen {

    @Invoker("tryRepeatLastRecipe")
    public abstract boolean jsmacros_tryRepeatLastRecipe(boolean craftAll);

}
*///?}
