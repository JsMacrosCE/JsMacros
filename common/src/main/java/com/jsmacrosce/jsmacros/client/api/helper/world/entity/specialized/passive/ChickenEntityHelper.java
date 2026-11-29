package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive;

import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.chicken.Chicken;
*///?} else {
import net.minecraft.world.entity.animal.Chicken;
//?}

/**
 * Reads a chicken's biome variant and chicken-jockey state. Chickens use data-driven cold
 * and temperate variants; a baby zombie or husk riding a chicken makes it a jockey.
 * <pre>
 * const chickens = World.getEntities(32, "chicken");
 * if (chickens !== null) {
 *   for (const entity of chickens) {
 *     if (!(entity instanceof EntityHelpers.Chicken)) continue;
 *     if (entity.isChickenJockey()) Chat.log(`jockey at ${entity.getPos()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entity Helpers")
@SuppressWarnings("unused")
public class ChickenEntityHelper extends AnimalEntityHelper<Chicken> {

    /**
     * Wraps the supplied chicken and retains its reference for this helper.
     *
     * @param base chicken entity to wrap
     */
    public ChickenEntityHelper(Chicken base) {
        super(base);
    }

    /**
     * Returns the chicken's variant ID.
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
     * Reports whether the chicken is carrying a baby zombie or husk.
     *
     * @return {@code true} if the chicken is a chicken jockey
     */
    public boolean isChickenJockey() {
        return base.isChickenJockey();
    }

}
