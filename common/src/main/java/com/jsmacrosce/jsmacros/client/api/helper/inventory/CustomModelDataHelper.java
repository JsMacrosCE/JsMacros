package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.world.item.component.CustomModelData;

import java.util.List;

/**
 * Reads the four indexed lists resource packs can use to select or tint item models.
 * <pre>
 * const data = Player.getPlayer()?.getMainHand().getComponents().getCustomModelData();
 * if (data != null) {
 *   for (const label of data.getStrings()) Chat.log(label);
 * }
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Appearance and Fireworks")
public final class CustomModelDataHelper extends BaseHelper<CustomModelData> {
    CustomModelDataHelper(CustomModelData modelData) {
        super(modelData);
    }

    /** @return the numeric values in component order */
    public List<Float> getFloats() {
        return List.copyOf(base.floats());
    }

    /** @return the boolean flags in component order */
    public List<Boolean> getFlags() {
        return List.copyOf(base.flags());
    }

    /** @return the strings in component order */
    public List<String> getStrings() {
        return List.copyOf(base.strings());
    }

    /** @return the packed RGB colors in component order */
    public List<Integer> getColors() {
        return List.copyOf(base.colors());
    }
}
