package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.world.item.equipment.Equippable;

/**
 * Identifies the slot a stack is designed to equip into, without equipping it.
 * <pre>
 * const stack = Player.getPlayer()?.getMainHand();
 * const slot = stack?.getComponents().getEquippable()?.getSlot();
 * if (slot === "body") Chat.log("This item goes in an animal's body slot.");
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Enchantments")
public final class EquippableComponentHelper extends BaseHelper<Equippable> {
    EquippableComponentHelper(Equippable equippable) {
        super(equippable);
    }

    /**
     * Returns the slot specified by this component. The item can still have restrictions on who
     * can wear it.
     *
     * @return the slot name, such as {@code "head"}, {@code "body"}, or {@code "saddle"}
     */
    public String getSlot() {
        return base.slot().getSerializedName();
    }
}
