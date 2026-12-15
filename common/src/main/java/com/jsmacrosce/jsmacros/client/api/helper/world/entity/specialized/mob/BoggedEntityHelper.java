package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.mob;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.MobEntityHelper;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.monster.skeleton.Bogged;
*///?} else {
import net.minecraft.world.entity.monster.Bogged;
//?}

/**
 * Reads a bogged's sheared state. Bogged skeletons can lose their mushrooms to shears and
 * still remain hostile afterward.
 * <pre>
 * const bogged = World.getEntities(32, "bogged");
 * if (bogged !== null) {
 *   for (const entity of bogged) {
 *     if (entity instanceof EntityHelpers.Bogged && entity.canBeSheared()) {
 *       Chat.log(`a bogged at ${entity.getPos()} still has mushrooms`);
 *     }
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entities/Hostile Mobs")
@SuppressWarnings("unused")
public class BoggedEntityHelper extends MobEntityHelper<Bogged> {

    /**
     * Wraps the supplied bogged and retains its reference for this helper.
     *
     * @param base bogged entity to wrap
     */
    public BoggedEntityHelper(Bogged base) {
        super(base);
    }

    /**
     * Reports whether the bogged has already been sheared.
     *
     * @return {@code true} if the mushrooms have been removed
     */
    public boolean isSheared() {
        return base.isSheared();
    }

    /**
     * Reports whether the bogged can currently be sheared for mushrooms.
     *
     * @return {@code true} if shears would remove mushrooms now
     */
    public boolean canBeSheared() {
        return base.readyForShearing();
    }

}
