package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.vehicle;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;

import java.util.ArrayList;
import java.util.List;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer;
*///?} else {
import net.minecraft.world.entity.vehicle.AbstractMinecartContainer;
//?}

/**
 * Common queries for minecarts that hold items, such as chest and hopper minecarts.
 * <p>
 * The client only receives the container contents while its menu is open. Outside that window
 * the list can be empty or stale; use the open container inventory for live contents.
 * <pre>
 * const carts = World.getEntities(32, "chest_minecart", "hopper_minecart");
 * if (carts !== null) {
 *   for (const entity of carts) {
 *     if (!(entity instanceof EntityHelpers.AbstractMinecartContainer)) continue;
 *     Chat.log(`${entity.getContainerSize()} slots, ${entity.getItems().size()} stacks`);
 *   }
 * }
 * </pre>
 *
 * @param <T> the container minecart type wrapped by this helper
 * @since 2.4.0
 */
@DocletCategory("Entities/Vehicles")
@SuppressWarnings("unused")
public class AbstractMinecartContainerEntityHelper<T extends AbstractMinecartContainer> extends AbstractMinecartEntityHelper<T> {

    /**
     * Wraps the supplied container minecart and retains its reference for this helper.
     *
     * @param base the container minecart to wrap
     */
    public AbstractMinecartContainerEntityHelper(T base) {
        super(base);
    }

    /**
     * Returns the number of slots in this minecart's container.
     *
     * @return the container size in slots
     */
    public int getContainerSize() {
        return base.getContainerSize();
    }

    /**
     * Returns every slot in this minecart's container, including empty slots so indices match
     * the menu. The client only receives contents while the container menu is open; see the class
     * description for the remote-server limitation.
     *
     * @return the container slots, in slot order
     */
    public List<ItemStackHelper> getItems() {
        List<ItemStackHelper> items = new ArrayList<>();
        base.getItemStacks().forEach(stack -> items.add(new ItemStackHelper(stack)));
        return items;
    }

}
