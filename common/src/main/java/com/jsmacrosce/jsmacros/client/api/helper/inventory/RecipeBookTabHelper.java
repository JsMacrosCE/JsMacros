package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import java.util.Locale;

import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.api.helper.TextHelper;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;

//? if >=26.4 {
/*import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.SearchRecipeBookCategory;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeBookCategory;

/^*
 * Describes one tab in a recipe book, such as a crafting group, a furnace category or the search
 * tab. The stable id is suitable for scripts that remember a tab between screens; the display
 * name is localized text and may change with the selected language.
 * <pre>
 * const inv = Player.openInventory();
 * if (inv instanceof Inventories.Recipe) {
 *   const tabs = inv.getRecipeBookTabs();
 *   for (let i = 0; tabs.size() > i; i++) {
 *     Chat.log(`${tabs.get(i).getId()}: ${tabs.get(i).getName().getString()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 ^/
@DocletCategory("Inventory")
@SuppressWarnings("unused")
public class RecipeBookTabHelper extends BaseHelper<RecipeBookComponent.TabInfo> {

    private final int index;

    /^*
     * Wraps a recipe-book tab and its position in the book. Obtain this helper from a recipe
     * inventory instead of constructing it directly.
     *
     * @param base the native tab description
     * @param index zero-based position in the recipe book's tab list
     ^/
    @DocletIgnore
    public RecipeBookTabHelper(RecipeBookComponent.TabInfo base, int index) {
        super(base);
        this.index = index;
    }

    /^*
     * Returns the tab's zero-based position in the recipe book's tab list.
     *
     * @return the tab index
     ^/
    public int getIndex() {
        return index;
    }

    /^*
     * Returns a stable identifier for this tab. Search tabs use {@code search:} followed by the
     * search category, and normal tabs use their recipe-book category id.
     *
     * @return the stable tab identifier
     ^/
    public String getId() {
        ExtendedRecipeBookCategory category = base.category();
        if (category instanceof SearchRecipeBookCategory search) {
            return "search:" + search.name().toLowerCase(Locale.ROOT);
        }
        if (category instanceof RecipeBookCategory recipeCategory) {
            ResourceLocation id = BuiltInRegistries.RECIPE_BOOK_CATEGORY.getKey(recipeCategory);
            return id == null ? recipeCategory.toString() : id.toString();
        }
        return category.toString();
    }

    /^*
     * Returns the tab's localized display name.
     *
     * @return the tab name
     ^/
    public TextHelper getName() {
        return TextHelper.wrap(base.name());
    }

    /^*
     * Returns whether this is the recipe book's search tab rather than a category tab.
     *
     * @return {@code true} for the search tab
     ^/
    public boolean isSearchTab() {
        return base.category() instanceof SearchRecipeBookCategory;
    }

    /^*
     * Returns the tab's primary icon, which may be an empty stack for some tabs.
     *
     * @return the primary icon
     ^/
    public ItemStackHelper getPrimaryIcon() {
        return new ItemStackHelper(base.primaryIcon());
    }

    /^*
     * Returns the tab's optional secondary icon.
     *
     * @return the secondary icon, or {@code null} when the tab has none
     ^/
    @Nullable
    public ItemStackHelper getSecondaryIcon() {
        return base.secondaryIcon().map(ItemStackHelper::new).orElse(null);
    }

    /^*
     * @return the tab id and index
     ^/
    @Override
    public String toString() {
        return String.format("RecipeBookTabHelper:{\"id\": \"%s\", \"index\": %d}", getId(), index);
    }

}
*///?}
