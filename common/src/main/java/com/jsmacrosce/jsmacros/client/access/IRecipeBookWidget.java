package com.jsmacrosce.jsmacros.client.access;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import org.jetbrains.annotations.Nullable;

//? if >=26.4 {
/*import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
*///?}

/**
 * Accesses recipe-book state on a focused screen component.
 * <pre>
 * const screen = Hud.getOpenScreen();
 * if (screen) {
 *   if (typeof screen.getFocused === "function") {
 *     const widget = screen.getFocused();
 *     if (widget) {
 *       if (typeof widget.jsmacros_isSearching === "function") {
 *         Chat.log(widget.jsmacros_isSearching());
 *       }
 *     }
 *   }
 * }
 * </pre>
 */
@DocletCategory("UI/Screens")
public interface IRecipeBookWidget {

    /** Returns the component's stored results page, not a list of recipes.
     * @return the same raw recipe-book page held by the component
     */
    RecipeBookPage jsmacros_getResults();

    /** Reports the component's transient text-input suppression state, not search focus or query contents.
     * @return {@code true} while the component's text-input suppression flag is set; {@code false} otherwise
     */
    boolean jsmacros_isSearching();

    /** Returns the client recipe book stored by the component.
     * @return the same raw client recipe book, or {@code null} before component initialization
     */
    ClientRecipeBook jsmacros_getRecipeBook();

    @DocletIgnore
    @Nullable
    EditBox jsmacros_getSearchBox();

    //? if <26.4 {
    @DocletIgnore
    void jsmacros_refreshRecipeSearch();
    //?}

    //? if >=26.4 {
    /*@DocletIgnore
    @Nullable
    TabNavigationBar jsmacros_getTabBar();

    @DocletIgnore
    @Nullable
    TabManager jsmacros_getTabManager();

    @DocletIgnore
    void jsmacros_tryPlaceRecipe(RecipeCollection collection, RecipeDisplayId recipe, boolean craftAll);
    *///?}

    @DocletIgnore
    boolean jsmacros_isRecipeBookFiltering();

    @DocletIgnore
    void jsmacros_setRecipeBookFiltering(boolean filtering);

    @DocletIgnore
    void jsmacros_sendRecipeBookSettings();

    @DocletIgnore
    void jsmacros_updateRecipeCollections(boolean resetPage, boolean filtering);

}
