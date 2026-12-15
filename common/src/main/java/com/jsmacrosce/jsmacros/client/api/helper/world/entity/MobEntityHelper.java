package com.jsmacrosce.jsmacros.client.api.helper.world.entity;

import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;

/**
  * Wraps a Minecraft mob and exposes its mob-specific state.
 * <p>
 * <pre>
 * const mobs = World.getEntities("zombie", "skeleton", "creeper");
 * if (mobs !== null) {
 *   for (const entity of mobs) {
 *     if (!(entity instanceof EntityHelpers.Mob)) continue;
 *     if (entity.isAiDisabled()) {
 *       Chat.log(`a ${entity.getType()} near ${entity.getPos()} has no AI and is not going anywhere`);
 *     }
 *   }
 * }
 * </pre>
 *
 * @param <T> the Minecraft mob type wrapped by this helper
 * @author Etheradon
 * @since 1.8.4
 */
@DocletCategory("Entities/Base Types")
@SuppressWarnings("unused")
public class MobEntityHelper<T extends Mob> extends LivingEntityHelper<T> {

    /**
     * Wraps the supplied mob and retains its reference for this helper.
     *
     * @param base mob to wrap
     */
    public MobEntityHelper(T base) {
        super(base);
    }

    /**
     * Returns whether the mob's aggressive-state flag is set.
     *
     * @return {@code true} if the entity's aggressive flag is set, {@code false}
     * otherwise.
     * @since 1.8.4
     */
    public boolean isAttacking() {
        return base.isAggressive();
    }

    /**
     * Returns whether the mob's no-AI flag is set.
     *
     * @return {@code true} if the entity's AI is disabled, {@code false} otherwise.
     * @since 1.8.4
     */
    public boolean isAiDisabled() {
        return base.isNoAi();
    }

    /**
     * Returns the item in the mob's body-armor slot. Not every mob accepts body armor; this
     * returns an empty stack when the slot is empty or unused.
     *
     * @return the body-armor stack
     * @since 2.4.0
     */
    public ItemStackHelper getBodyArmor() {
        return new ItemStackHelper(base.getBodyArmorItem());
    }

    /**
     * Reports whether the mob has usable body armor equipped, such as wolf armor or
     * nautilus armor.
     *
     * @return {@code true} if body armor is equipped and valid for this mob
     * @since 2.4.0
     */
    public boolean isWearingBodyArmor() {
        return base.isWearingBodyArmor();
    }

    /**
     * Reports whether the mob is attached to a leash.
     *
     * @return {@code true} if the mob is leashed
     * @since 2.4.0
     */
    public boolean isLeashed() {
        return base.isLeashed();
    }

    /**
     * Returns the entity holding this mob's leash, which can be a player or a leash knot.
     *
     * @return the leash holder, or {@code null} when the mob is not leashed
     * @since 2.4.0
     */
    @Nullable
    public EntityHelper<?> getLeashHolder() {
        var holder = base.getLeashHolder();
        return holder == null ? null : EntityHelper.create(holder);
    }

}
