package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.vehicle;

import com.jsmacrosce.doclet.DocletCategory;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.vehicle.minecart.MinecartHopper;
*///?} else {
import net.minecraft.world.entity.vehicle.MinecartHopper;
//?}

/**
 * A hopper minecart with five container slots.
 * <pre>
 * const carts = World.getEntities(32, "hopper_minecart");
 * if (carts !== null) {
 *   for (const entity of carts) {
 *     if (!(entity instanceof EntityHelpers.HopperMinecart)) continue;
 *     Chat.log(`${entity.getContainerSize()} slots`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entities/Vehicles")
@SuppressWarnings("unused")
public class HopperMinecartEntityHelper extends AbstractMinecartContainerEntityHelper<MinecartHopper> {

    /**
     * Wraps the supplied hopper minecart and retains its reference for this helper.
     *
     * @param base the hopper minecart to wrap
     */
    public HopperMinecartEntityHelper(MinecartHopper base) {
        super(base);
    }

}
