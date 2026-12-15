package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.projectile;

import com.jsmacrosce.doclet.DocletCategory;

//? if >=26.4 {
/*import net.minecraft.world.entity.projectile.throwableitemprojectile.IceBall;

/^*
 * Identifies an ice ball, the projectile thrown by an ice ball item, and exposes the
 * throwable-item queries it inherits.
 * <pre>
 * const balls = World.getEntities(32, "ice_ball");
 * if (balls !== null) {
 *   for (const ball of balls) {
 *     if (!(ball instanceof EntityHelpers.IceBall)) continue;
 *     Chat.log(`ice ball at ${ball.getPos()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 ^/
@DocletCategory("Entities/Projectiles")
@SuppressWarnings("unused")
public class IceBallEntityHelper extends ThrowableItemProjectileEntityHelper<IceBall> {

    /^*
     * Wraps the supplied ice ball.
     *
     * @param base ice ball to wrap
     ^/
    public IceBallEntityHelper(IceBall base) {
        super(base);
    }

}
*///?}
