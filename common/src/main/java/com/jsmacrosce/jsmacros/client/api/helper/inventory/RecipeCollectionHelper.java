package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import java.util.List;
import java.util.stream.Collectors;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;

import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;

/**
 * Groups the recipe alternatives that share one result in a recipe book. A collection is what a
 * recipe-book page button represents; opening that button's alternative list shows the individual
 * recipes. Use this helper when a script needs the whole group rather than one display entry.
 * <pre>
 * const inv = Player.openInventory();
 * if (inv instanceof Inventories.Recipe) {
 *   const groups = inv.getRecipeBookPageCollections();
 *   for (let i = 0; groups.size() > i; i++) {
 *     const group = groups.get(i);
 *     Chat.log(`${group.getRecipes().size()} alternatives, craftable ${group.hasCraftable()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Inventory")
@SuppressWarnings("unused")
public class RecipeCollectionHelper extends BaseHelper<RecipeCollection> {

    private final int syncId;

    /**
     * Wraps a native recipe collection with the menu id used by its recipe helpers. Obtain this
     * helper from a recipe inventory instead of constructing it directly.
     *
     * @param base the native recipe collection
     * @param syncId the menu synchronization id used by {@link RecipeHelper#craft(boolean)}
     */
    @DocletIgnore
    public RecipeCollectionHelper(RecipeCollection base, int syncId) {
        super(base);
        this.syncId = syncId;
    }

    /**
     * Returns every alternative display entry in this collection.
     *
     * @return all alternatives, in the collection's order
     */
    public List<RecipeHelper> getRecipes() {
        return base.getRecipes().stream().map(entry -> new RecipeHelper(entry, syncId)).collect(Collectors.toList());
    }

    /**
     * Returns the alternatives the recipe book currently considers selected, regardless of whether
     * their ingredients are available.
     *
     * @return the selected alternatives
     */
    public List<RecipeHelper> getSelectedRecipes() {
        return base.getSelectedRecipes(RecipeCollection.CraftableStatus.ANY).stream()
                .map(entry -> new RecipeHelper(entry, syncId))
                .collect(Collectors.toList());
    }

    /**
     * Returns the alternatives that can currently be crafted from the player's inventory and the
     * open menu's crafting slots.
     *
     * @return the currently craftable alternatives
     */
    public List<RecipeHelper> getCraftableRecipes() {
        return base.getSelectedRecipes(RecipeCollection.CraftableStatus.CRAFTABLE).stream()
                .map(entry -> new RecipeHelper(entry, syncId))
                .collect(Collectors.toList());
    }

    /**
     * Returns whether the given recipe belongs to this collection and is currently craftable.
     *
     * @param recipe a recipe helper to test
     * @return {@code true} when the recipe is in this collection and craftable
     */
    public boolean isCraftable(RecipeHelper recipe) {
        RecipeDisplayEntry entry = recipe.getRaw();
        return entry != null && base.isCraftable(entry.id());
    }

    /**
     * Returns whether any alternative in this collection is currently craftable.
     *
     * @return {@code true} when at least one alternative is craftable
     */
    public boolean hasCraftable() {
        return base.hasCraftable();
    }

    /**
     * Returns whether any alternative in this collection is currently selected.
     *
     * @return {@code true} when at least one alternative is selected
     */
    public boolean hasAnySelected() {
        return base.hasAnySelected();
    }

    /**
     * @return the number of alternatives in this collection
     */
    @Override
    public String toString() {
        return String.format("RecipeCollectionHelper:{\"recipes\": %d}", base.getRecipes().size());
    }

}
