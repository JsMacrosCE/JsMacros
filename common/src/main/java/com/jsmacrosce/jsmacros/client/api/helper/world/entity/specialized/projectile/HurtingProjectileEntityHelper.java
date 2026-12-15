package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.projectile;

import com.jsmacrosce.doclet.DocletCategory;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
*///? } else {
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
//? }

/**
 * Common queries for projectiles that accelerate toward a target, such as fireballs, wither
 * skulls, and wind charges.
 * <pre>
 * const fireballs = World.getEntities(32, "fireball", "small_fireball", "dragon_fireball");
 * if (fireballs !== null) {
 *   for (const entity of fireballs) {
 *     if (!(entity instanceof EntityHelpers.HurtingProjectile)) continue;
 *     Chat.log(`acceleration ${entity.getAccelerationPower()}`);
 *   }
 * }
 * </pre>
 *
 * @param <T> the hurting projectile type wrapped by this helper
 * @since 2.4.0
 */
@DocletCategory("Entities/Projectiles")
@SuppressWarnings("unused")
public class HurtingProjectileEntityHelper<T extends AbstractHurtingProjectile> extends ProjectileEntityHelper<T> {

    /**
     * Wraps the supplied hurting projectile and retains its reference for this helper.
     *
     * @param base the hurting projectile to wrap
     */
    public HurtingProjectileEntityHelper(T base) {
        super(base);
    }

    /**
     * Returns the acceleration applied to this projectile each tick. Vanilla fireballs use
     * {@code 0.1}; some projectiles halve it after a collision.
     *
     * @return the acceleration power
     */
    public double getAccelerationPower() {
        return base.accelerationPower;
    }

}
