package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import java.util.Arrays;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.api.helper.TextHelper;
import com.jsmacrosce.jsmacros.client.util.ScreenNarration;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;

//? if >=26.4 {
/*import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.AbstractContainerMenu;

/^*
 * Describes one native group of inventory slots, such as the player's main inventory, a hotbar,
 * equipment, crafting input or a result area. Groups come from the screen's {@code SlotGroup}
 * widgets, so their names and narration are the game's own rather than a screen-specific guess.
 * Use {@code Inventory.getSlotGroups()} to obtain them and {@code Inventory.getFocusedSlotGroup()}
 * to find the group that currently owns focus.
 * <pre>
 * const groups = Player.openInventory().getSlotGroups();
 * for (let i = 0; groups.size() > i; i++) {
 *   const group = groups.get(i);
 *   Chat.log(`${group.getSection()} (${group.getName().getString()}): ${group.getSlots()}`);
 * }
 * </pre>
 *
 * @since 2.4.0
 ^/
@DocletCategory("Inventory")
@SuppressWarnings("unused")
public class SlotGroupHelper extends BaseHelper<SlotGroup> {

    private final AbstractContainerMenu menu;

    /^*
     * Wraps a native slot group and the menu used to translate its widgets back to menu indices.
     * Obtain this helper from an inventory wrapper instead of constructing it directly.
     *
     * @param group the native slot group
     * @param menu the menu whose slot list defines the reported indices
     ^/
    @DocletIgnore
    public SlotGroupHelper(SlotGroup group, AbstractContainerMenu menu) {
        super(group);
        this.menu = menu;
    }

    /^*
     * Returns the menu section the group represents, such as {@code INVENTORY}, {@code HOTBAR},
     * {@code CONTAINER} or {@code RESULT}. The name comes from the first slot widget in the group.
     *
     * @return the section name, or {@code UNKNOWN} when the group has no children
     ^/
    public String getSection() {
        if (base.children().isEmpty()) {
            return "UNKNOWN";
        }
        return base.children().get(0).slot().getSection().name();
    }

    /^*
     * Returns the game's localized display name for the group, not a section identifier.
     *
     * @return the group name
     ^/
    public TextHelper getName() {
        return TextHelper.wrap(base.getMessage());
    }

    /^*
     * Returns the menu indices of the group's slot widgets, in child order. Indices are into the
     * current menu's full slot list, the same numbering used by {@code Inventory.getSlot(int)}.
     *
     * @return the group's menu slot indices
     ^/
    public int[] getSlots() {
        int[] indices = new int[base.children().size()];
        int count = 0;
        for (SlotWidget widget : base.children()) {
            int index = menu.slots.indexOf(widget.slot());
            if (index >= 0) {
                indices[count++] = index;
            }
        }
        return Arrays.copyOf(indices, count);
    }

    /^*
     * Returns the menu index of the group's focused slot widget.
     *
     * @return the focused menu slot index, or {@code -1} when none of its slots is focused
     ^/
    public int getFocusedSlotIndex() {
        for (SlotWidget widget : base.children()) {
            if (widget.isFocused()) {
                return menu.slots.indexOf(widget.slot());
            }
        }
        return -1;
    }

    /^*
     * Returns whether the group itself or one of its slots owns focus.
     *
     * @return {@code true} while the group or one of its slots is focused
     ^/
    public boolean isFocused() {
        return base.isFocused() || base.children().stream().anyMatch(SlotWidget::isFocused);
    }

    /^*
     * Returns the narration text the game would read for the group, including its list or grid
     * position and usage hints.
     *
     * @return the narration text, or an empty string when it contributes none
     ^/
    public String getNarration() {
        return ScreenNarration.collect(base, isFocused());
    }

    /^*
     * @return the section name and the group's menu indices
     ^/
    @Override
    public String toString() {
        return String.format("SlotGroupHelper:{\"section\": \"%s\", \"slots\": %s}", getSection(), Arrays.toString(getSlots()));
    }

}
*///?}
