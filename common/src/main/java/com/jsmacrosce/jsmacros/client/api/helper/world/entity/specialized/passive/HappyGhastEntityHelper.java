package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Animal;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.happyghast.HappyGhast;
*///? } else if >=1.21.6 {
import net.minecraft.world.entity.animal.HappyGhast;
//?}

/**
 * Reads a happy ghast's harness and flying state. A happy ghast can carry up to four
 * passengers once it wears a harness, and it stops moving while its riders hold it still.
 * <pre>
 * const ghasts = World.getEntities(64, "happy_ghast");
 * if (ghasts !== null) {
 *   for (const entity of ghasts) {
 *     if (!(entity instanceof EntityHelpers.HappyGhast)) continue;
 *     Chat.log(`harnessed: ${entity.hasHarness()}, still: ${entity.staysStill()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
//? if >=1.21.6 {
@DocletCategory("Entities/Other Mobs")
//?} else {
/*@DocletIgnore
*///?}
@SuppressWarnings("unused")
public class HappyGhastEntityHelper extends AnimalEntityHelper<Animal> {

    /**
     * Wraps the supplied happy ghast and retains its reference for this helper.
     *
     * @param base happy ghast entity to wrap
     */
    public HappyGhastEntityHelper(Animal base) {
        super(base);
    }

    /**
     * Reports whether this happy ghast accepts a harness in its body slot. Only adult happy
     * ghasts can wear one.
     *
     * @return {@code true} if a harness can be equipped
     */
    public boolean canWearHarness() {
        return base.canUseSlot(EquipmentSlot.BODY);
    }

    /**
     * Returns the harness equipped in the body slot.
     *
     * @return the harness stack, or an empty stack when no harness is equipped
     */
    public ItemStackHelper getHarness() {
        return new ItemStackHelper(base.getBodyArmorItem());
    }

    /**
     * Reports whether a harness is equipped.
     *
     * @return {@code true} if the body slot contains an item
     */
    public boolean hasHarness() {
        return !getHarness().isEmpty();
    }

    /**
     * Reports whether this happy ghast is acting as a leash holder for other entities.
     *
     * @return {@code true} if other entities are leashed to this happy ghast
     */
    public boolean isLeashHolder() {
        //? if >=1.21.6 {
        return ((HappyGhast) base).isLeashHolder();
        //?} else {
        /*return false;
        *///?}
    }

    /**
     * Reports whether the happy ghast is waiting for its riders to stop holding it still.
     *
     * @return {@code true} while the still timeout is active
     */
    public boolean isOnStillTimeout() {
        //? if >=1.21.6 {
        return ((HappyGhast) base).isOnStillTimeout();
        //?} else {
        /*return false;
        *///?}
    }

    /**
     * Reports whether the happy ghast has been told to stay still by its riders.
     *
     * @return {@code true} if the happy ghast is staying still
     */
    public boolean staysStill() {
        //? if >=1.21.6 {
        return ((HappyGhast) base).staysStill();
        //?} else {
        /*return false;
        *///?}
    }

    /**
     * Reports whether the happy ghast is currently being flown as a vehicle.
     *
     * @return {@code true} if the happy ghast is a flying vehicle
     */
    public boolean isFlyingVehicle() {
        //? if >=1.21.6 {
        return ((HappyGhast) base).isFlyingVehicle();
        //?} else {
        /*return false;
        *///?}
    }

}
