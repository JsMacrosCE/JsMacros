package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive;

import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.util.SoundVariantSounds;

//? if >=26.1 {
/*import net.minecraft.core.component.DataComponents;
*///?}

import java.util.LinkedHashMap;
import java.util.Map;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.cow.Cow;
*///?} else {
import net.minecraft.world.entity.animal.Cow;
//?}

/**
 * Reads a cow's biome variant. Cows use data-driven cold, temperate and warm variants, and
 * servers can add more.
 * <pre>
 * const cows = World.getEntities(32, "cow");
 * if (cows !== null) {
 *   for (const entity of cows) {
 *     if (entity instanceof EntityHelpers.Cow) {
 *       Chat.log(`${entity.getVariant()} cow at ${entity.getPos()}`);
 *     }
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entity Helpers")
@SuppressWarnings("unused")
public class CowEntityHelper extends AnimalEntityHelper<Cow> {

    /**
     * Wraps the supplied cow and retains its reference for this helper.
     *
     * @param base cow entity to wrap
     */
    public CowEntityHelper(Cow base) {
        super(base);
    }

    /**
     * Returns the cow's variant ID.
     *
     * @return the variant ID, or {@code null} when the variant is not registry-backed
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
     * Gets the sound variant ID. Sound variants select the ambient, hurt, death and step sounds
     * independently of the biome variant.
     *
     * @return the sound variant ID, or {@code null} when no sound variant is present or on
     *         targets before 26.1
     * @since 2.4.0
     */
    @Nullable
    public String getSoundVariant() {
        //? if >=26.1 {
        /*var variant = base.get(DataComponents.COW_SOUND_VARIANT);
        if (variant == null) return null;
        return variant.unwrapKey().map(key -> key.identifier().toString()).orElse(null);
        *///? } else {
        return null;
        //?}
    }

    /**
     * Gets sound overrides, keyed by role. Keys are {@code "ambient"}, {@code "hurt"},
     * {@code "death"} and {@code "step"}; values are sound event ids. On 26.1-26.3 every role is
     * present; from 26.4 roles the variant leaves empty are omitted, so the map can be empty.
     *
     * @return the configured sounds, or {@code null} when no sound variant is present or on
     *         targets before 26.1
     * @since 2.4.0
     */
    @Nullable
    public Map<String, String> getSounds() {
        //? if >=26.1 {
        /*var variant = base.get(DataComponents.COW_SOUND_VARIANT);
        if (variant == null) return null;
        var set = variant.value();
        Map<String, String> sounds = new LinkedHashMap<>();
        SoundVariantSounds.put(sounds, "ambient", set.ambientSound());
        SoundVariantSounds.put(sounds, "hurt", set.hurtSound());
        SoundVariantSounds.put(sounds, "death", set.deathSound());
        SoundVariantSounds.put(sounds, "step", set.stepSound());
        return sounds;
        *///? } else {
        return null;
        //?}
    }

}
