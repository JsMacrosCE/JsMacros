package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.projectile;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
*///? } else {
import net.minecraft.world.entity.projectile.Fireball;
//? }

/**
 * A fireball projectile. The carried item identifies the projectile in the inventory and is
 * usually a fire charge.
 * <pre>
 * const fireballs = World.getEntities(32, "fireball", "small_fireball");
 * if (fireballs !== null) {
 *   for (const entity of fireballs) {
 *     if (!(entity instanceof EntityHelpers.Fireball)) continue;
 *     Chat.log(`fireball using ${entity.getItemStack().getItemId()}`);
 *   }
 * }
 * </pre>
 *
 * @param <T> the fireball type wrapped by this helper
 * @since 2.4.0
 */
@DocletCategory("Entities/Projectiles")
@SuppressWarnings("unused")
public class FireballEntityHelper<T extends Fireball> extends HurtingProjectileEntityHelper<T> {

    /**
     * Wraps the supplied fireball and retains its reference for this helper.
     *
     * @param base the fireball to wrap
     */
    public FireballEntityHelper(T base) {
        super(base);
    }

    /**
     * Returns the item associated with this fireball. Fireballs use this for their pickup item
     * and inventory representation, not as a stored projectile payload.
     *
     * @return the associated item stack, which can be empty
     */
    public ItemStackHelper getItemStack() {
        return new ItemStackHelper(base.getItem());
    }

}
