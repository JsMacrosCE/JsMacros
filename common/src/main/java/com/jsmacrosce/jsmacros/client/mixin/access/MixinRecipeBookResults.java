package com.jsmacrosce.jsmacros.client.mixin.access;

import com.jsmacrosce.doclet.DocletIgnore;

import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import com.jsmacrosce.jsmacros.client.access.IRecipeBookResults;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;

@Mixin(RecipeBookPage.class)
@ApiStatus.Internal
@DocletIgnore
public abstract class MixinRecipeBookResults implements IRecipeBookResults {

    @Shadow
    private List<RecipeCollection> recipeCollections;

    @Shadow
    @Final
    private List<RecipeButton> buttons;

    @Shadow
    private int currentPage;

    @Shadow
    private int totalPages;

    @Invoker("updateButtonsForPage")
    public abstract void jsmacros_updateButtonsForPage();

    @Override
    public List<RecipeCollection> jsmacros_getResultCollections() {
        return recipeCollections;
    }

    @Override
    public int jsmacros_getCurrentPage() {
        return currentPage;
    }

    @Override
    public int jsmacros_getPageCount() {
        return totalPages;
    }

    @Override
    public void jsmacros_setCurrentPage(int page) {
        currentPage = page;
    }

    @Override
    public List<RecipeButton> jsmacros_getButtons() {
        return buttons;
    }

}
