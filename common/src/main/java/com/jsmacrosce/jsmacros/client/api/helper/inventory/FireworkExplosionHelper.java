package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.world.item.component.FireworkExplosion;

import java.util.List;

/**
 * Describes the appearance of a firework star or an explosion stored in a rocket.
 * <pre>
 * const explosion = Player.getPlayer()?.getMainHand().getComponents().getFireworkExplosion();
 * if (explosion != null) Chat.log(`${explosion.getShape()}: ${explosion.getColors().size()} colors`);
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Appearance and Fireworks")
public final class FireworkExplosionHelper extends BaseHelper<FireworkExplosion> {
    FireworkExplosionHelper(FireworkExplosion explosion) {
        super(explosion);
    }

    /** @return the shape name, such as {@code "small_ball"}, {@code "star"}, or {@code "creeper"} */
    public String getShape() {
        return base.shape().getSerializedName();
    }

    /** @return the starting colors as packed RGB integers in stored order */
    public List<Integer> getColors() {
        return List.copyOf(base.colors());
    }

    /** @return the fade colors as packed RGB integers, or an empty list when none are set */
    public List<Integer> getFadeColors() {
        return List.copyOf(base.fadeColors());
    }

    /** @return whether the explosion leaves a trail */
    public boolean hasTrail() {
        return base.hasTrail();
    }

    /** @return whether the explosion twinkles */
    public boolean hasTwinkle() {
        return base.hasTwinkle();
    }
}
