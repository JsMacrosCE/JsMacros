package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive;

import net.minecraft.world.entity.animal.frog.Tadpole;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;

/**
 * Reads a tadpole's bucket and age-lock state. Tadpoles use their own growth counter rather than
 * the age field on {@code Animal}, so they are not covered by {@code AnimalEntityHelper}'s age
 * lock accessor.
 * <pre>
 * const tadpoles = World.getEntities(16, "tadpole");
 * if (tadpoles !== null) {
 *   for (const entity of tadpoles) {
 *     if (!(entity instanceof EntityHelpers.Tadpole)) continue;
 *     Chat.log(`${entity.getBucketItem().getItemId()} from bucket: ${entity.isFromBucket()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entities/Animals")
@SuppressWarnings("unused")
public class TadpoleEntityHelper extends FishEntityHelper<Tadpole> {

    /**
     * Wraps the supplied tadpole and retains its reference for this helper.
     *
     * @param base tadpole entity to wrap
     */
    public TadpoleEntityHelper(Tadpole base) {
        super(base);
    }

    /**
     * Returns the bucket item used to pick up this tadpole.
     *
     * @return the tadpole bucket stack
     */
    public ItemStackHelper getBucketItem() {
        return new ItemStackHelper(base.getBucketItemStack());
    }

    /**
     * Reports whether the tadpole's growth is locked by a golden dandelion. Age locking was
     * added in Minecraft 26.1; older versions return {@code false}.
     *
     * @return {@code true} if the tadpole will not grow up
     */
    public boolean isAgeLocked() {
        //? if >=26.1 {
        /*return base.isAgeLocked();
        *///?} else {
        return false;
        //?}
    }

}
