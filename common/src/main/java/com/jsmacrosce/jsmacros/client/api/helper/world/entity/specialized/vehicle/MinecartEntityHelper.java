package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.vehicle;

import com.jsmacrosce.doclet.DocletCategory;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.vehicle.minecart.Minecart;
*///?} else {
import net.minecraft.world.entity.vehicle.Minecart;
//?}

/**
 * A plain rideable minecart without a container or special behavior.
 * <pre>
 * const carts = World.getEntities(32, "minecart");
 * if (carts !== null) {
 *   for (const entity of carts) {
 *     if (!(entity instanceof EntityHelpers.Minecart)) continue;
 *     Chat.log(`minecart at ${entity.getPos()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entities/Vehicles")
@SuppressWarnings("unused")
public class MinecartEntityHelper extends AbstractMinecartEntityHelper<Minecart> {

    /**
     * Wraps the supplied minecart and retains its reference for this helper.
     *
     * @param base the minecart to wrap
     */
    public MinecartEntityHelper(Minecart base) {
        super(base);
    }

}
