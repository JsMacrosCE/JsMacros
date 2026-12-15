package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.world.item.equipment.trim.ArmorTrim;

/**
 * Identifies an armor trim by its pattern and material.
 * <pre>
 * const trim = Player.getPlayer()?.getMainHand().getComponents().getArmorTrim();
 * if (trim != null) Chat.log(`${trim.getPatternId()} with ${trim.getMaterialId()}`);
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Equipment and Enchantments")
public final class ArmorTrimHelper extends BaseHelper<ArmorTrim> {
    ArmorTrimHelper(ArmorTrim trim) {
        super(trim);
    }

    /**
     * Returns the trim pattern, such as {@code "minecraft:sentry"}.
     *
     * @return the registered pattern ID, or {@code "[unregistered]"} for an inline pattern
     */
    public String getPatternId() {
        return base.pattern().getRegisteredName();
    }

    /**
     * Returns the trim material, such as {@code "minecraft:gold"}.
     *
     * @return the registered material ID, or {@code "[unregistered]"} for an inline material
     */
    public String getMaterialId() {
        return base.material().getRegisteredName();
    }
}
