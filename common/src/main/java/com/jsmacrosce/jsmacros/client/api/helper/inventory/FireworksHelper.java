package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.world.item.component.Fireworks;

import java.util.List;

/**
 * Reads a rocket's flight duration and the explosions it carries.
 * <pre>
 * const rocket = Player.getPlayer()?.getMainHand().getComponents().getFireworks();
 * if (rocket != null) {
 *   Chat.log(`Flight duration ${rocket.getFlightDuration()}; ${rocket.getExplosions().size()} explosions`);
 * }
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Appearance and Fireworks")
public final class FireworksHelper extends BaseHelper<Fireworks> {
    FireworksHelper(Fireworks fireworks) {
        super(fireworks);
    }

    /** @return the flight duration shown in the rocket tooltip, rather than its lifetime in ticks */
    public int getFlightDuration() {
        return base.flightDuration();
    }

    /** @return the explosions in the order stored on the rocket */
    public List<FireworkExplosionHelper> getExplosions() {
        return base.explosions().stream().map(FireworkExplosionHelper::new).toList();
    }
}
