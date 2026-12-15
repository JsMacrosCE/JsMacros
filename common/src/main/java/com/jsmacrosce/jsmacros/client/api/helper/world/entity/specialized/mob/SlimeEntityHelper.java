package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.mob;

import net.minecraft.world.entity.monster.Slime;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.MobEntityHelper;

//? if >=26.2 {
/*import com.jsmacrosce.doclet.DocletIgnore;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import org.jetbrains.annotations.ApiStatus;
*///? }

/**
 * Reads the size of a slime or magma cube.
 * <pre>
 * const slimes = World.getEntities(32, "slime");
 * if (slimes !== null) {
 *   for (const entity of slimes) {
 *     if (!(entity instanceof EntityHelpers.Slime)) continue;
 *     // Tiny slimes do not deal melee damage; larger slimes can split when killed.
 *     if (!entity.isSmall()) {
 *       Chat.log(`a slime at ${entity.getPos()} is size ${entity.getSize()}, ${entity.getMaxHealth()} health`);
 *     }
 *   }
 * }
 * </pre>
 *
 * @author Etheradon
 * @since 1.8.4
 */
@DocletCategory("Entities/Hostile Mobs")
@SuppressWarnings("unused")
//? if >=26.2 {
/*public class SlimeEntityHelper extends MobEntityHelper<AbstractCubeMob> {
*///? } else {
public class SlimeEntityHelper extends MobEntityHelper<Slime> {
//? }

    /**
     * Wraps the supplied slime and retains its reference for this helper.
     *
     * @param base slime entity to wrap
     */
    public SlimeEntityHelper(Slime base) {
        super(base);
    }

    // Magma cubes no longer extend Slime, but scripts still receive the same helper.
    //? if >=26.2 {
    /*@ApiStatus.Internal
    @DocletIgnore
    public SlimeEntityHelper(MagmaCube base) {
        super(base);
    }
    *///? }

    /**
     * @return the current size of the slime or magma cube
     * @since 1.8.4
     */
    public int getSize() {
        return base.getSize();
    }

    /**
     * @return {@code true} if the slime or magma cube is size 1 or smaller
     * @since 1.8.4
     */
    public boolean isSmall() {
        return base.isTiny();
    }

}
