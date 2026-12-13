package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.List;

/**
 * Reads the tooltip display component: whether the tooltip is hidden, which component IDs are
 * hidden, and on 26.4 and later whether the tooltip splits lines. An absent component means
 * Minecraft's defaults, so this helper is only returned when the component is present.
 * <pre>
 * const display = Player.getPlayer()?.getMainHand().getComponents().getTooltipDisplay();
 * if (display != null) Chat.log(`${display.getHiddenIds().size()} hidden components`);
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Items/Enchantments")
public final class TooltipDisplayHelper extends BaseHelper<TooltipDisplay> {
    TooltipDisplayHelper(TooltipDisplay base) {
        super(base);
    }

    //? if >=26.4 {
    /*/^*
     * Gets whether the tooltip splits lines.
     *
     * @return {@code true} when split lines is enabled
     ^/
    public boolean isSplitLines() {
        return base.splitLines();
    }
    *///?}

    /**
     * Checks whether the whole tooltip is hidden.
     *
     * @return whether the tooltip is hidden
     */
    public boolean isHideTooltip() {
        return base.hideTooltip();
    }

    /**
     * Lists the component ids hidden from the tooltip, in stored order.
     */
    public List<String> getHiddenIds() {
        return base.hiddenComponents().stream()
                .map(BuiltInRegistries.DATA_COMPONENT_TYPE::getKey)
                .filter(id -> id != null)
                .map(Object::toString)
                .toList();
    }
}
