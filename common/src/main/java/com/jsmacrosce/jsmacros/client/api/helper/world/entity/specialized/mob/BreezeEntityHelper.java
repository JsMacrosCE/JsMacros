package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.mob;

import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.breeze.Breeze;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.MobEntityHelper;

/**
 * Reads a breeze's attack and movement animation state. The pose is synchronized, so a
 * script can tell when a breeze is winding up a wind charge, inhaling, or sliding away
 * from a player.
 * <pre>
 * const breezes = World.getEntities(32, "breeze");
 * if (breezes !== null) {
 *   for (const entity of breezes) {
 *     if (entity instanceof EntityHelpers.Breeze && entity.isShooting()) {
 *       Chat.log(`a breeze at ${entity.getPos()} is firing`);
 *     }
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entities/Hostile Mobs")
@SuppressWarnings("unused")
public class BreezeEntityHelper extends MobEntityHelper<Breeze> {

    /**
     * Wraps the supplied breeze and retains its reference for this helper.
     *
     * @param base breeze entity to wrap
     */
    public BreezeEntityHelper(Breeze base) {
        super(base);
    }

    /**
     * Reports whether the breeze is in its shooting pose. This covers the wind-up and the
     * moment it fires a wind charge.
     *
     * @return {@code true} if the breeze is shooting
     */
    public boolean isShooting() {
        return base.getPose() == Pose.SHOOTING;
    }

    /**
     * Reports whether the breeze is inhaling before a jump.
     *
     * @return {@code true} if the breeze is inhaling
     */
    public boolean isInhaling() {
        return base.getPose() == Pose.INHALING;
    }

    /**
     * Reports whether the breeze is sliding.
     *
     * @return {@code true} if the breeze is sliding
     */
    public boolean isSliding() {
        return base.getPose() == Pose.SLIDING;
    }

    /**
     * Reports whether the breeze is in a long jump.
     *
     * @return {@code true} if the breeze is long-jumping
     */
    public boolean isLongJumping() {
        return base.getPose() == Pose.LONG_JUMPING;
    }

    /**
     * Returns the vertical position projectiles leave from. This is useful when predicting a
     * wind charge's path from the breeze's position.
     *
     * @return the firing height above the breeze's feet
     */
    public double getFiringYPosition() {
        return base.getFiringYPosition();
    }

}
