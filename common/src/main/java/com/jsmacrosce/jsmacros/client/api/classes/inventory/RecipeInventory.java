package com.jsmacrosce.jsmacros.client.api.classes.inventory;

import com.jsmacrosce.jsmacros.client.access.IRecipeBookResults;
import com.jsmacrosce.jsmacros.client.access.IRecipeBookWidget;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.RecipeCollectionHelper;
import com.jsmacrosce.jsmacros.client.util.ComponentPathCompat;
import com.jsmacrosce.jsmacros.client.util.GuiCompat;
import com.jsmacrosce.jsmacros.client.util.WidgetCompat;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletReplaceReturn;
import com.jsmacrosce.jsmacros.client.api.classes.render.IScreen;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.RecipeHelper;

//? if >=26.4 {
/*import com.jsmacrosce.jsmacros.client.access.IAbstractRecipeBookScreen;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.RecipeBookTabHelper;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.SearchRecipeBookCategory;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
*///?}

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Base API for recipe-book screens, exposing their input dimensions, cells, output, and recipe-book entries.
 * <p>
 * Reported dimensions vary by container. The player's inventory screen reports zero width and
 * height despite having a 2-by-2 crafting grid; consequently {@link #getInput()} returns an
 * empty array there. Read those cells individually with {@link #getInput(int, int)}. Other
 * recipe-book screens provide their own grid dimensions and cell implementations.
 * <p>
 * The recipe-book visibility and entries are accessed through {@link #isRecipeBookOpened()},
 * {@link #toggleRecipeBook()}, {@link #setRecipeBook(boolean)}, and {@link #getRecipes(boolean)}.
 * <pre>
 * const inv = Player.openInventory();
 * if (inv instanceof Inventories.Crafting) {
 *   const grid = inv.getInput();
 *   for (let x = 0; inv.getCraftingWidth() > x; x++) {
 *     for (let z = 0; inv.getCraftingHeight() > z; z++) {
 *       if (!grid[x][z].isEmpty()) {
 *         Chat.log(`cell ${x},${z} holds ${grid[x][z].getItemId()}`);
 *       }
 *     }
 *   }
 * }
 * </pre>
 *
 * @param <T> the recipe-book screen type wrapped by this inventory
 * @author Etheradon
 * @since 1.8.4
 */
@DocletCategory("Inventory")
@SuppressWarnings("unused")
public abstract class RecipeInventory<T extends AbstractRecipeBookScreen<? extends RecipeBookMenu>> extends Inventory<T> {

    private final RecipeBookMenu handler;

    protected RecipeInventory(T inventory) {
        super(inventory);
        this.handler = inventory.getMenu();
    }

    /**
     * Returns the item in this container's result slot.
     *
     * @return the item in the container's result slot
     * @since 1.8.4
     */
    public abstract ItemStackHelper getOutput();

    /**
     * Returns the product of the container-reported input width and height.
     *
     * @return the product of {@link #getCraftingWidth()} and {@link #getCraftingHeight()}
     * @since 1.8.4
     */
    public int getInputSize() {
        return getCraftingHeight() * getCraftingWidth();
    }

    /**
     * Returns an input cell. Coordinates are zero-based, with {@code x} increasing left to right
     * and {@code z} top to bottom.
     *
     * @param x zero-based column, increasing left to right
     * @param z zero-based row, increasing top to bottom
     * @return the item in the selected input cell
     * @since 1.8.4
     */
    public abstract ItemStackHelper getInput(int x, int z);

    /**
     * Returns input cells in an array indexed by column, then row. Its dimensions are the
     * reported width and height, so it is empty when either dimension is zero.
     *
     * @return the grid as {@code [column][row]}
     * @since 1.8.4
     */
    public ItemStackHelper[][] getInput() {
        ItemStackHelper[][] input = new ItemStackHelper[getCraftingWidth()][getCraftingHeight()];
        for (int x = 0; x < getCraftingWidth(); x++) {
            for (int z = 0; z < getCraftingHeight(); z++) {
                input[x][z] = getInput(x, z);
            }
        }
        return input;
    }

    /**
     * @return the number of columns in the input grid
     * @since 1.8.4
     */
    public abstract int getCraftingWidth();

    /**
     * @return the number of rows in the input grid
     * @since 1.8.4
     */
    public abstract int getCraftingHeight();

    /**
     * Returns the number of input slots reported by this container, which need not match the
     * product of the reported grid dimensions.
     *
     * @return the reported input-slot count
     * @since 1.8.4
     */
    public abstract int getCraftingSlotCount();

    /**
     * Returns the name of the recipe-book category associated with this container.
     *
     * @return the category name
     * @since 1.8.4
     */
    @DocletReplaceReturn("RecipeBookCategory")
    public String getCategory() {
        return handler.getRecipeBookType().name();
    }

    /**
     * Returns recipes reported craftable using the player's inventory and this container's input
     * slots. The list may be empty.
     *
     * @return recipes reported craftable from the available items; may be empty
     * @since 1.3.1
     */
    public List<RecipeHelper> getCraftableRecipes() throws InterruptedException {
        return getRecipes(true);
    }

    /**
     * Returns entries in this screen's recipe-book tabs, optionally limited to entries craftable
     * from the player's inventory and this container's crafting slots.
     *
     * @param craftable whether to include only entries reported craftable from the player's
     *                  inventory and this container's crafting slots
     * @return entries in the screen's recipe-book tabs, filtered by craftability when requested;
     *         the list is non-null and may be empty
     * @throws InterruptedException declared but never raised by this implementation
     * @since 1.8.4
     */
    @Nullable
    public List<RecipeHelper> getRecipes(boolean craftable) throws InterruptedException {
        StackedItemContents recipeFinder = new StackedItemContents();

        if (craftable) {
            mc.player.getInventory().fillStackedContents(recipeFinder);
            handler.fillCraftSlotsStackedContents(recipeFinder);
        }

        List<RecipeDisplayEntry> recipeIds = new ArrayList<>();
        ClientRecipeBook recipeBook = mc.player.getRecipeBook();
        for (RecipeBookComponent.TabInfo t : inventory.recipeBookComponent.tabInfos) {
            for (RecipeCollection res : recipeBook.getCollection(t.category())) {
                for (RecipeDisplayEntry displayEntry : res.getRecipes()) {
                    if (!craftable || displayEntry.canCraft(recipeFinder)) {
                        recipeIds.add(displayEntry);
                    }
                }
            }
        }

        return recipeIds.stream().map(e -> new RecipeHelper(e, syncId)).collect(Collectors.toList());
    }

    @Nullable
    private RecipeBookComponent<?> getRecipeBookWidget() {
        return inventory == null ? null : inventory.recipeBookComponent;
    }

    /**
     * Returns whether this container's recipe-book widget is visible; if it has no widget,
     * returns {@code false}.
     *
     * @return {@code true} if the recipe book is visible, {@code false} otherwise.
     * @since 1.8.4
     */
    public boolean isRecipeBookOpened() {
        RecipeBookComponent<?> recipeBookWidget = getRecipeBookWidget();
        if (recipeBookWidget == null) {
            return false;
        }
        return recipeBookWidget.isVisible();
    }

    /**
     * Toggles this container's recipe-book widget when its screen is currently open. Does
     * nothing if the screen is not open or has no recipe-book widget.
     *
     * @since 1.8.4
     */
    public void toggleRecipeBook() {
        if (GuiCompat.screen(mc) != inventory) {
            return;
        }
        RecipeBookComponent<?> recipeBookWidget = getRecipeBookWidget();
        if (recipeBookWidget == null) {
            return;
        }
        recipeBookWidget.toggleVisibility();
        ((IScreen) inventory).reloadScreen();
    }

    /**
     * Sets this container's recipe-book widget visibility when its screen is currently open.
     * Does nothing if the screen is not open, has no widget, or already has the requested state.
     *
     * @param open whether the recipe book should be showing when this returns
     * @since 1.8.4
     */
    public void setRecipeBook(boolean open) {
        if (GuiCompat.screen(mc) != inventory) {
            return;
        }
        RecipeBookComponent<?> recipeBookWidget = getRecipeBookWidget();
        if (recipeBookWidget != null) {
            if (recipeBookWidget.isVisible() != open) {
                recipeBookWidget.toggleVisibility();
                ((IScreen) inventory).reloadScreen();
            }
        }
    }

    private boolean isRecipeBookScreenOpen() {
        return inventory != null
                && GuiCompat.screen(mc) == inventory
                && getRecipeBookWidget() != null;
    }

    private boolean isRecipeBookVisible() {
        RecipeBookComponent<?> widget = getRecipeBookWidget();
        return isRecipeBookScreenOpen() && widget != null && widget.isVisible();
    }

    //? if >=26.4 {
    /*/^*
     * Runs a recipe-book action on the client thread. On the client thread the action runs
     * immediately and its real result is returned. From another thread the action is queued and
     * {@code true} reports that the request was accepted; the action revalidates the screen and
     * widget when the client thread runs it.
     ^/
    private boolean runRecipeBookAction(java.util.function.BooleanSupplier action) {
        if (mc.isSameThread()) {
            return action.getAsBoolean();
        }
        if (!isRecipeBookScreenOpen()) {
            return false;
        }
        mc.schedule(() -> action.getAsBoolean());
        return true;
    }
    *///?}

    /**
     * Clears stale recipe-grid focus before a page, tab, search or filter change recycles buttons.
     * Visibility alone is not enough because a visible button can be reused for another collection.
     */
    private void clearStaleRecipeFocus() {
        if (!isRecipeBookScreenOpen()) {
            return;
        }
        if (ComponentPathCompat.leaf(inventory.getCurrentFocusPath()) instanceof RecipeButton) {
            inventory.clearFocus();
        }
    }

    //? if >=26.4 {
    /*/^*
     * Returns the recipe book's tabs in display order. A tab helper carries a stable id, localized
     * name, icons and its zero-based position for {@link #selectRecipeBookTab(int)}.
     *
     * @return the recipe-book tabs, or an empty list when this screen has no open recipe book
     * @since 2.4.0
     ^/
    public List<RecipeBookTabHelper> getRecipeBookTabs() {
        if (!isRecipeBookScreenOpen()) {
            return List.of();
        }
        RecipeBookComponent<?> widget = getRecipeBookWidget();
        if (widget == null) {
            return List.of();
        }
        List<RecipeBookTabHelper> tabs = new ArrayList<>();
        for (int i = 0; i < widget.tabInfos.size(); i++) {
            tabs.add(new RecipeBookTabHelper(widget.tabInfos.get(i), i));
        }
        return tabs;
    }

    /^*
     * Returns the selected recipe-book tab's zero-based position.
     *
     * @return the selected tab index, or {@code -1} when this screen has no open recipe book
     * @since 2.4.0
     ^/
    public int getSelectedRecipeBookTab() {
        if (!isRecipeBookScreenOpen()) {
            return -1;
        }
        RecipeBookComponent<?> widget = getRecipeBookWidget();
        if (widget == null) {
            return -1;
        }
        IRecipeBookWidget access = (IRecipeBookWidget) widget;
        TabNavigationBar tabBar = access.jsmacros_getTabBar();
        TabManager tabManager = access.jsmacros_getTabManager();
        if (tabBar == null || tabManager == null) {
            return -1;
        }
        return widget.tabInfos.indexOf(tabManager.getCurrentTab());
    }

    /^*
     * Selects a recipe-book tab by its zero-based position. This uses the native tab manager so
     * the selected tab's recipe collections are refreshed, and also moves focus to the tab button
     * when the tab bar currently owns focus. Starting a selection does not emit a focus-only change.
     * <p>
     * On the client thread the return value reports whether the tab actually became selected. From
     * another thread the selection is queued and {@code true} reports that the request was accepted.
     *
     * @param index zero-based tab position from {@link #getRecipeBookTabs()}
     * @return {@code true} when the tab was selected, or when a valid request was accepted
     * @since 2.4.0
     ^/
    public boolean selectRecipeBookTab(int index) {
        return runRecipeBookAction(() -> {
            if (!isRecipeBookVisible()) {
                return false;
            }
            RecipeBookComponent<?> widget = getRecipeBookWidget();
            if (widget == null) {
                return false;
            }
            IRecipeBookWidget access = (IRecipeBookWidget) widget;
            TabNavigationBar tabBar = access.jsmacros_getTabBar();
            TabManager tabManager = access.jsmacros_getTabManager();
            if (tabBar == null || tabManager == null
                    || index < 0 || index >= widget.tabInfos.size()) {
                return false;
            }
            var tab = widget.tabInfos.get(index);
            TabButton tabButton = tabBar.children().stream()
                    .filter(TabButton.class::isInstance)
                    .map(TabButton.class::cast)
                    .filter(button -> button.tab() == tab)
                    .findFirst()
                    .orElse(null);
            if (tabButton == null || !tabButton.isActive()) {
                return false;
            }
            clearStaleRecipeFocus();
            if (tabBar.isFocused()) {
                tabBar.setFocused(tabButton);
            }
            tabManager.setCurrentTab(tab, true);
            return tabManager.getCurrentTab() == tab;
        });
    }
    *///?}

    /**
     * Returns the text currently entered in the recipe-book search field.
     *
     * @return the search text, or an empty string when this screen has no open recipe-book search
     * @since 2.4.0
     */
    public String getRecipeBookSearch() {
        if (!isRecipeBookScreenOpen()) {
            return "";
        }
        EditBox searchBox = ((IRecipeBookWidget) getRecipeBookWidget()).jsmacros_getSearchBox();
        return searchBox == null ? "" : searchBox.getValue();
    }

    /**
     * Requests new recipe-book search text and refreshes the filtered recipe list using the
     * game's search behavior. The change is scheduled on the client thread and is
     * applied after this call returns. Does nothing when the screen is closed or the book is hidden.
     *
     * @param search the search text
     * @return this inventory for chaining
     * @since 2.4.0
     */
    public RecipeInventory<T> setRecipeBookSearch(String search) {
        mc.schedule(() -> {
            if (!isRecipeBookVisible()) {
                return;
            }
            IRecipeBookWidget access = (IRecipeBookWidget) getRecipeBookWidget();
            EditBox searchBox = access.jsmacros_getSearchBox();
            if (searchBox != null) {
                clearStaleRecipeFocus();
                searchBox.setValue(search);
                //? if <26.4 {
                access.jsmacros_refreshRecipeSearch();
                //?}
            }
        });
        return this;
    }

    //? if >=26.4 {
    /*/^*
     * Moves focus to the recipe-book search field. Fails when the screen is closed, the book is
     * hidden, the player is a spectator, or the alternative-recipe overlay is open. On the client
     * thread the return value reports whether the field actually received focus; from another
     * thread the request is queued and {@code true} reports that it was accepted.
     *
     * @return {@code true} when the search field received focus, or when a valid request was accepted
     * @since 2.4.0
     ^/
    public boolean focusRecipeBookSearch() {
        return runRecipeBookAction(() -> {
            if (!isRecipeBookVisible() || mc.player == null || mc.player.isSpectator()) {
                return false;
            }
            RecipeBookComponent<?> widget = getRecipeBookWidget();
            if (widget == null || !widget.focusSearchBox()) {
                return false;
            }
            EditBox searchBox = ((IRecipeBookWidget) widget).jsmacros_getSearchBox();
            return searchBox != null && searchBox.isFocused();
        });
    }
    *///?}

    /**
     * Returns whether the recipe-book search field currently has focus.
     *
     * @return {@code true} when the open screen's search field captures input
     * @since 2.4.0
     */
    public boolean isRecipeBookSearchFocused() {
        if (!isRecipeBookScreenOpen()) {
            return false;
        }
        EditBox searchBox = ((IRecipeBookWidget) getRecipeBookWidget()).jsmacros_getSearchBox();
        return searchBox != null && searchBox.isFocused();
    }

    /**
     * Returns whether the recipe book is showing only craftable recipes.
     *
     * @return {@code true} when the open book's craftable-only filter is on
     * @since 2.4.0
     */
    public boolean isRecipeBookFiltering() {
        return isRecipeBookScreenOpen()
                && ((IRecipeBookWidget) getRecipeBookWidget()).jsmacros_isRecipeBookFiltering();
    }

    /**
     * Requests the recipe book's craftable-only filter. This mirrors the native filter button:
     * it updates the stored book setting and the filter button's displayed value, sends the new
     * setting to the server, and rebuilds the visible collections. The change is scheduled on the
     * client thread and applied after this call returns.
     *
     * @param filtering whether to show only craftable recipes
     * @return this inventory for chaining
     * @since 2.4.0
     */
    public RecipeInventory<T> setRecipeBookFiltering(boolean filtering) {
        mc.schedule(() -> {
            if (!isRecipeBookVisible()) {
                return;
            }
            IRecipeBookWidget access = (IRecipeBookWidget) getRecipeBookWidget();
            if (access.jsmacros_isRecipeBookFiltering() == filtering) {
                return;
            }
            clearStaleRecipeFocus();
            access.jsmacros_setRecipeBookFiltering(filtering);
            access.jsmacros_sendRecipeBookSettings();
            access.jsmacros_updateRecipeCollections(false, filtering);
        });
        return this;
    }

    /**
     * Returns the current recipe-book page as a zero-based index. The page controls show this
     * value plus one.
     *
     * @return the current page index, or {@code -1} when the screen has no open recipe-book page
     * @since 2.4.0
     */
    public int getRecipeBookPage() {
        IRecipeBookResults page = recipeBookResults();
        return page == null ? -1 : page.jsmacros_getCurrentPage();
    }

    /**
     * Returns the number of recipe-book pages.
     *
     * @return the page count, or {@code 0} when the screen has no open recipe-book page
     * @since 2.4.0
     */
    public int getRecipeBookPageCount() {
        IRecipeBookResults page = recipeBookResults();
        return page == null ? 0 : page.jsmacros_getPageCount();
    }

    /**
     * Requests a recipe-book page by its zero-based index and refreshes that page's buttons. The
     * index is clamped to the available page range, and any focused recipe button is cleared before
     * the buttons are recycled. The change is scheduled on the client thread and applied after this
     * call returns.
     *
     * @param pageIndex zero-based page index
     * @return this inventory for chaining
     * @since 2.4.0
     */
    public RecipeInventory<T> setRecipeBookPage(int pageIndex) {
        mc.schedule(() -> {
            if (!isRecipeBookVisible()) {
                return;
            }
            IRecipeBookResults page = recipeBookResults();
            if (page == null || page.jsmacros_getPageCount() <= 0) {
                return;
            }
            clearStaleRecipeFocus();
            page.jsmacros_setCurrentPage(
                    Math.max(0, Math.min(pageIndex, page.jsmacros_getPageCount() - 1)));
            page.jsmacros_updateButtonsForPage();
        });
        return this;
    }

    //? if >=26.4 {
    /*/^*
     * Returns every recipe collection in the selected recipe-book tab. This is the tab's full list,
     * not only the collections visible on the current page. The search tab returns the current
     * search result list because it has no single recipe-book category.
     *
     * @return the collections in the selected tab, or an empty list when no tab is selected
     * @since 2.4.0
     ^/
    public List<RecipeCollectionHelper> getRecipeBookCollections() {
        if (!isRecipeBookScreenOpen() || mc.player == null) {
            return List.of();
        }
        RecipeBookComponent<?> widget = getRecipeBookWidget();
        int selectedTab = getSelectedRecipeBookTab();
        if (widget == null || selectedTab < 0 || selectedTab >= widget.tabInfos.size()) {
            return List.of();
        }
        ExtendedRecipeBookCategory category = widget.tabInfos.get(selectedTab).category();
        if (category instanceof SearchRecipeBookCategory) {
            IRecipeBookResults page = recipeBookResults();
            return page == null ? List.of() : page.jsmacros_getResultCollections().stream()
                    .map(collection -> new RecipeCollectionHelper(collection, syncId))
                    .collect(Collectors.toList());
        }
        return mc.player.getRecipeBook().getCollection(category).stream()
                .map(collection -> new RecipeCollectionHelper(collection, syncId))
                .collect(Collectors.toList());
    }
    *///?}

    /**
     * Returns the recipe collections represented by the buttons visible on the current page, in
     * grid order. Each collection can offer more than one alternative for its displayed result.
     *
     * @return the current page's visible collections, or an empty list when no page is available
     * @since 2.4.0
     */
    public List<RecipeCollectionHelper> getRecipeBookPageCollections() {
        IRecipeBookResults page = recipeBookResults();
        if (page == null) {
            return List.of();
        }
        List<RecipeCollectionHelper> collections = new ArrayList<>();
        for (RecipeButton button : page.jsmacros_getButtons()) {
            if (!WidgetCompat.isVisible(button) || !WidgetCompat.isActive(button)) {
                continue;
            }
            RecipeCollection collection = button.getCollection();
            if (collection != null) {
                collections.add(new RecipeCollectionHelper(collection, syncId));
            }
        }
        return collections;
    }

    //? if >=26.4 {
    /*/^*
     * Focuses the recipe-book button at a zero-based position on the current page. This is grid
     * selection, not selection from the tab's full collection list. The full screen → recipe book
     * → page → button focus path is established so that focused-entry reads agree with the focus.
     * On the client thread the return value reports whether the button received focus; from
     * another thread the request is queued and {@code true} reports that it was accepted.
     *
     * @param index zero-based position in {@link #getRecipeBookPageCollections()}
     * @return {@code true} when the button received focus, or when a valid request was accepted
     * @since 2.4.0
     ^/
    public boolean focusRecipeBookPageEntry(int index) {
        return runRecipeBookAction(() -> {
            if (!isRecipeBookVisible() || mc.player == null || mc.player.isSpectator()) {
                return false;
            }
            IRecipeBookResults page = recipeBookResults();
            if (page == null) {
                return false;
            }
            List<RecipeButton> buttons = page.jsmacros_getButtons().stream()
                    .filter(RecipeButton::isVisible)
                    .filter(RecipeButton::isActive)
                    .toList();
            if (index < 0 || index >= buttons.size()) {
                return false;
            }
            RecipeBookComponent<?> widget = getRecipeBookWidget();
            if (widget == null) {
                return false;
            }
            RecipeBookPage resultPage = ((IRecipeBookWidget) widget).jsmacros_getResults();
            RecipeButton button = buttons.get(index);
            inventory.clearFocus();
            inventory.setFocused(widget);
            widget.setFocused(resultPage);
            resultPage.focusRecipeButton(button);
            return focusedRecipeButton() == button;
        });
    }

    /^*
     * Returns the collection represented by the focused recipe-book button, or {@code null} when
     * focus is on another control, the button is hidden or inactive, or it represents an
     * alternative-recipe overlay button.
     *
     * @return the focused page collection, or {@code null}
     * @since 2.4.0
     ^/
    @Nullable
    public RecipeCollectionHelper getFocusedRecipeBookCollection() {
        RecipeButton button = focusedRecipeButton();
        if (button == null || !button.isVisible() || !button.isActive()
                || button.getCollection() == null) {
            return null;
        }
        return new RecipeCollectionHelper(button.getCollection(), syncId);
    }

    /^*
     * Returns the currently cycled recipe for the focused recipe-book button, or {@code null} when
     * focus is on another control, the button is hidden or inactive, or it represents an
     * alternative-recipe overlay button.
     *
     * @return the focused recipe, or {@code null}
     * @since 2.4.0
     ^/
    @Nullable
    public RecipeHelper getFocusedRecipeBookRecipe() {
        RecipeButton button = focusedRecipeButton();
        if (button == null || !button.isVisible() || !button.isActive()
                || button.getCollection() == null) {
            return null;
        }
        RecipeDisplayId id = button.getCurrentRecipe();
        for (RecipeDisplayEntry entry : button.getCollection().getRecipes()) {
            if (entry.id().equals(id)) {
                return new RecipeHelper(entry, syncId);
            }
        }
        return null;
    }

    /^*
     * Places a recipe from the recipe book using the game's native placement path. The recipe must
     * be present in the currently selected tab's collection for this menu, and the screen must be
     * visible, open, and not capturing input; spectators cannot place recipes. The call requests
     * placement; it does not confirm that the server accepted it or that crafting completed.
     * <p>
     * On the client thread {@code true} means the recipe was found and handed to the native
     * placement path. From another thread the request is queued and {@code true} means it was
     * accepted; the client thread revalidates the recipe and screen before dispatching.
     *
     * @param recipe a recipe helper from {@link #getRecipes(boolean)} or a collection helper
     * @param craftAll whether to place as many crafts as the available ingredients allow
     * @return {@code true} when the recipe was dispatched or a valid request was accepted
     * @since 2.4.0
     ^/
    public boolean placeRecipe(RecipeHelper recipe, boolean craftAll) {
        if (recipe == null) {
            return false;
        }
        return runRecipeBookAction(() -> {
            if (!isRecipeBookVisible() || mc.player == null
                    || mc.player.isSpectator() || inventory.isInputCaptured()) {
                return false;
            }
            RecipeDisplayEntry entry = recipe.getRaw();
            if (entry == null) {
                return false;
            }
            RecipeBookComponent<?> widget = getRecipeBookWidget();
            int selectedTab = getSelectedRecipeBookTab();
            if (widget == null || selectedTab < 0 || selectedTab >= widget.tabInfos.size()) {
                return false;
            }
            ExtendedRecipeBookCategory category = widget.tabInfos.get(selectedTab).category();
            for (RecipeCollection collection : mc.player.getRecipeBook().getCollection(category)) {
                if (collection.getRecipes().stream().anyMatch(candidate -> candidate.id().equals(entry.id()))) {
                    clearStaleRecipeFocus();
                    ((IRecipeBookWidget) widget).jsmacros_tryPlaceRecipe(collection, entry.id(), craftAll);
                    return true;
                }
            }
            return false;
        });
    }

    /^*
     * Repeats the last recipe placed through the recipe book, using the screen's native repeat path.
     * The recipe book must be visible, the player must not be a spectator, and the screen must be
     * open with input not captured. As with a page button, the request is a placement request
     * rather than a crafting guarantee.
     * <p>
     * On the client thread the return value is the native repeat result. From another thread the
     * request is queued and {@code true} reports that it was accepted.
     *
     * @param craftAll whether to place as many crafts as the available ingredients allow
     * @return {@code true} when a last recipe was repeated, or when a valid request was accepted
     * @since 2.4.0
     ^/
    public boolean repeatLastRecipe(boolean craftAll) {
        return runRecipeBookAction(() -> {
            if (!isRecipeBookVisible() || mc.player == null || mc.player.isSpectator()
                    || inventory.isInputCaptured()) {
                return false;
            }
            boolean repeated = ((IAbstractRecipeBookScreen) inventory).jsmacros_tryRepeatLastRecipe(craftAll);
            clearStaleRecipeFocus();
            return repeated;
        });
    }
    *///?}

    @Nullable
    private IRecipeBookResults recipeBookResults() {
        if (!isRecipeBookScreenOpen()) {
            return null;
        }
        RecipeBookComponent<?> widget = getRecipeBookWidget();
        return widget == null
                ? null
                : (IRecipeBookResults) (Object) ((IRecipeBookWidget) widget).jsmacros_getResults();
    }

    //? if >=26.4 {
    /*@Nullable
    private RecipeButton focusedRecipeButton() {
        if (!isRecipeBookScreenOpen()) {
            return null;
        }
        ComponentPath path = inventory.getCurrentFocusPath();
        if (path == null) {
            return null;
        }
        GuiEventListener leaf = path.leafComponent();
        return leaf instanceof RecipeButton button ? button : null;
    }

        *///?}

}
