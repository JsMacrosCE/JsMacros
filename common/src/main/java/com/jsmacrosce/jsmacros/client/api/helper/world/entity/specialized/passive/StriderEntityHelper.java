package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive;

import net.minecraft.world.entity.monster.Strider;
import com.jsmacrosce.doclet.DocletCategory;

/**
 * Reads saddle, suffocating and boost state.
 * <pre>
 * const striders = World.getEntities(32, "strider");
 * if (striders !== null) {
 *   for (const entity of striders) {
 *     if (!(entity instanceof EntityHelpers.Strider)) continue;
 *     Chat.log(`saddled ${entity.isSaddled()}, shivering ${entity.isShivering()}`);
 *   }
 * }
 * </pre>
 *
 * @author Etheradon
 * @since 1.8.4
 */
@DocletCategory("Entities/Animals")
@SuppressWarnings("unused")
public class StriderEntityHelper extends AnimalEntityHelper<Strider> {

    /** Wraps the supplied strider.
     * @param base strider to wrap
     */
    public StriderEntityHelper(Strider base) {
        super(base);
    }

    /**
     * Checks whether a saddle is equipped.
     *
     * @return whether saddled
     * @since 1.8.4
     */
    public boolean isSaddled() {
        return base.isSaddled();
    }

    /**
     * Checks whether the suffocating flag is set. The flag is set away from warm blocks and lava,
     * and while riding a suffocating strider. The state applies a movement-speed penalty.
     *
     * @return whether suffocating
     * @since 1.8.4
     */
    public boolean isShivering() {
        return base.isSuffocating();
    }

    /**
     * Gets the total duration of the strider's warped-fungus-on-a-stick boost in ticks, not the
     * remaining time. Minecraft 26.4 and later reset it to zero when the boost ends; earlier
     * targets keep the last total.
     *
     * @return the total duration in ticks
     * @since 2.4.0
     */
    public int getBoostDuration() {
        return base.getEntityData().get(Strider.DATA_BOOST_TIME);
    }

}
