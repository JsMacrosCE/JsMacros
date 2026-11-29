package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.other;

import net.minecraft.world.entity.ExperienceOrb;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.EntityHelper;

/**
 * An experience orb. The value is the amount of experience the orb is worth, and the icon is the
 * visual size index derived from that value.
 * <pre>
 * const orbs = World.getEntities(32, "experience_orb");
 * if (orbs !== null) {
 *   for (const entity of orbs) {
 *     if (!(entity instanceof EntityHelpers.ExperienceOrb)) continue;
 *     Chat.log(`${entity.getValue()} experience, icon ${entity.getIcon()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entity Helpers")
@SuppressWarnings("unused")
public class ExperienceOrbEntityHelper extends EntityHelper<ExperienceOrb> {

    /**
     * Wraps the supplied experience orb and retains its reference for this helper.
     *
     * @param base the experience orb to wrap
     */
    public ExperienceOrbEntityHelper(ExperienceOrb base) {
        super(base);
    }

    /**
     * Returns the amount of experience this orb is worth.
     *
     * @return the experience value
     */
    public int getValue() {
        return base.getValue();
    }

    /**
     * Returns the icon index used to render this orb. Larger values use larger icons; vanilla uses
     * indices from {@code 0} through {@code 10}.
     *
     * @return the icon index
     */
    public int getIcon() {
        return base.getIcon();
    }

}
