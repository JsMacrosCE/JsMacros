package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.DyeColorHelper;
import com.jsmacrosce.jsmacros.client.util.SoundVariantSounds;

//? if >=26.1 {
/*import net.minecraft.core.component.DataComponents;
*///?}

import java.util.LinkedHashMap;
import java.util.Map;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.feline.Cat;
*///? } else {
import net.minecraft.world.entity.animal.Cat;
//?}

/**
 * A tameable cat with a coat variant and collar color.
 * <p>
 * {@link #getVariant() getVariant} is the registry id of the cat's coat - {@code
 * minecraft:tabby} and the like - with the namespace on the front. That is unlike most of
 * the variant names in this package, which are the bare serialized name such as {@code
 * red_blue}, so a script that compares variant strings across animals will not match here.
 * <p>
 * The collar is there whether or not the cat is tamed, so a collar color is not evidence of
 * anything having happened to the cat.
 * <pre>
 * const cats = World.getEntities(32, "cat");
 * if (cats !== null) {
 *   for (const entity of cats) {
  *     if (!(entity instanceof EntityHelpers.Cat)) continue;
 *     Chat.log(`a ${entity.getVariant()} cat in ${entity.getCollarColor().getName()}`);
 *   }
 * }
 * </pre>
 *
 * @author Etheradon
 * @since 1.8.4
 */
@DocletCategory("Entity Helpers")
@SuppressWarnings("unused")
public class CatEntityHelper extends TameableEntityHelper<Cat> {
    private static final Minecraft mc = Minecraft.getInstance();

    /**
     * Wraps the supplied cat, forwarding its reference to the superclass for storage.
     *
     * @param base the cat entity to wrap
     */
    public CatEntityHelper(Cat base) {
        super(base);
    }

    /**
     * Whether the cat has a sleeping position. This is distinct from its sitting order
     * ({@link TameableEntityHelper#isSitting() isSitting}) and sitting pose.
     *
     * @return {@code true} if this cat is sleeping, {@code false} otherwise.
     * @since 1.8.4
     */
    public boolean isSleeping() {
        return base.isSleeping();
    }

    /**
     * Returns the cat's collar color, whether or not it is tamed.
     *
     * @return the color of this cat's collar.
     * @since 1.8.4
     */
    public DyeColorHelper getCollarColor() {
        return new DyeColorHelper(base.getCollarColor());
    }

    /**
     * Returns the coat's registry id, including its namespace (for example,
     * {@code minecraft:tabby}). The id is obtained from the cat variant registry.
     *
     * @return the namespaced registry id of this cat's coat.
     * @since 1.8.4
     */
    public String getVariant() {
        return mc.getConnection().registryAccess().lookupOrThrow(Registries.CAT_VARIANT).getKey(base.getVariant().value()).toString();
    }

    /**
     * Gets the sound variant ID. Sound variants select the ambient, hurt, death and other
     * sounds independently of the coat.
     *
     * @return the sound variant ID, or {@code null} when no sound variant is present or on
     *         targets before 26.1
     * @since 2.4.0
     */
    @Nullable
    public String getSoundVariant() {
        //? if >=26.1 {
        /*var variant = base.get(DataComponents.CAT_SOUND_VARIANT);
        if (variant == null) return null;
        return variant.unwrapKey().map(key -> key.identifier().toString()).orElse(null);
        *///? } else {
        return null;
        //?}
    }

    /**
     * Gets sound overrides for the current age, keyed by role. Keys are {@code "ambient"},
     * {@code "strayAmbient"}, {@code "hiss"}, {@code "hurt"}, {@code "death"}, {@code "eat"},
     * {@code "begForFood"}, {@code "purr"} and {@code "purreow"}; values are sound event ids.
     * On 26.1-26.3 every role is present; from 26.4 roles the variant leaves empty are omitted,
     * so the map can be empty.
     *
     * @return the configured sounds, or {@code null} when no sound variant is present or on
     *         targets before 26.1
     * @since 2.4.0
     */
    @Nullable
    public Map<String, String> getSounds() {
        //? if >=26.1 {
        /*var variant = base.get(DataComponents.CAT_SOUND_VARIANT);
        if (variant == null) return null;
        var set = base.isBaby() ? variant.value().babySounds() : variant.value().adultSounds();
        Map<String, String> sounds = new LinkedHashMap<>();
        SoundVariantSounds.put(sounds, "ambient", set.ambientSound());
        SoundVariantSounds.put(sounds, "strayAmbient", set.strayAmbientSound());
        SoundVariantSounds.put(sounds, "hiss", set.hissSound());
        SoundVariantSounds.put(sounds, "hurt", set.hurtSound());
        SoundVariantSounds.put(sounds, "death", set.deathSound());
        SoundVariantSounds.put(sounds, "eat", set.eatSound());
        SoundVariantSounds.put(sounds, "begForFood", set.begForFoodSound());
        SoundVariantSounds.put(sounds, "purr", set.purrSound());
        SoundVariantSounds.put(sounds, "purreow", set.purreowSound());
        return sounds;
        *///? } else {
        return null;
        //?}
    }

}
