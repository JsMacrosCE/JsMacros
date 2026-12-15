package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.decoration;

import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.api.helper.DyeColorHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.BlockPosHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.EntityHelper;

//? if >=26.3 {
/*import net.minecraft.world.entity.decoration.Cushion;
*///?}

/**
 * Reads a cushion's color and position. Cushions are seat entities that players can place
 * on the ground; a player sitting on one becomes its passenger.
 * <pre>
 * const cushions = World.getEntities(32, "cushion");
 * if (cushions !== null) {
 *   for (const entity of cushions) {
 *     if (!(entity instanceof EntityHelpers.Cushion)) continue;
 *     Chat.log(`${entity.getColor().getName()} cushion at ${entity.getBlockPos()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
//? if >=26.3 {
/*@DocletCategory("Entities/Displays and Decorations")
*///?} else {
@DocletIgnore
//?}
@SuppressWarnings("unused")
public class CushionEntityHelper extends EntityHelper<Entity> {

    /**
     * Wraps the supplied cushion and retains its reference for this helper.
     *
     * @param base cushion entity to wrap
     */
    public CushionEntityHelper(Entity base) {
        super(base);
    }

    /**
     * Returns the cushion's dye color.
     *
     * @return the color, or {@code null} on versions without cushions
     */
    @Nullable
    public DyeColorHelper getColor() {
        //? if >=26.3 {
        /*return new DyeColorHelper(((Cushion) base).getColor());
        *///?} else {
        return null;
        //?}
    }

    /**
     * Returns the block position the cushion is attached to.
     *
     * @return the cushion's attachment position
     */
    //? if <26.3 {
    @Nullable
    //?}
    @Override
    public BlockPosHelper getBlockPos() {
        //? if >=26.3 {
        /*return new BlockPosHelper(((Cushion) base).getPos());
        *///?} else {
        return null;
        //?}
    }

    /**
     * Reports whether an entity is sitting on this cushion.
     *
     * @return {@code true} if the cushion has a passenger
     */
    public boolean isOccupied() {
        return !base.getPassengers().isEmpty();
    }

    /**
     * Returns the entity sitting on this cushion.
     *
     * @return the occupant helper, or {@code null} when nobody is sitting on it
     */
    @Nullable
    public EntityHelper<?> getOccupant() {
        Entity passenger = base.getFirstPassenger();
        return passenger == null ? null : EntityHelper.create(passenger);
    }

}
