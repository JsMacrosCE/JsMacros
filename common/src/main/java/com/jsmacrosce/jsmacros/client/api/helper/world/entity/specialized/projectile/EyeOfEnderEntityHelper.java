package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.projectile;

import net.minecraft.world.entity.projectile.EyeOfEnder;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.EntityHelper;

/**
 * An eye of ender entity. The item stored on the entity is the eye that was thrown.
 * <pre>
 * const eyes = World.getEntities(32, "eye_of_ender");
 * if (eyes !== null) {
 *   for (const entity of eyes) {
 *     if (!(entity instanceof EntityHelpers.EyeOfEnder)) continue;
 *     Chat.log(entity.getItemStack().getItemId());
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entities/Projectiles")
@SuppressWarnings("unused")
public class EyeOfEnderEntityHelper extends EntityHelper<EyeOfEnder> {

    /**
     * Wraps the supplied eye of ender and retains its reference for this helper.
     *
     * @param base the eye of ender to wrap
     */
    public EyeOfEnderEntityHelper(EyeOfEnder base) {
        super(base);
    }

    /**
     * Returns the item this eye represents.
     *
     * @return the stored item stack
     */
    public ItemStackHelper getItemStack() {
        return new ItemStackHelper(base.getItem());
    }

}
