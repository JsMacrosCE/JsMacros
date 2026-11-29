package com.jsmacrosce.jsmacros.client.api.classes.inventory;

import net.minecraft.client.gui.screens.inventory.CrafterScreen;
import net.minecraft.world.inventory.CrafterMenu;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;

import java.util.List;
import java.util.stream.IntStream;

/**
 * Wraps an open Crafter screen. The menu has a 3×3 input grid, the player inventory, and a
 * non-interactive recipe preview. The preview shows what the enabled slots would craft; it
 * cannot be taken, so use {@code getPreview()} to inspect it and {@code getInput(int, int)}
 * to fill the grid.
 * <pre>
 * const inv = Player.openInventory();
 * if (inv instanceof Inventories.Crafter) {
 *   for (let y = 0; y < 3; y++) {
 *     for (let x = 0; x < 3; x++) {
 *       if (inv.isSlotDisabled(x + y * 3)) continue;
 *       Chat.log(`${x},${y}: ${inv.getInput(x, y).getItemId()}`);
 *     }
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Inventory")
@SuppressWarnings("unused")
public class CrafterInventory extends Inventory<CrafterScreen> {

    private static final int GRID_WIDTH = 3;
    private static final int GRID_HEIGHT = 3;

    /**
     * Wraps the supplied Crafter screen and retains its menu for this helper.
     *
     * @param inventory the Crafter screen to wrap
     */
    public CrafterInventory(CrafterScreen inventory) {
        super(inventory);
    }

    /**
     * Returns an input cell in the 3×3 grid. Coordinates are zero-based, with {@code x}
     * increasing left to right and {@code y} top to bottom.
     *
     * @param x zero-based column from 0 to 2
     * @param y zero-based row from 0 to 2
     * @return the stack in the selected input cell
     * @throws IndexOutOfBoundsException if either coordinate is outside the grid
     */
    public ItemStackHelper getInput(int x, int y) {
        if (x < 0 || x >= GRID_WIDTH || y < 0 || y >= GRID_HEIGHT) {
            throw new IndexOutOfBoundsException("Crafter grid coordinates must be between 0 and 2");
        }
        return getSlot(x + y * GRID_WIDTH);
    }

    /**
     * Returns the nine input cells in row-major order, including empty cells.
     *
     * @return the input grid as a list from the top-left cell to the bottom-right cell
     */
    public List<ItemStackHelper> getInput() {
        return IntStream.range(0, GRID_WIDTH * GRID_HEIGHT).mapToObj(this::getSlot).toList();
    }

    /**
     * Returns the recipe preview shown beside the player inventory. The preview is not a real
     * menu slot that can be picked up or quick-moved.
     *
     * @return the previewed crafting result
     */
    public ItemStackHelper getPreview() {
        return getSlot(getTotalSlots() - 1);
    }

    /**
     * Reports whether an input slot is disabled. A disabled slot is skipped by the Crafter.
     *
     * @param slot input slot index from 0 to 8
     * @return {@code true} if the slot is disabled
     * @throws IndexOutOfBoundsException if {@code slot} is outside the 3×3 grid
     */
    public boolean isSlotDisabled(int slot) {
        checkInputSlot(slot);
        return craftMenu().isSlotDisabled(slot);
    }

    /**
     * Enables or disables an input slot. The client sends the change to the server.
     *
     * @param slot input slot index from 0 to 8
     * @param disabled {@code true} to disable the slot, {@code false} to enable it
     * @return this inventory for chaining
     * @throws IndexOutOfBoundsException if {@code slot} is outside the 3×3 grid
     */
    public CrafterInventory setSlotDisabled(int slot, boolean disabled) {
        checkInputSlot(slot);
        boolean enabled = !disabled;
        craftMenu().setSlotState(slot, enabled);
        man.handleSlotStateChanged(slot, syncId, enabled);
        return this;
    }

    /**
     * Reports whether the Crafter is receiving redstone power. A powered Crafter crafts when its
     * input changes.
     *
     * @return {@code true} if the Crafter is powered
     */
    public boolean isPowered() {
        return craftMenu().isPowered();
    }

    private CrafterMenu craftMenu() {
        return (CrafterMenu) handler;
    }

    private static void checkInputSlot(int slot) {
        if (slot < 0 || slot >= GRID_WIDTH * GRID_HEIGHT) {
            throw new IndexOutOfBoundsException("Crafter input slot must be between 0 and 8");
        }
    }

    /**
     * Returns a diagnostic label containing the current powered state.
     *
     * @return {@code CrafterInventory:{"powered": true}} or {@code false}
     */
    @Override
    public String toString() {
        return String.format("CrafterInventory:{\"powered\": %b}", isPowered());
    }

}
