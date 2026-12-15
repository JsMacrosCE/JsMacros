package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.MobEntityHelper;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.golem.CopperGolem;
*///?}

//? if 1.21.10 {
/*import net.minecraft.world.entity.animal.coppergolem.CopperGolem;
*///?}

/**
 * Reads a copper golem's task, oxidation and antenna state. Copper golems sort items into
 * chests, weather over time, and can be waxed or turned into a statue by other game systems.
 * <pre>
 * const golems = World.getEntities(32, "copper_golem");
 * if (golems !== null) {
 *   for (const entity of golems) {
 *     if (!(entity instanceof EntityHelpers.CopperGolem)) continue;
 *     Chat.log(`${entity.getWeatherState()} copper golem is ${entity.getState()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
//? if >=1.21.10 {
/*@DocletCategory("Entities/Other Mobs")
*///? } else {
@DocletIgnore
//?}
@SuppressWarnings("unused")
public class CopperGolemEntityHelper extends MobEntityHelper<Mob> {

    /**
     * Wraps the supplied copper golem and retains its reference for this helper.
     *
     * @param base copper golem entity to wrap
     */
    public CopperGolemEntityHelper(Mob base) {
        super(base);
    }

    /**
     * Returns the copper golem's synchronized task state.
     *
     * @return the state name, or {@code null} on versions without copper golems
     */
    @Nullable
    public String getState() {
        //? if >=1.21.10 {
        /*return ((CopperGolem) base).getState().getSerializedName();
        *///?} else {
        return null;
        //?}
    }

    /**
     * Returns the copper golem's oxidation level.
     *
     * @return one of {@code unaffected}, {@code exposed}, {@code weathered} or
     *         {@code oxidized}, or {@code null} on versions without copper golems
     */
    @Nullable
    public String getWeatherState() {
        //? if >=1.21.10 {
        /*return ((CopperGolem) base).getWeatherState().getSerializedName();
        *///?} else {
        return null;
        //?}
    }

    /**
     * Returns how far from a container the copper golem can interact.
     *
     * @return the interaction range in blocks, or zero on versions without copper golems
     */
    public double getContainerInteractionRange() {
        //? if >=1.21.10 {
        /*return ((CopperGolem) base).getContainerInteractionRange();
        *///?} else {
        return 0.0;
        //?}
    }

    /**
     * Returns the item in the copper golem's antenna slot.
     *
     * @return the antenna item, or an empty stack when none is equipped
     */
    public ItemStackHelper getAntenna() {
        return new ItemStackHelper(base.getItemBySlot(EquipmentSlot.SADDLE));
    }

    /**
     * Reports whether an antenna is equipped.
     *
     * @return {@code true} if the antenna slot contains an item
     */
    public boolean hasAntenna() {
        return !getAntenna().isEmpty();
    }

}
