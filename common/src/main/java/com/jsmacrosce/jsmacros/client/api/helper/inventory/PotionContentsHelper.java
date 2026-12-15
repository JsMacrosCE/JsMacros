package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.StatusEffectHelper;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionContents;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads the base potion, effects, and color stored on a potion or tipped arrow stack.
 * <pre>
 * const contents = Player.getPlayer()?.getMainHand().getComponents().getPotionContents();
 * if (contents != null) {
 *   for (const effect of contents.getEffects()) Chat.log(effect.getId());
 * }
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Food and Potions")
public final class PotionContentsHelper extends BaseHelper<PotionContents> {
    PotionContentsHelper(PotionContents contents) {
        super(contents);
    }

    /**
     * Returns the base potion's ID. Custom effects can exist without a base potion.
     *
     * @return the potion ID, {@code "[unregistered]"} for an inline value, or {@code null} if absent
     */
    @Nullable
    public String getPotionId() {
        return base.potion().map(Holder::getRegisteredName).orElse(null);
    }

    /**
     * Returns copies of the base potion's effects followed by any custom effects. Durations are the
     * values stored in the component, before any scaling from how the item is used.
     *
     * @return the stored effects
     */
    public List<StatusEffectHelper> getEffects() {
        List<StatusEffectHelper> effects = new ArrayList<>();
        for (MobEffectInstance effect : base.getAllEffects()) {
            effects.add(new StatusEffectHelper(new MobEffectInstance(effect)));
        }
        return effects;
    }

    /**
     * Returns the item's potion color, including a custom color when set.
     *
     * @return the potion color as an RGB integer
     */
    public int getColor() {
        return base.getColor();
    }
}
