package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.projectile;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.EntityHelper;

/**
 * Common queries for a projectile, including the entity that fired it. Projectiles with more
 * specific behavior use the corresponding helper, which also provides these methods.
 * <pre>
 * const arrows = World.getEntities(32, "arrow");
 * if (arrows !== null) {
 *   for (const arrow of arrows) {
 *     if (!(arrow instanceof EntityHelpers.Projectile)) continue;
 *     const owner = arrow.getOwner();
 *     if (owner !== null) Chat.log(`shot by ${owner.getType()}`);
 *   }
 * }
 * </pre>
 *
 * @param <T> the projectile type wrapped by this helper
 * @since 2.4.0
 */
@DocletCategory("Entities/Projectiles")
@SuppressWarnings("unused")
public class ProjectileEntityHelper<T extends Projectile> extends EntityHelper<T> {

    /**
     * Wraps the supplied projectile and retains its reference for this helper.
     *
     * @param base the projectile to wrap
     */
    public ProjectileEntityHelper(T base) {
        super(base);
    }

    /**
     * Returns the entity that fired this projectile. The owner can be absent for projectiles
     * created by the world or after the owner has left the world.
     *
     * @return the owner, or {@code null} if there is no owner
     */
    @Nullable
    public EntityHelper<?> getOwner() {
        Entity owner = base.getOwner();
        return owner == null ? null : EntityHelper.create(owner);
    }

}
