package com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.mob;

import net.minecraft.world.entity.Mob;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.MobEntityHelper;

import java.util.List;

//? if >=26.2 {
/*import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.SulfurCubeArchetype;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
*///?}

/**
 * Reads a sulfur cube's size, absorbed block, priming state and matching archetypes. Sulfur
 * cubes absorb certain blocks into their body, which changes their movement, contact effects
 * and explosion behaviour.
 * <pre>
 * const cubes = World.getEntities(32, "sulfur_cube");
 * if (cubes !== null) {
 *   for (const entity of cubes) {
 *     if (!(entity instanceof EntityHelpers.SulfurCube)) continue;
 *     if (entity.hasAbsorbedItem()) {
 *       Chat.log(`size ${entity.getSize()} carrying ${entity.getAbsorbedItem().getItemId()}`);
 *     }
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
//? if >=26.2 {
/*@DocletCategory("Entity Helpers")
*///?} else {
@DocletIgnore
//?}
@SuppressWarnings("unused")
public class SulfurCubeEntityHelper extends MobEntityHelper<Mob> {

    /**
     * Wraps the supplied sulfur cube and retains its reference for this helper.
     *
     * @param base sulfur cube entity to wrap
     */
    public SulfurCubeEntityHelper(Mob base) {
        super(base);
    }

    /**
     * Returns the sulfur cube's size. Larger cubes are slower and deal more contact damage.
     *
     * @return the size, or zero on versions without sulfur cubes
     */
    public int getSize() {
        //? if >=26.2 {
        /*return ((AbstractCubeMob) base).getSize();
        *///?} else {
        return 0;
        //?}
    }

    /**
     * Reports whether the sulfur cube is at its smallest size.
     *
     * @return {@code true} if the cube is tiny
     */
    public boolean isSmall() {
        //? if >=26.2 {
        /*return ((AbstractCubeMob) base).isTiny();
        *///?} else {
        return false;
        //?}
    }

    /**
     * Returns the block item absorbed into the sulfur cube's body.
     *
     * @return the absorbed item, or an empty stack when nothing is absorbed
     */
    public ItemStackHelper getAbsorbedItem() {
        return new ItemStackHelper(base.getBodyArmorItem());
    }

    /**
     * Reports whether the sulfur cube has absorbed a block.
     *
     * @return {@code true} if a body item is present
     */
    public boolean hasAbsorbedItem() {
        //? if >=26.2 {
        /*return ((SulfurCube) base).hasBodyItem();
        *///?} else {
        return false;
        //?}
    }

    /**
     * Reports whether the sulfur cube is primed to explode.
     *
     * @return {@code true} while the fuse is lit
     */
    public boolean isPrimed() {
        //? if >=26.2 {
        /*return ((SulfurCube) base).isPrimed();
        *///?} else {
        return false;
        //?}
    }

    /**
     * Returns the remaining fuse time. The value is only meaningful while {@code isPrimed()}
     * is true.
     *
     * @return the remaining fuse in ticks, or a negative value when not primed
     */
    public int getFuse() {
        //? if >=26.2 {
        /*return ((SulfurCube) base).getFuse();
        *///?} else {
        return 0;
        //?}
    }

    /**
     * Reports whether the sulfur cube was released from a bucket.
     *
     * @return {@code true} if the cube came from a bucket
     */
    public boolean isFromBucket() {
        //? if >=26.2 {
        /*return ((SulfurCube) base).fromBucket();
        *///?} else {
        return false;
        //?}
    }

    /**
     * Reports whether the sulfur cube can currently explode.
     *
     * @return {@code true} if an explosion is allowed
     */
    public boolean canExplode() {
        //? if >=26.2 {
        /*return ((SulfurCube) base).canExplode();
        *///?} else {
        return false;
        //?}
    }

    /**
     * Returns every archetype that matches the supplied item stack. Minecraft can match more
     * than one archetype for the same item.
     *
     * @param stack the item stack to test, normally an absorbed block
     * @return the matching archetypes, or an empty list on versions without sulfur cubes
     */
    public List<SulfurCubeArchetypeHelper> getMatchingArchetypes(ItemStackHelper stack) {
        //? if >=26.2 {
        /*Registry<SulfurCubeArchetype> registry = base.level().registryAccess()
                .lookupOrThrow(Registries.SULFUR_CUBE_ARCHETYPE);
        return ((SulfurCube) base).matchingArchetypes(stack.getRaw()).stream()
                .map(archetype -> new SulfurCubeArchetypeHelper(
                        archetype, registry.getResourceKey(archetype).orElse(null)))
                .toList();
        *///?} else {
        return List.of();
        //?}
    }

    /**
     * Reports whether the sulfur cube can be picked up with the supplied bucket stack.
     *
     * @param bucket the bucket stack to test
     * @return {@code true} if the stack can pick up this cube
     */
    public boolean canBePickedUpWithBucket(ItemStackHelper bucket) {
        //? if >=26.2 {
        /*return ((SulfurCube) base).canBePickedUpWithBucket(bucket.getRaw());
        *///?} else {
        return false;
        //?}
    }

}
