package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.vehicle;

import com.jsmacrosce.doclet.DocletCategory;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
*///?} else {
import net.minecraft.world.entity.vehicle.MinecartChest;
//?}

/**
 * A chest minecart with 27 container slots.
 * <pre>
 * const carts = World.getEntities(32, "chest_minecart");
 * if (carts !== null) {
 *   for (const entity of carts) {
 *     if (!(entity instanceof EntityHelpers.ChestMinecart)) continue;
 *     Chat.log(`${entity.getContainerSize()} slots`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entities/Vehicles")
@SuppressWarnings("unused")
public class ChestMinecartEntityHelper extends AbstractMinecartContainerEntityHelper<MinecartChest> {

    /**
     * Wraps the supplied chest minecart and retains its reference for this helper.
     *
     * @param base the chest minecart to wrap
     */
    public ChestMinecartEntityHelper(MinecartChest base) {
        super(base);
    }

}
