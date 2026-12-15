package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive;

import net.minecraft.world.entity.animal.camel.Camel;
import com.jsmacrosce.doclet.DocletCategory;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.camel.CamelHusk;
*///? }

/**
 * Reads a camel's sitting, pose-transition and dash state. Camels sit down when a player
 * dismounts or when they are unable to move, and can dash while ridden. Camel Husks use the
 * same helper and add their mob-controlled flag.
 * <pre>
 * const camels = World.getEntities(32, "camel");
 * if (camels !== null) {
 *   for (const entity of camels) {
 *     if (!(entity instanceof EntityHelpers.Camel)) continue;
 *     if (entity.isSitting()) Chat.log(`a camel is sitting at ${entity.getPos()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entities/Animals")
@SuppressWarnings("unused")
public class CamelEntityHelper extends AbstractHorseEntityHelper<Camel> {

    /**
     * Wraps the supplied camel and retains its reference for this helper.
     *
     * @param base camel entity to wrap
     */
    public CamelEntityHelper(Camel base) {
        super(base);
    }

    /**
     * Reports whether the camel is sitting.
     *
     * @return {@code true} if the camel is sitting
     */
    public boolean isSitting() {
        return base.isCamelSitting();
    }

    /**
     * Reports whether the camel currently looks seated. This can differ from {@code isSitting()}
     * for a moment while the sit animation plays.
     *
     * @return {@code true} if the camel is visually sitting
     */
    public boolean isVisuallySitting() {
        return base.isCamelVisuallySitting();
    }

    /**
     * Reports whether the camel is changing between standing and sitting.
     *
     * @return {@code true} while the camel is in a pose transition
     */
    public boolean isInPoseTransition() {
        return base.isInPoseTransition();
    }

    /**
     * Returns the signed time since the camel's last pose change. The value is negative while
     * the camel is sitting down and non-negative while it is standing up.
     *
     * @return ticks since the last pose change, signed by the direction of the change
     */
    public long getPoseTime() {
        return base.getPoseTime();
    }

    /**
     * Reports whether the camel can jump. A camel can jump only while it has a rider.
     *
     * @return {@code true} if the camel can jump now
     */
    public boolean canJump() {
        return base.canJump();
    }

    /**
     * Reports whether the camel can sprint or dash. A camel can sprint only while it has a
     * rider.
     *
     * @return {@code true} if the camel can dash now
     */
    public boolean canSprint() {
        return base.canSprint();
    }

    /**
     * Reports whether the camel is currently dashing.
     *
     * @return {@code true} while a dash is in progress
     */
    public boolean isDashing() {
        return base.isDashing();
    }

    /**
     * Returns the camel's remaining dash cooldown.
     *
     * @return the cooldown in ticks; zero means a dash can be started
     */
    public int getJumpCooldown() {
        return base.getJumpCooldown();
    }

    /**
     * Reports whether this camel is a Camel Husk that is being controlled by a mob rather than
     * a player.
     *
     * @return {@code true} for a mob-controlled Camel Husk; {@code false} for a regular camel
     *         or an uncontrolled husk
     */
    public boolean isMobControlled() {
        //? if >=1.21.11 {
        /*return base instanceof CamelHusk husk && husk.isMobControlled();
        *///?} else {
        return false;
        //?}
    }

}
