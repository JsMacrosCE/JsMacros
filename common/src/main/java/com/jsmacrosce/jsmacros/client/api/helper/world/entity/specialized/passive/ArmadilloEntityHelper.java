package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive;

import net.minecraft.world.entity.animal.armadillo.Armadillo;
import com.jsmacrosce.doclet.DocletCategory;

/**
 * Reads an armadillo's defensive state. Armadillos roll up when threatened and unroll after
 * the threat passes; the state is synchronized, so scripts see the same phase the client
 * renders.
 * <pre>
 * const armadillos = World.getEntities(32, "armadillo");
 * if (armadillos !== null) {
 *   for (const entity of armadillos) {
 *     if (!(entity instanceof EntityHelpers.Armadillo)) continue;
 *     Chat.log(`${entity.getPos()} is ${entity.getState()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entities/Animals")
@SuppressWarnings("unused")
public class ArmadilloEntityHelper extends AnimalEntityHelper<Armadillo> {

    /**
     * Wraps the supplied armadillo and retains its reference for this helper.
     *
     * @param base armadillo entity to wrap
     */
    public ArmadilloEntityHelper(Armadillo base) {
        super(base);
    }

    /**
     * Reports whether the armadillo is in any state other than idle, including rolling,
     * hiding in its shell and unrolling.
     *
     * @return {@code true} if the armadillo is scared or transitioning
     */
    public boolean isScared() {
        return base.isScared();
    }

    /**
     * Reports whether the armadillo is currently hiding in its shell.
     *
     * @return {@code true} if the armadillo should stay rolled up
     */
    public boolean shouldHideInShell() {
        return base.shouldHideInShell();
    }

    /**
     * Reports whether the armadillo is ready to switch from rolling to the scared state.
     *
     * @return {@code true} if the next state should be scared
     */
    public boolean shouldSwitchToScaredState() {
        return base.shouldSwitchToScaredState();
    }

    /**
     * Reports whether the armadillo can stay rolled up. This is false once it has been
     * threatened for long enough to peek out.
     *
     * @return {@code true} if the armadillo can remain rolled up
     */
    public boolean canStayRolledUp() {
        return base.canStayRolledUp();
    }

    /**
     * Reports whether the armadillo currently considers itself threatened.
     *
     * @return {@code true} if the armadillo is threatened
     */
    public boolean isThreatened() {
        return base.getState().isThreatened();
    }

    /**
     * Returns the armadillo's synchronized animation state.
     *
     * @return one of {@code idle}, {@code rolling}, {@code scared} or {@code unrolling}
     */
    public String getState() {
        return base.getState().getSerializedName();
    }

}
