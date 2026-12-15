package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.vehicle;

import net.minecraft.world.entity.Entity;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.EntityHelper;
import org.jetbrains.annotations.Nullable;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.vehicle.minecart.MinecartSpawner;
*///?} else {
import net.minecraft.world.entity.vehicle.MinecartSpawner;
//?}

/**
 * A spawner minecart. The client keeps the entity currently being displayed, which is enough to
 * identify the spawner's mob without waiting for it to spawn.
 * <pre>
 * const carts = World.getEntities(32, "spawner_minecart");
 * if (carts !== null) {
 *   for (const entity of carts) {
 *     if (!(entity instanceof EntityHelpers.SpawnerMinecart)) continue;
 *     const display = entity.getDisplayEntity();
 *     if (display !== null) Chat.log(`spawner showing ${display.getType()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Entities/Vehicles")
@SuppressWarnings("unused")
public class SpawnerMinecartEntityHelper extends AbstractMinecartEntityHelper<MinecartSpawner> {

    /**
     * Wraps the supplied spawner minecart and retains its reference for this helper.
     *
     * @param base the spawner minecart to wrap
     */
    public SpawnerMinecartEntityHelper(MinecartSpawner base) {
        super(base);
    }

    /**
     * Returns the entity the spawner is currently displaying. The display entity is not part of
     * the world; it exists so the client can render the spinning mob. It can be {@code null}
     * before spawn data has reached the client.
     *
     * @return the display entity, or {@code null} when none is available
     */
    @Nullable
    public EntityHelper<?> getDisplayEntity() {
        Entity display = base.getSpawner().getOrCreateDisplayEntity(base.level(), base.blockPosition());
        return display == null ? null : EntityHelper.create(display);
    }

}
