package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive;

import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.core.component.DataComponents;
import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.DyeColorHelper;
import com.jsmacrosce.jsmacros.client.util.SoundVariantSounds;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reads wolf state beyond taming: coat and sound variants, wolf armor, collar color, begging,
 * anger and wetness.
 * <pre>
 * const player = Player.getPlayer();
 * const wolves = World.getEntities(32, "wolf");
 * if (player !== null) {
 *   if (wolves !== null) {
 *     for (const entity of wolves) {
 *       if (!(entity instanceof EntityHelpers.Wolf)) continue;
 *       Chat.log(`${entity.isTamed() ? "tamed" : "wild"}, `
 *         + `collar ${entity.getCollarColor().getName()}, `
 *         + `begging ${entity.isBegging()}, angry ${entity.isAngry()}, `
 *         + `wet ${entity.isWet()}`);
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
public class WolfEntityHelper extends TameableEntityHelper<Wolf> {

    /** Wraps the supplied wolf.
     * @param base wolf to wrap
     */
    public WolfEntityHelper(Wolf base) {
        super(base);
    }

    /**
     * Checks whether the begging goal is active. Wild wolves can beg too; the goal checks for a
     * nearby player holding a bone or wolf food.
     *
     * @return whether begging off a nearby player holding something it wants
     * @since 1.8.4
     */
    public boolean isBegging() {
        return base.isInterested();
    }

    /**
     * Gets the collar color. Wild wolves have a collar color too.
     *
     * @return the collar color
     * @since 1.8.4
     */
    public DyeColorHelper getCollarColor() {
        return new DyeColorHelper(base.getCollarColor());
    }

    /**
     * Checks whether it is angry.
     *
     * @return whether angry
     * @since 1.8.4
     */
    public boolean isAngry() {
        return base.isAngry();
    }

    /**
     * Checks whether the wet flag is set. The client-side value may differ from the server
     * because the flag is not synchronized or saved.
     *
     * @return whether wet
     * @since 1.8.4
     */
    public boolean isWet() {
        return base.isWet;
    }

    /**
     * Gets the coat variant ID, such as {@code minecraft:pale}.
     *
     * @return the coat variant ID, or {@code null} when it is not registry-backed
     * @since 2.4.0
     */
    @Nullable
    public String getVariant() {
        var variant = base.get(DataComponents.WOLF_VARIANT);
        if (variant == null) return null;
        //? if >=1.21.11 {
        /*return variant.unwrapKey().map(key -> key.identifier().toString()).orElse(null);
        *///?} else {
        return variant.unwrapKey().map(key -> key.location().toString()).orElse(null);
        //?}
    }

    /**
     * Gets the sound variant ID. Sound variants select the ambient, hurt, death and other sounds
     * independently of the coat.
     *
     * @return the sound variant ID, or {@code null} when it is not registry-backed
     * @since 2.4.0
     */
    @Nullable
    public String getSoundVariant() {
        var variant = base.get(DataComponents.WOLF_SOUND_VARIANT);
        if (variant == null) return null;
        //? if >=1.21.11 {
        /*return variant.unwrapKey().map(key -> key.identifier().toString()).orElse(null);
        *///?} else {
        return variant.unwrapKey().map(key -> key.location().toString()).orElse(null);
        //?}
    }

    /**
     * Gets sound overrides for the current age, keyed by role. Keys are {@code "ambient"},
     * {@code "death"}, {@code "growl"}, {@code "hurt"}, {@code "pant"}, {@code "whine"} and
     * {@code "step"}; values are sound event ids. On 26.1-26.3 every role is present; from 26.4
     * roles the variant leaves empty are omitted, so the map can be empty.
     * <p>
     * Before 26.1 this returns {@code null} even when {@link #getSoundVariant()} reports an ID.
     *
     * @return the configured sounds, or {@code null} when no sound variant is present or on
     *         targets before 26.1
     * @since 2.4.0
     */
    @Nullable
    public Map<String, String> getSounds() {
        //? if >=26.1 {
        /*var variant = base.get(DataComponents.WOLF_SOUND_VARIANT);
        if (variant == null) return null;
        var set = base.isBaby() ? variant.value().babySounds() : variant.value().adultSounds();
        Map<String, String> sounds = new LinkedHashMap<>();
        SoundVariantSounds.put(sounds, "ambient", set.ambientSound());
        SoundVariantSounds.put(sounds, "death", set.deathSound());
        SoundVariantSounds.put(sounds, "growl", set.growlSound());
        SoundVariantSounds.put(sounds, "hurt", set.hurtSound());
        SoundVariantSounds.put(sounds, "pant", set.pantSound());
        SoundVariantSounds.put(sounds, "whine", set.whineSound());
        SoundVariantSounds.put(sounds, "step", set.stepSound());
        return sounds;
        *///? } else {
        return null;
        //?}
    }

}
