package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.vehicle;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.BlockPosHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.BlockStateHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.DirectionHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.EntityHelper;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
*///?} else {
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.NewMinecartBehavior;
//?}

/**
 * Common queries for every minecart, including the block shown inside it and the movement
 * behavior the client is using.
 * <pre>
 * const carts = World.getEntities(32, "minecart", "chest_minecart", "hopper_minecart");
 * if (carts !== null) {
 *   for (const entity of carts) {
 *     if (!(entity instanceof EntityHelpers.AbstractMinecart)) continue;
 *     Chat.log(`${entity.getBehaviorType()} minecart showing ${entity.getDisplayBlockState().getId()}`);
 *   }
 * }
 * </pre>
 *
 * @param <T> the minecart type wrapped by this helper
 * @since 2.4.0
 */
@DocletCategory("Entities/Vehicles")
@SuppressWarnings("unused")
public class AbstractMinecartEntityHelper<T extends AbstractMinecart> extends EntityHelper<T> {

    /**
     * Wraps the supplied minecart and retains its reference for this helper.
     *
     * @param base the minecart to wrap
     */
    public AbstractMinecartEntityHelper(T base) {
        super(base);
    }

    /**
     * Returns the block state the minecart is currently displaying. A minecart without custom
     * display data shows the block for its type.
     *
     * @return the displayed block state
     */
    public BlockStateHelper getDisplayBlockState() {
        return new BlockStateHelper(base.getDisplayBlockState());
    }

    /**
     * Returns the default display block state for this minecart type, ignoring any custom display
     * data.
     *
     * @return the default display block state
     */
    public BlockStateHelper getDefaultDisplayBlockState() {
        return new BlockStateHelper(base.getDefaultDisplayBlockState());
    }

    /**
     * Returns the vertical offset applied to the displayed block.
     *
     * @return the display offset
     */
    public int getDisplayOffset() {
        return base.getDisplayOffset();
    }

    /**
     * Returns the default vertical offset for this minecart type.
     *
     * @return the default display offset
     */
    public int getDefaultDisplayOffset() {
        return base.getDefaultDisplayOffset();
    }

    /**
     * Returns whether the client is using the newer rail-movement behavior. Vanilla uses the new
     * behavior for some minecart types and the old behavior for others.
     *
     * @return {@code true} for the new behavior
     */
    public boolean isNewBehavior() {
        return base.getBehavior() instanceof NewMinecartBehavior;
    }

    /**
     * Returns the movement behavior name, either {@code "new"} or {@code "old"}.
     *
     * @return the behavior name
     */
    public String getBehaviorType() {
        return isNewBehavior() ? "new" : "old";
    }

    /**
     * Returns the direction the minecart is moving.
     *
     * @return the movement direction
     */
    public DirectionHelper getMotionDirection() {
        return new DirectionHelper(base.getMotionDirection());
    }

    /**
     * Returns the block position of the rail below the minecart, or the minecart's own block
     * position when no rail is known.
     *
     * @return the rail or current block position
     */
    public BlockPosHelper getRailPos() {
        return new BlockPosHelper(base.getCurrentBlockPosOrRailBelow());
    }

    /**
     * Returns the item this minecart drops when broken.
     *
     * @return the minecart's item stack
     */
    public ItemStackHelper getItemStack() {
        return new ItemStackHelper(base.getPickResult());
    }

}
