package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive;

import com.jsmacrosce.doclet.DocletCategory;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.fish.Salmon;
*///?} else {
import net.minecraft.world.entity.animal.Salmon;
//?}

/**
 * Reads a salmon's size variant. The variant controls the fish's model size and is
 * synchronized, so scripts can distinguish small, medium and large salmon.
 * <pre>
 * const salmon = World.getEntities(32, "salmon");
 * if (salmon !== null) {
 *   for (const entity of salmon) {
 *     if (!(entity instanceof EntityHelpers.Salmon)) continue;
 *     Chat.log(`${entity.getVariant()} salmon at ${entity.getPos()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entities/Animals")
@SuppressWarnings("unused")
public class SalmonEntityHelper extends FishEntityHelper<Salmon> {

    /**
     * Wraps the supplied salmon and retains its reference for this helper.
     *
     * @param base salmon entity to wrap
     */
    public SalmonEntityHelper(Salmon base) {
        super(base);
    }

    /**
     * Returns the salmon's size variant.
     *
     * @return one of {@code small}, {@code medium} or {@code large}
     */
    public String getVariant() {
        return base.getVariant().getSerializedName();
    }

    /**
     * Returns the salmon's model scale multiplier for its variant.
     *
     * @return the scale multiplier
     */
    public float getSizeScale() {
        return base.getSalmonScale();
    }

}
