package com.jsmacrosce.jsmacros.client.api.helper.world;

import com.jsmacrosce.doclet.DocletCategory;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import com.jsmacrosce.doclet.DocletReplaceParams;
import com.jsmacrosce.doclet.DocletReplaceReturn;
import com.jsmacrosce.jsmacros.client.api.classes.RegistryHelper;
import com.jsmacrosce.jsmacros.client.api.helper.TextHelper;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Describes a block type independently of any world position; {@link BlockStateHelper} represents
 * one of that block's variants.
 * <pre>
 * const block = Client.getRegistryManager().getBlock("stone");
 * Chat.log(`${block.getId()} is called ${block.getName()}`);
 *
 * // inspect its default state and all defined variants
 * Chat.log(`default state has ${block.getDefaultState().getId()}`);
 * Chat.log(`and ${block.getStates().size()} states in total`);
 *
 * // the item that places it
 * const stack = block.getDefaultItemStack();
 * Chat.log(`${stack.getItemId()} holds up to ${stack.getMaxCount()}`);
 * </pre>
 *
 * @author Etheradon
 * @since 1.6.5
 */
@SuppressWarnings("unused")
@DocletCategory("World/Blocks and Block States")
public class BlockHelper extends BaseHelper<Block> {

    /** Wraps the supplied block type.
     * @param base raw block type to wrap
     */
    public BlockHelper(Block base) {
        super(base);
    }

    /**
     * Returns the block's registered default state.
     * <pre>
     * // the plain form of a block that comes in variants
     * const stairs = Client.getRegistryManager().getBlock("oak_stairs");
     * const plain = stairs.getDefaultState();
     * for (const [name, value] of plain.toMap()) {
     *   Chat.log(`${name} is ${value}`);
     * }
     *
     * // and the same block, a named variant instead
     * const turned = Client.getRegistryManager().getBlockState("oak_stairs", "[facing=east]");
     * Chat.log(`${plain.toMap().facing} versus ${turned.toMap().facing}`);
     * </pre>
     *
     * @return the default state of the block.
     * @since 1.6.5
     */
    public BlockStateHelper getDefaultState() {
        return new BlockStateHelper(base.defaultBlockState());
    }

    /**
     * Returns the default stack for the item's form of this block. Blocks without a dedicated item
     * use the item returned by Minecraft's block-to-item mapping.
     * <pre>
     * // the item that places a block, as a stack of one
     * const block = Client.getRegistryManager().getBlock("oak_stairs");
     * const stack = block.getDefaultItemStack();
     * Chat.log(`${stack.getItemId()} x ${stack.getCount()}`);
     *
     * // a stack of sixty-four of it, ready to place
     * const many = stack.copy().getCreative().setCount(64);
     * Chat.log(`${many.getCount()} of ${many.getItemId()}`);
     * </pre>
     *
     * @return the default item stack of the block.
     * @since 1.6.5
     */
    public ItemStackHelper getDefaultItemStack() {
        return new ItemStackHelper(base.asItem().getDefaultInstance());
    }

    /**
     * Checks whether a mob can spawn inside the block's default state, which requires it to be
     * non-solid and non-liquid.
     *
     * @return whether a mob can spawn inside the block
     * @since 1.6.5
     */
    public boolean canMobSpawnInside() {
        return base.isPossibleToRespawnInThis(base.defaultBlockState());
    }

    /**
     * Checks whether the block has a dynamic shape, such as bamboo or scaffolding.
     *
     * @return whether the block has a dynamic shape
     * @since 1.6.5
     */
    public boolean hasDynamicBounds() {
        return base.hasDynamicShape();
    }

    /**
     * Gets the block's explosion resistance. Higher values resist more; obsidian is {@code 1200}
     * and bedrock is {@code 3,600,000}.
     *
     * @return the explosion resistance
     * @since 1.6.5
     */
    public float getBlastResistance() {
        return base.getExplosionResistance();
    }

    /**
     * Gets the factor applied to an entity's jump velocity when this block is below it. Most
     * blocks use {@code 1.0}; honey blocks use {@code 0.5}.
     *
     * @return the jump velocity factor
     * @since 1.6.5
     */
    public float getJumpVelocityMultiplier() {
        return base.getJumpFactor();
    }

    /**
     * Gets the block's friction. Most blocks use {@code 0.6}; ice uses {@code 0.98}.
     *
     * @return the friction value
     * @since 1.6.5
     */
    public float getSlipperiness() {
        return base.getFriction();
    }

    /**
     * Returns the block's default destroy-time value, independent of block state. An unbreakable
     * block uses {@code -1}; {@link BlockStateHelper#getHardness()} reports state-specific hardness.
     * @return the default destroy-time value.
     * @since 1.6.5
     */
    public float getHardness() {
        return base.defaultDestroyTime();
    }

    /**
     * Gets the factor applied to an entity's movement speed on this block. Most blocks use
     * {@code 1.0}; soul sand and honey blocks use {@code 0.4}.
     *
     * @return the speed factor
     * @since 1.6.5
     */
    public float getVelocityMultiplier() {
        return base.getSpeedFactor();
    }

    /**
     * Returns the identifiers of the tags assigned to this block, as full ids.
     *
     * @return the full identifiers of the block's tags.
     * @since 1.6.5
     */
    @DocletReplaceReturn("JavaList<BlockTag>")
    public List<String> getTags() {
        return base.builtInRegistryHolder().tags().map(t -> t.location().toString()).collect(Collectors.toList());
    }

    /**
     * Returns whether this block belongs to the supplied block tag. Tag membership is
     * data-driven and can differ between loaded datapacks. Unknown tags and tags from other
     * registries return {@code false}.
     *
     * @param tag the block tag id, optionally prefixed with {@code #} or missing its namespace
     * @return {@code true} if this block is in the tag
     * @since 2.1.0
     */
    @DocletReplaceParams("tag: TagArgument<BlockTag>")
    public boolean hasTag(String tag) {
        String id = tag.startsWith("#") ? tag.substring(1) : tag;
        return base.builtInRegistryHolder().is(TagKey.create(Registries.BLOCK, RegistryHelper.parseIdentifier(id)));
    }

    /**
     * Returns every possible state defined for this block.
     *
     * @return all possible block states of the block.
     * @since 1.6.5
     */
    public List<BlockStateHelper> getStates() {
        return base.getStateDefinition().getPossibleStates().stream().map(BlockStateHelper::new).collect(Collectors.toList());
    }

    /**
     * Returns the block's full registry identifier, such as {@code minecraft:stone}.
     *
     * @return the identifier of the block.
     * @since 1.6.5
     */
    @DocletReplaceReturn("BlockId")
    public String getId() {
        return BuiltInRegistries.BLOCK.getKey(base).toString();
    }

    /**
     * Returns the block's display name as text.
     *
     * @return the name of the block.
     * @since 1.8.4
     */
    public TextHelper getName() {
        return TextHelper.wrap(base.getName());
    }

    /** Returns a diagnostic representation containing this block type's identifier.
     * @return diagnostic representation of the wrapped block type
     */
    @Override
    public String toString() {
        return String.format("BlockHelper:{\"id\": \"%s\"}", getId());
    }

}
