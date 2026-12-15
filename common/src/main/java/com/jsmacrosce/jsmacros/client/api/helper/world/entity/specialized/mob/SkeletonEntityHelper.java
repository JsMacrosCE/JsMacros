package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.mob;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.MobEntityHelper;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
*///?} else {
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Skeleton;
//?}

/**
 * Reads state shared by skeletons and their variants. Skeletons, Strays, Wither Skeletons and
 * Parched all use this helper. Only a regular Skeleton can report freeze conversion, because
 * that is the conversion into a Stray.
 * <pre>
 * const skeletons = World.getEntities(32, "skeleton", "stray", "wither_skeleton", "parched");
 * if (skeletons !== null) {
 *   for (const entity of skeletons) {
 *     if (!(entity instanceof EntityHelpers.Skeleton)) continue;
 *     if (entity.isShaking()) Chat.log(`${entity.getType()} is converting at ${entity.getPos()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entities/Hostile Mobs")
@SuppressWarnings("unused")
public class SkeletonEntityHelper extends MobEntityHelper<AbstractSkeleton> {

    /**
     * Wraps the supplied skeleton or skeleton variant and retains its reference for this helper.
     *
     * @param base skeleton entity to wrap
     */
    public SkeletonEntityHelper(AbstractSkeleton base) {
        super(base);
    }

    /**
     * Reports whether the skeleton is currently shaking. Shaking is used while a skeleton is
     * converting, but the helper does not expose the conversion timer.
     *
     * @return {@code true} while the skeleton is shaking
     */
    public boolean isShaking() {
        return base.isShaking();
    }

    /**
     * Reports whether a regular Skeleton is converting into a Stray. Strays, Wither Skeletons
     * and Parched return {@code false}.
     *
     * @return {@code true} while a regular Skeleton is freeze-converting
     */
    public boolean isFreezeConverting() {
        return base instanceof Skeleton skeleton && skeleton.isShaking();
    }

}
