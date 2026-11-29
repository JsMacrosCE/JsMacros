package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive;

import com.jsmacrosce.doclet.DocletCategory;
import org.jetbrains.annotations.Nullable;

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
     * Returns the pig's biome variant ID. Pigs use data-driven cold, temperate and warm
     * variants, and servers can add more.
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

}
