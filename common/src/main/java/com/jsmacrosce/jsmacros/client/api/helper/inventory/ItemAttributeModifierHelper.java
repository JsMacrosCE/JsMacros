package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * Describes one configured item attribute modifier and where it applies.
 * <pre>
 * const modifiers = Player.getPlayer()?.getMainHand().getComponents().getAttributeModifiers();
 * if (modifiers != null) {
 *   for (const modifier of modifiers) {
 *     Chat.log(`${modifier.getAttributeId()}: ${modifier.getOperation()} ${modifier.getAmount()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Equipment and Enchantments")
public final class ItemAttributeModifierHelper extends BaseHelper<ItemAttributeModifiers.Entry> {
    ItemAttributeModifierHelper(ItemAttributeModifiers.Entry entry) {
        super(entry);
    }

    /** @return the attribute's registry ID, or {@code "[unregistered]"} for an inline attribute */
    public String getAttributeId() {
        return base.attribute().getRegisteredName();
    }

    /** @return this modifier's ID, separate from the attribute it changes */
    public String getModifierId() {
        return base.modifier().id().toString();
    }

    /** @return the modifier amount, interpreted according to its operation */
    public double getAmount() {
        return base.modifier().amount();
    }

    /** @return the operation name, such as {@code "add_value"} or {@code "add_multiplied_base"} */
    public String getOperation() {
        return base.modifier().operation().getSerializedName();
    }

    /** @return the equipment slot group name, such as {@code "mainhand"} or {@code "armor"} */
    public String getSlotGroup() {
        return base.slot().getSerializedName();
    }
}
