package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.mob;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.MobEntityHelper;
import org.jetbrains.annotations.Nullable;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
*///? } else {
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
//? }

//? if >=26.4 {
/*import net.minecraft.world.entity.monster.zombie.Frostbite;
*///? }

/**
 * Reads zombie conversion state. Drowned, zombie-villager and frostbite helpers inherit this
 * API, but their conversion targets differ.
 * <pre>
 * const zombies = World.getEntities(32, "zombie");
 * if (zombies !== null) {
 *   for (const entity of zombies) {
 *     if (!(entity instanceof EntityHelpers.Zombie)) continue;
 *     if (entity.isConvertingToDrowned()) {
 *       Chat.log(`a zombie at ${entity.getPos()} is turning, with maximum health ${entity.getMaxHealth()}`);
 *     }
 *   }
 * }
 * </pre>
 *
 * @param <T> the zombie entity type wrapped by this helper
 * @author Etheradon
 * @since 1.8.4
 */
@DocletCategory("Entities/Hostile Mobs")
@SuppressWarnings("unused")
public class ZombieEntityHelper<T extends Zombie> extends MobEntityHelper<T> {

    /** Wraps the supplied zombie.
     * @param base zombie to wrap
     */
    public ZombieEntityHelper(T base) {
        super(base);
    }

    /**
     * Alias for {@link #isUnderwaterConverting()}. The name is historical: husks converting into
     * regular zombies also report {@code true}.
     *
     * @return whether the underwater conversion flag is set
     * @since 1.8.4
     */
    public boolean isConvertingToDrowned() {
        return isUnderwaterConverting();
    }

    /**
     * Checks whether underwater conversion is active. Use
     * {@link #getDrowningConversionTargetId()} to identify the target.
     *
     * @return whether underwater conversion is active
     * @since 2.4.0
     */
    public boolean isUnderwaterConverting() {
        return base.isUnderWaterConverting();
    }

    /**
     * Checks whether freezing conversion is active. Use
     * {@link #getFreezingConversionTargetId()} to identify the target. Freezing conversion exists
     * on Minecraft 26.4 and later; earlier targets report {@code false}.
     *
     * @return whether freezing conversion is active
     * @since 2.4.0
     */
    public boolean isFreezingConverting() {
        //? if >=26.4 {
        /*return base.isFreezingConverting();
        *///?} else {
        return false;
        //?}
    }

    /**
     * Gets the vanilla entity type it becomes after drowning, as a registry id. Regular zombies
     * become drowned; husks and frostbites become regular zombies. The target is fixed for the
     * type, independent of any conversion in progress.
     *
     * @return the target entity type id, or {@code null} when the type has no drowning conversion
     * @since 2.4.0
     */
    @Nullable
    public String getDrowningConversionTargetId() {
        if (base instanceof Husk) {
            return "minecraft:zombie";
        }
        if (base instanceof Drowned || base instanceof ZombieVillager || base instanceof ZombifiedPiglin) {
            return null;
        }
        //? if >=26.4 {
        /*if (base instanceof Frostbite) {
            return "minecraft:zombie";
        }
        *///? }
        return "minecraft:drowned";
    }

    /**
     * Gets the vanilla entity type it becomes after freezing, as a registry id. Regular zombies
     * become frostbites; husks and drowned become regular zombies. The target is fixed for the
     * type, independent of any conversion in progress. Freezing conversion exists on Minecraft
     * 26.4 and later; earlier targets return {@code null}.
     *
     * @return the target entity type id, or {@code null} when the type has no freezing conversion
     * @since 2.4.0
     */
    @Nullable
    public String getFreezingConversionTargetId() {
        //? if >=26.4 {
        /*if (base instanceof Frostbite || base instanceof ZombieVillager || base instanceof ZombifiedPiglin) {
            return null;
        }
        if (base instanceof Husk || base instanceof Drowned) {
            return "minecraft:zombie";
        }
        return "minecraft:frostbite";
        *///?} else {
        return null;
        //?}
    }

}
