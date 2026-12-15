package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.world.item.component.Consumable;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Reads how a stack is consumed. Nutrition and potion contents are separate components.
 * <pre>
 * const use = Player.getPlayer()?.getMainHand().getComponents().getConsumable();
 * if (use != null) Chat.log(`${use.getAnimation()} takes ${use.getDurationTicks()} ticks`);
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Food and Potions")
public final class ConsumableComponentHelper extends BaseHelper<Consumable> {
    ConsumableComponentHelper(Consumable consumable) {
        super(consumable);
    }

    /** @return the configured consumption time in seconds */
    public float getDurationSeconds() {
        return base.consumeSeconds();
    }

    /** @return the consumption time Minecraft uses, in ticks */
    public int getDurationTicks() {
        return base.consumeTicks();
    }

    /** @return the animation name, such as {@code "eat"} or {@code "drink"} */
    public String getAnimation() {
        return base.animation().getSerializedName();
    }

    /** @return the consumption sound ID, or {@code null} on Minecraft 26.4 and later if there is no sound */
    //? if >=26.4 {
    /*@Nullable
    *///?}
    public String getSoundId() {
        //? if >=26.4 {
        /*return base.sound().map(sound -> sound.value().location().toString()).orElse(null);
        *///?} else {
        return base.sound().value().location().toString();
        //?}
    }

    /** @return whether consuming the item is configured to show particles */
    public boolean hasParticles() {
        return base.hasConsumeParticles();
    }

    /**
     * Lists the effects configured in this component. Other components, such as potion contents,
     * can provide additional effects.
     *
     * @return the configured effects in Minecraft's application order
     */
    public List<ConsumeEffectHelper> getEffects() {
        return base.onConsumeEffects().stream().map(ConsumeEffectHelper::new).toList();
    }
}
