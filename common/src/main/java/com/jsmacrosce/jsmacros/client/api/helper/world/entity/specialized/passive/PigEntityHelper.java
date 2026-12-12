package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.util.SoundVariantSounds;
import org.jetbrains.annotations.Nullable;

//? if >=26.1 {
/*import net.minecraft.core.component.DataComponents;
*///?}

import java.util.LinkedHashMap;
import java.util.Map;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.pig.Pig;
*///? } else {
import net.minecraft.world.entity.animal.Pig;
//?}

/**
 * Provides pig-specific access to saddle state and the biome variant.
 * <pre>
 * const pigs = World.getEntities(32, "pig");
 * if (pigs !== null) {
 *   for (const entity of pigs) {
 *     if (!(entity instanceof EntityHelpers.Pig)) continue;
 *     if (entity.isSaddled()) {
 *       Chat.log(`a saddled pig at ${entity.getPos()}`);
 *     }
 *   }
 * }
 * </pre>
 *
 * @author Etheradon
 * @since 1.8.4
 */
@DocletCategory("Entity Helpers")
@SuppressWarnings("unused")
public class PigEntityHelper extends AnimalEntityHelper<Pig> {

    /**
     * Wraps the supplied pig and retains its reference for this helper.
     *
     * @param base pig entity to wrap
     */
    public PigEntityHelper(Pig base) {
        super(base);
    }

    /**
     * Checks whether the pig has a valid equippable item in its saddle slot.
     *
     * @return {@code true} if the pig has a valid saddle-slot item; {@code false} otherwise.
     * @since 1.8.4
     */
    public boolean isSaddled() {
        return base.isSaddled();
    }

    /**
     * Gets the total duration of the pig's carrot-on-a-stick boost in ticks, not the remaining
     * time. Minecraft 26.4 and later reset it to zero when the boost ends; earlier targets keep
     * the last total.
     *
     * @return the total duration in ticks
     * @since 2.4.0
     */
    public int getBoostDuration() {
        return base.getEntityData().get(Pig.DATA_BOOST_TIME);
    }

    /**
     * Gets the biome variant ID. Pigs use data-driven cold, temperate and warm variants, and
     * servers can add more.
     *
     * @return the variant ID, or {@code null} when the variant is not registry-backed
     * @since 2.4.0
     */
    @Nullable
    public String getVariant() {
        var variant = base.getVariant();
        //? if >=1.21.11 {
        /*return variant.unwrapKey().map(key -> key.identifier().toString()).orElse(null);
        *///?} else {
        return variant.unwrapKey().map(key -> key.location().toString()).orElse(null);
        //?}
    }

    /**
     * Gets the sound variant ID. Sound variants select the ambient, hurt, death, step and eat
     * sounds independently of the biome variant.
     *
     * @return the sound variant ID, or {@code null} when no sound variant is present or on
     *         targets before 26.1
     * @since 2.4.0
     */
    @Nullable
    public String getSoundVariant() {
        //? if >=26.1 {
        /*var variant = base.get(DataComponents.PIG_SOUND_VARIANT);
        if (variant == null) return null;
        return variant.unwrapKey().map(key -> key.identifier().toString()).orElse(null);
        *///? } else {
        return null;
        //?}
    }

    /**
     * Gets sound overrides for the current age, keyed by role. Keys are {@code "ambient"},
     * {@code "hurt"}, {@code "death"}, {@code "step"} and {@code "eat"}; values are sound event
     * ids. On 26.1-26.3 every role is present; from 26.4 roles the variant leaves empty are
     * omitted, so the map can be empty.
     *
     * @return the configured sounds, or {@code null} when no sound variant is present or on
     *         targets before 26.1
     * @since 2.4.0
     */
    @Nullable
    public Map<String, String> getSounds() {
        //? if >=26.1 {
        /*var variant = base.get(DataComponents.PIG_SOUND_VARIANT);
        if (variant == null) return null;
        var set = base.isBaby() ? variant.value().babySounds() : variant.value().adultSounds();
        Map<String, String> sounds = new LinkedHashMap<>();
        SoundVariantSounds.put(sounds, "ambient", set.ambientSound());
        SoundVariantSounds.put(sounds, "hurt", set.hurtSound());
        SoundVariantSounds.put(sounds, "death", set.deathSound());
        SoundVariantSounds.put(sounds, "step", set.stepSound());
        SoundVariantSounds.put(sounds, "eat", set.eatSound());
        return sounds;
        *///? } else {
        return null;
        //?}
    }

}
