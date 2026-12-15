package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.projectile;

import com.jsmacrosce.doclet.DocletCategory;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
*///? } else {
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
//? }

/**
 * An arrow projectile, including ordinary, tipped, and spectral arrows. Pickup, weapon, critical
 * hit, and piercing state are available on the inherited arrow methods.
 *
 * <pre>
 * const arrows = World.getEntities(32, "arrow", "spectral_arrow");
 * if (arrows !== null) {
 *   for (const entity of arrows) {
 *     if (!(entity instanceof EntityHelpers.Arrow)) continue;
 *     const color = entity.getColor();
 *     if (color !== -1) Chat.log(`potion color 0x${color.toString(16)}`);
 *   }
 * }
 * </pre>
 *
 * @author Etheradon
 * @since 1.8.4
 */
@DocletCategory("Entities/Projectiles")
@SuppressWarnings("unused")
public class ArrowEntityHelper extends AbstractArrowEntityHelper<AbstractArrow> {

    /**
     * Wraps the supplied arrow projectile and retains its reference for this helper.
     *
     * @param base the arrow projectile to wrap
     */
    public ArrowEntityHelper(AbstractArrow base) {
        super(base);
    }

    /**
     * Returns the potion color of a plain arrow. Other arrow types and plain arrows without a
     * potion color both return {@code -1}.
     *
     * @return the packed potion color, or {@code -1} when unavailable.
     * @since 1.8.4
     */
    public int getColor() {
        if (base instanceof Arrow) {
            return ((Arrow) base).getColor();
        }
        return -1;
    }

}
