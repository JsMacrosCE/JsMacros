package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive;

import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;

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

}
