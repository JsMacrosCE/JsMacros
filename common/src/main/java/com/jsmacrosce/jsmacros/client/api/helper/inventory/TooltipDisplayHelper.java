package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.List;

/**
 * Reads which parts of an item tooltip Minecraft shows. On 26.4 and later, it also reads
 * whether the tooltip can wrap lines.
 * <pre>
 * const display = Player.getPlayer()?.getMainHand().getComponents().getTooltipDisplay();
 * if (display != null) Chat.log(`${display.getHiddenComponentIds().size()} hidden components`);
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Items/Appearance and Fireworks")
public final class TooltipDisplayHelper extends BaseHelper<TooltipDisplay> {
    TooltipDisplayHelper(TooltipDisplay base) {
        super(base);
    }

    //? if >=26.4 {
    /*/^*
     * Checks whether Minecraft can wrap long tooltip lines.
     *
     * @return {@code true} when split lines is enabled
     ^/
    public boolean isLineWrappingEnabled() {
        return base.splitLines();
    }
    *///?}

    /**
     * Checks whether the whole tooltip is hidden.
     *
     * @return whether the tooltip is hidden
     */
    public boolean isTooltipHidden() {
        return base.hideTooltip();
    }

    /**
     * Lists item components whose details are hidden from the tooltip.
     *
     * @return the hidden component IDs in stored order
     */
    public List<String> getHiddenComponentIds() {
        return base.hiddenComponents().stream()
                .map(BuiltInRegistries.DATA_COMPONENT_TYPE::getKey)
                .filter(id -> id != null)
                .map(Object::toString)
                .toList();
    }
}
