package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.projectile;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.BreezeWindCharge;
*///? } else {
import net.minecraft.world.entity.projectile.windcharge.AbstractWindCharge;
import net.minecraft.world.entity.projectile.windcharge.BreezeWindCharge;
//? }

/**
 * A wind charge projectile. Both the player-thrown wind charge and the breeze's variant use this
 * helper; use {@link #isBreezeWindCharge()} when the difference matters.
 * <pre>
 * const charges = World.getEntities(32, "wind_charge", "breeze_wind_charge");
 * if (charges !== null) {
 *   for (const entity of charges) {
 *     if (!(entity instanceof EntityHelpers.WindCharge)) continue;
 *     Chat.log(`${entity.isBreezeWindCharge() ? "breeze" : "player"} charge`);
 *   }
 * }
 * </pre>
 *
 * @param <T> the wind charge type wrapped by this helper
 * @since 2.4.0
 */
@DocletCategory("Entities/Projectiles")
@SuppressWarnings("unused")
public class WindChargeEntityHelper<T extends AbstractWindCharge> extends HurtingProjectileEntityHelper<T> {

    /**
     * Wraps the supplied wind charge and retains its reference for this helper.
     *
     * @param base the wind charge to wrap
     */
    public WindChargeEntityHelper(T base) {
        super(base);
    }

    /**
     * Returns the item associated with this wind charge, usually a wind charge item.
     *
     * @return the associated item stack, which can be empty
     */
    public ItemStackHelper getItemStack() {
        return new ItemStackHelper(base.getItem());
    }

    /**
     * Returns whether this charge was fired by a breeze rather than thrown by a player.
     *
     * @return {@code true} for a breeze wind charge
     */
    public boolean isBreezeWindCharge() {
        return base instanceof BreezeWindCharge;
    }

}
