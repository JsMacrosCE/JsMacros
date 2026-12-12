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
 * Provides access to wolf-specific state, including taming, coat and sound variants, wolf
 * armor, collar color, begging, anger and wetness.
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

    /** Wraps the wolf and retains its reference for this helper.
     * @param base wolf entity to wrap
     */
    public WolfEntityHelper(Wolf base) {
        super(base);
    }

    /**
     * Whether the wolf's begging goal is active. Wild wolves can beg too; the goal checks
     * for a nearby player holding a bone or wolf food.
     *
     * @return {@code true} if this wolf is begging off a nearby player holding something it
     * wants, {@code false} otherwise.
     * @since 1.8.4
     */
    public boolean isBegging() {
        return base.isInterested();
    }

    /**
     * Returns the wolf's collar color. Wild wolves have a collar color too, so this does not
     * indicate whether the wolf is tamed.
     *
     * @return the color of this wolf's collar.
     * @since 1.8.4
     */
    public DyeColorHelper getCollarColor() {
        return new DyeColorHelper(base.getCollarColor());
    }

    /**
     * Whether the wolf is angry; this reports anger state, not a timer value or its current
     * target.
     *
     * @return {@code true} if this wolf is angry, {@code false} otherwise.
     * @since 1.8.4
     */
    public boolean isAngry() {
        return base.isAngry();
    }

    /**
     * Whether the wolf's wet flag is set. The flag is updated by its water/rain and drying
     * behavior, but is not synchronized or saved, so the client-side value may not reflect
     * the server's state.
     *
     * @return {@code true} if this wolf is wet, {@code false} otherwise.
     * @since 1.8.4
     */
    public boolean isWet() {
        return base.isWet;
    }

    /**
     * Returns the wolf's coat variant ID, such as {@code minecraft:pale}.
     *
     * @return the variant ID, or {@code null} when the variant is not registry-backed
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
     * Returns the wolf's sound variant ID. Sound variants select the ambient, hurt and death
     * sounds independently of the coat.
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
