package com.jsmacrosce.jsmacros.client.mixin.access;

import com.jsmacrosce.doclet.DocletIgnore;

import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.world.inventory.RecipeBookMenu;
import com.jsmacrosce.jsmacros.client.access.IRecipeBookWidget;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

//? if >=1.21.11 {
/*import net.minecraft.client.gui.components.CycleButton;
*///?} else {
import net.minecraft.client.gui.components.StateSwitchingButton;
//?}
//? if >=26.4 {
/*import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
*///?}

@Mixin(RecipeBookComponent.class)
@ApiStatus.Internal
@DocletIgnore
public abstract class MixinRecipeBookWidget implements IRecipeBookWidget {
    @Shadow
    @Final
    private RecipeBookPage recipeBookPage;

    @Shadow
    private boolean ignoreTextInput;

    @Shadow
    private ClientRecipeBook book;

    @Shadow
    @Nullable
    private EditBox searchBox;

    //? if >=26.4 {
    /*@Shadow
    @Nullable
    private TabNavigationBar tabBar;

    @Shadow
    @Final
    private TabManager tabManager;

    @Invoker("tryPlaceRecipe")
    public abstract void jsmacros_tryPlaceRecipe(RecipeCollection collection, RecipeDisplayId recipe, boolean craftAll);
    *///?} else {
    @Invoker("checkSearchStringUpdate")
    public abstract void jsmacros_refreshRecipeSearch();
    //?}

    @Shadow
    //? if >=1.21.11 {
    /*protected CycleButton<Boolean> filterButton;
    *///?} else {
    protected StateSwitchingButton filterButton;

    @Invoker("updateFilterButtonTooltip")
    protected abstract void jsmacros_updateFilterButtonTooltip();
    //?}

    @Shadow
    @Final
    protected RecipeBookMenu menu;

    @Invoker("isFiltering")
    public abstract boolean jsmacros_isRecipeBookFiltering();

    @Invoker("sendUpdateSettings")
    public abstract void jsmacros_sendRecipeBookSettings();

    @Invoker("updateCollections")
    public abstract void jsmacros_updateRecipeCollections(boolean resetPage, boolean filtering);

    @Override
    public RecipeBookPage jsmacros_getResults() {
        return recipeBookPage;
    }

    @Override
    public boolean jsmacros_isSearching() {
        return ignoreTextInput;
    }

    @Override
    public ClientRecipeBook jsmacros_getRecipeBook() {
        return book;
    }

    @Override
    @Nullable
    public EditBox jsmacros_getSearchBox() {
        return searchBox;
    }

    //? if >=26.4 {
    /*@Override
    @Nullable
    public TabNavigationBar jsmacros_getTabBar() {
        return tabBar;
    }

    @Override
    @Nullable
    public TabManager jsmacros_getTabManager() {
        return tabManager;
    }
    *///?}

    @Override
    public void jsmacros_setRecipeBookFiltering(boolean filtering) {
        this.book.setFiltering(this.menu.getRecipeBookType(), filtering);
        //? if >=1.21.11 {
        /*this.filterButton.setValue(filtering);
        *///?} else {
        this.filterButton.setStateTriggered(filtering);
        jsmacros_updateFilterButtonTooltip();
        //?}
    }

}
