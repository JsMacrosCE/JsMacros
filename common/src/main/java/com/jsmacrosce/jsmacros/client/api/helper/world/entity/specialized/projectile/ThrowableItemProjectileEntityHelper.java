package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.projectile;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
*///? } else {
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
//? }

/**
 * A throwable projectile that carries an item stack, such as a snowball, egg, ender pearl, or
 * experience bottle. Splash and lingering potions use the more specific potion helper.
 * <pre>
 * const snowballs = World.getEntities(32, "snowball");
 * if (snowballs !== null) {
 *   for (const entity of snowballs) {
 *     if (!(entity instanceof EntityHelpers.ThrowableItemProjectile)) continue;
 *     Chat.log(entity.getItemStack().getItemId());
 *   }
 * }
 * </pre>
 *
 * @param <T> the throwable item projectile type wrapped by this helper
 * @since 2.4.0
 */
@DocletCategory("Entities/Projectiles")
@SuppressWarnings("unused")
public class ThrowableItemProjectileEntityHelper<T extends ThrowableItemProjectile> extends ProjectileEntityHelper<T> {

    /**
     * Wraps the supplied throwable projectile and retains its reference for this helper.
     *
     * @param base the throwable projectile to wrap
     */
    public ThrowableItemProjectileEntityHelper(T base) {
        super(base);
    }

    /**
     * Returns the item stack this projectile represents. Server-created projectiles usually store
     * the item they were thrown as, and the stack can be empty when no item was supplied.
     *
     * @return the stored item stack, which can be empty
     */
    public ItemStackHelper getItemStack() {
        return new ItemStackHelper(base.getItem());
    }

}
