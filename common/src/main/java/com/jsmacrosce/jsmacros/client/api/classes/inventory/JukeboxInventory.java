package com.jsmacrosce.jsmacros.client.api.classes.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import org.jetbrains.annotations.Nullable;

//? if >=26.4 {
/*import net.minecraft.client.gui.screens.inventory.JukeboxScreen;
import net.minecraft.world.inventory.JukeboxMenu;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;

import java.util.OptionalInt;

/^*
 * Wraps the jukebox playlist screen added in Minecraft 26.4, which is the container above a
 * jukebox rather than the jukebox block itself. Reads use the menu's last synchronized contents,
 * so the next-disc position can be provisional until the first sync and results may be stale or
 * empty after the screen closes.
 * <pre>
 * const inv = Player.openInventory();
 * if (inv instanceof Inventories.Jukebox) {
 *   const slot = inv.getNextDiscSlotIndex();
 *   const disc = inv.getNextDiscStack();
 *   if (slot !== null && disc !== null) {
 *     Chat.log(`next disc is ${disc.getItemId()} in slot ${slot}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 ^/
@DocletCategory("Inventory")
@SuppressWarnings("unused")
public class JukeboxInventory extends ContainerInventory<JukeboxScreen> {

    /^*
     * Wraps an open jukebox playlist screen without opening one.
     *
     * @param inventory the screen to wrap
     ^/
    public JukeboxInventory(JukeboxScreen inventory) {
        super(inventory);
    }

    /^*
     * Gets the container slot that plays next, as a zero-based index in the menu's container
     * section. The value can be provisional until the menu receives its first sync.
     *
     * @return the next disc's container slot index, or {@code null} if none is known
     ^/
    @Nullable
    public Integer getNextDiscSlotIndex() {
        if (!(handler instanceof JukeboxMenu menu)) {
            return null;
        }
        OptionalInt position = menu.getPlayingNextPos();
        return position.isPresent() ? position.getAsInt() : null;
    }

    /^*
     * Gets a copy of the item in {@link #getNextDiscSlotIndex()}. The copy reflects the screen's
     * last synchronized contents and may be stale or empty after it closes.
     *
     * @return the next disc, or {@code null} if no next slot is known
     ^/
    @Nullable
    public ItemStackHelper getNextDiscStack() {
        Integer slot = getNextDiscSlotIndex();
        if (slot == null) {
            return null;
        }
        return new ItemStackHelper(handler.getSlot(slot).getItem().copy());
    }

    /^*
     * Reports whether a container slot is the one that plays next.
     *
     * @param slot zero-based slot index in the menu's container section
     * @return {@code true} if this is the next disc's slot
     ^/
    public boolean isNextDiscSlot(int slot) {
        Integer next = getNextDiscSlotIndex();
        return next != null && next == slot;
    }

    /^*
     * Gets a diagnostic label for this wrapper.
     *
     * @return the diagnostic label
     ^/
    @Override
    public String toString() {
        return String.format("JukeboxInventory:{}");
    }

}
*///?}
