package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.mob;

import net.minecraft.world.entity.monster.creaking.Creaking;
import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.world.BlockPosHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.MobEntityHelper;

/**
 * Reads a Creaking's active and breaking state and the Creaking Heart position it belongs to.
 * The home position is sent by the server, so it is available for a heart-bound Creaking without
 * querying the heart block.
 * <pre>
 * const creakings = World.getEntities(32, "creaking");
 * if (creakings !== null) {
 *   for (const entity of creakings) {
 *     if (!(entity instanceof EntityHelpers.Creaking)) continue;
 *     if (entity.isActive() && entity.canMove()) {
 *       Chat.log(`active creaking at ${entity.getPos()}`);
 *     }
 *   }
 * }
 * </pre>
 *
 * @author Etheradon
 * @since 2.4.0
 */
@DocletCategory("Entities/Hostile Mobs")
@SuppressWarnings("unused")
public class CreakingEntityHelper extends MobEntityHelper<Creaking> {

    /**
     * Wraps the supplied Creaking and retains its reference for this helper.
     *
     * @param base Creaking entity to wrap
     */
    public CreakingEntityHelper(Creaking base) {
        super(base);
    }

    /**
     * Reports whether this Creaking is currently active. An inactive Creaking cannot be damaged
     * and does not attack.
     *
     * @return {@code true} if the Creaking is active
     */
    public boolean isActive() {
        return base.isActive();
    }

    /**
     * Reports whether this Creaking is allowed to move. A Creaking stops moving while a player is
     * looking at it.
     *
     * @return {@code true} if the Creaking can move
     */
    public boolean canMove() {
        return base.canMove();
    }

    /**
     * Reports whether this Creaking is breaking apart after its heart was destroyed.
     *
     * @return {@code true} if the Creaking is tearing down
     */
    public boolean isTearingDown() {
        return base.isTearingDown();
    }

    /**
     * Reports whether this Creaking currently shows glowing eyes.
     *
     * @return {@code true} if the eyes are glowing
     */
    public boolean hasGlowingEyes() {
        return base.hasGlowingEyes();
    }

    /**
     * Reports whether this Creaking is bound to a Creaking Heart. A bound Creaking returns
     * {@code true} from {@code isHeartBound()} and has a non-null home position.
     *
     * @return {@code true} if a heart position is recorded
     */
    public boolean isHeartBound() {
        return base.isHeartBound();
    }

    /**
     * Returns the block position of the Creaking Heart this entity belongs to.
     *
     * @return the heart position, or {@code null} if this Creaking is not heart-bound
     */
    @Nullable
    public BlockPosHelper getHomePos() {
        var pos = base.getHomePos();
        return pos == null ? null : new BlockPosHelper(pos);
    }

}
