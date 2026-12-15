package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.projectile;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
*///? } else {
import net.minecraft.world.entity.projectile.AbstractArrow;
//? }

/**
 * Common queries for arrow-like projectiles, including arrows, spectral arrows, and thrown
 * tridents.
 * <pre>
 * const arrows = World.getEntities(32, "arrow", "spectral_arrow", "trident");
 * if (arrows !== null) {
 *   for (const arrow of arrows) {
 *     if (!(arrow instanceof EntityHelpers.AbstractArrow)) continue;
 *     if (arrow.getPickupStatus() === "ALLOWED") {
 *       Chat.log(`can pick up ${arrow.getPickupItem().getItemId()}`);
 *     }
 *   }
 * }
 * </pre>
 *
 * @param <T> the arrow type wrapped by this helper
 * @since 2.4.0
 */
@DocletCategory("Entities/Projectiles")
@SuppressWarnings("unused")
public class AbstractArrowEntityHelper<T extends AbstractArrow> extends ProjectileEntityHelper<T> {

    /**
     * Wraps the supplied arrow and retains its reference for this helper.
     *
     * @param base the arrow projectile to wrap
     */
    public AbstractArrowEntityHelper(T base) {
        super(base);
    }

    /**
     * Returns the arrow's pickup rule. Vanilla uses {@code ALLOWED}, {@code CREATIVE_ONLY}, and
     * {@code DISALLOWED}.
     *
     * @return the pickup rule name
     */
    public String getPickupStatus() {
        return base.pickup.name();
    }

    /**
     * Returns the stack the arrow will leave behind when picked up. It can be empty when the
     * arrow has no pickup item.
     *
     * @return the pickup stack, or an empty stack when there is no pickup item
     */
    public ItemStackHelper getPickupItem() {
        return new ItemStackHelper(base.getPickupItemStackOrigin());
    }

    /**
     * Returns the weapon that fired the arrow, such as a bow or crossbow. This is the stack the
     * server used for enchantment effects, not necessarily the player's currently held item.
     *
     * @return the firing weapon, or {@code null} when the arrow has no stored weapon
     */
    @Nullable
    public ItemStackHelper getWeaponItem() {
        ItemStack weapon = base.getWeaponItem();
        return weapon == null || weapon.isEmpty() ? null : new ItemStackHelper(weapon);
    }

    /**
     * Returns whether the arrow ignores block collisions. This is set for special arrows rather
     * than for ordinary bow shots.
     *
     * @return {@code true} if the arrow has physics disabled
     */
    public boolean isNoPhysics() {
        return base.isNoPhysics();
    }

    /**
     * Returns whether the arrow is marked for critical-hit damage. Hitting a block clears this
     * state.
     *
     * @return {@code true} if the critical-hit flag is set
     */
    public boolean isCritical() {
        return base.isCritArrow();
    }

    /**
     * Returns the arrow's piercing level. Hitting a block clears the level.
     *
     * @return the arrow's piercing level
     */
    public int getPiercingLevel() {
        return base.getPierceLevel();
    }

}
