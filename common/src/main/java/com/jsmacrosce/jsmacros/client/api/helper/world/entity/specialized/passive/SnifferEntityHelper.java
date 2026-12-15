package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive;

import net.minecraft.world.entity.animal.sniffer.Sniffer;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.mixin.access.MixinSniffer;

import java.util.Locale;

/**
 * Reads a sniffer's searching, sniffing and digging state. These flags are synchronized to the
 * client; the sniffer's detailed animation sequence is not exposed separately.
 * <pre>
 * const sniffers = World.getEntities(32, "sniffer");
 * if (sniffers !== null) {
 *   for (const entity of sniffers) {
 *     if (entity instanceof EntityHelpers.Sniffer && entity.isSearching()) {
 *       Chat.log(`${entity.getPos()} is looking for seeds`);
 *     }
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entities/Animals")
@SuppressWarnings("unused")
public class SnifferEntityHelper extends AnimalEntityHelper<Sniffer> {

    /**
     * Wraps the supplied sniffer and retains its reference for this helper.
     *
     * @param base sniffer entity to wrap
     */
    public SnifferEntityHelper(Sniffer base) {
        super(base);
    }

    /**
     * Returns the sniffer's synchronized state name, such as {@code idling}, {@code sniffing},
     * {@code digging} or {@code rising}.
     *
     * @return the state name
     */
    public String getState() {
        return ((MixinSniffer) base).jsmacros$getState().name().toLowerCase(Locale.ROOT);
    }

    /**
     * Reports whether the sniffer is searching for a place to dig.
     *
     * @return {@code true} while the sniffer is searching
     */
    public boolean isSearching() {
        return base.isSearching();
    }

    /**
     * Reports whether the sniffer is in its sniffing animation.
     *
     * @return {@code true} while the sniffer is sniffing
     */
    public boolean isSniffing() {
        return ((MixinSniffer) base).jsmacros$getState() == Sniffer.State.SNIFFING;
    }

    /**
     * Reports whether the sniffer is digging for seeds.
     *
     * @return {@code true} while the sniffer is digging
     */
    public boolean isDigging() {
        return ((MixinSniffer) base).jsmacros$getState() == Sniffer.State.DIGGING;
    }

    /**
     * Reports whether the sniffer is rising out of a dig.
     *
     * @return {@code true} while the sniffer is rising
     */
    public boolean isRising() {
        return ((MixinSniffer) base).jsmacros$getState() == Sniffer.State.RISING;
    }

    /**
     * Reports whether the sniffer is following a tempting item.
     *
     * @return {@code true} while the sniffer is tempted
     */
    public boolean isTempted() {
        return base.isTempted();
    }

    /**
     * Reports whether the sniffer is currently able to sniff. This covers the sniffing and
     * digging-related states, not just whether it has a target.
     *
     * @return {@code true} if the sniffer can sniff
     */
    public boolean canSniff() {
        return base.canSniff();
    }

    /**
     * Reports whether the sniffer can currently play its digging sound.
     *
     * @return {@code true} if digging sounds are allowed
     */
    public boolean canPlayDiggingSound() {
        return base.canPlayDiggingSound();
    }

}
