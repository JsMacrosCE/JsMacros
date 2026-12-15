package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.projectile;

import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;

/**
 * A firework rocket entity. A rocket can be fired at an angle, placed as a flight booster, or
 * used as a display; {@link #isShotAtAngle()} distinguishes an angled shot from a placed rocket.
 * <pre>
 * const rockets = World.getEntities(32, "firework_rocket");
 * if (rockets !== null) {
 *   for (const entity of rockets) {
 *     if (!(entity instanceof EntityHelpers.FireworkRocket)) continue;
 *     Chat.log(`rocket ${entity.isShotAtAngle() ? "fired at an angle" : "placed"} using ${entity.getItemStack().getItemId()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entities/Projectiles")
@SuppressWarnings("unused")
public class FireworkRocketEntityHelper extends ProjectileEntityHelper<FireworkRocketEntity> {

    /**
     * Wraps the supplied firework rocket and retains its reference for this helper.
     *
     * @param base the firework rocket to wrap
     */
    public FireworkRocketEntityHelper(FireworkRocketEntity base) {
        super(base);
    }

    /**
     * Returns the firework rocket item this entity represents.
     *
     * @return the rocket item stack
     */
    public ItemStackHelper getItemStack() {
        return new ItemStackHelper(base.getItem());
    }

    /**
     * Returns whether the rocket was shot at an angle rather than placed straight down.
     *
     * @return {@code true} if the rocket was shot at an angle
     */
    public boolean isShotAtAngle() {
        return base.isShotAtAngle();
    }

}
