package com.jsmacrosce.jsmacros.client.api.helper.inventory;

//? if >=26.3 {
/*import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.classes.RegistryHelper;
import com.jsmacrosce.jsmacros.client.api.helper.NBTElementHelper;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.core.Direction;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/^*
 * Reads a rule for changing a block, such as waxing copper. Use {@link #getConfigNbt()} for
 * the full rule, including how Minecraft chooses the replacement block state.
 * <pre>
 * const transformer = Player.getPlayer()?.getMainHand().getComponents().getBlockTransformer();
 * if (transformer != null) {
 *   for (const rule of transformer.getTransforms()) Chat.log(rule.getConfigNbt());
 * }
 * </pre>
 *
 * @since 2.4.0
 ^/
@DocletCategory("Items/Enchantments")
public final class BlockTransformHelper extends BaseHelper<BlockTransformer.BlockTransformData> {
    BlockTransformHelper(BlockTransformer.BlockTransformData base) {
        super(base);
    }

    /^*
     * Gets a detached NBT copy of the rule in Minecraft's data pack format. A rule saved from
     * another server may refer to entries that cannot be resolved on the current connection.
     *
     * @return the encoded entry, or {@code null} if it cannot be encoded
     * @throws IllegalStateException if there is no connection to supply registry operations
     ^/
    @Nullable
    public NBTElementHelper<?> getConfigNbt() {
        return BlockTransformer.BlockTransformData.CODEC.encodeStart(RegistryHelper.getNbtOps(), base)
                .result().map(Tag::copy).map(NBTElementHelper::wrap).orElse(null);
    }

    /^*
     * Gets the configured transform sound.
     *
     * @return the sound id, or {@code null} when this entry has no sound
     ^/
    @Nullable
    public String getSoundId() {
        //? if >=26.4 {
        /^var sound = base.sound().orElse(null);
        ^///?} else {
        var sound = base.sound();
        //?}
        return sound == null ? null : sound.unwrapKey()
                .map(key -> key.identifier().toString())
                .orElseGet(() -> sound.value().location().toString());
    }

    /^*
     * Gets the transform type name.
     *
     * @return the serialized transform type, such as {@code "single_block"}
     ^/
    public String getTransformType() {
        return base.transformType().getSerializedName();
    }

    /^*
     * Gets the particle effect name.
     *
     * @return the effect name, such as {@code "wax_on"} or {@code "none"}
     ^/
    public String getParticleEffect() {
        return base.particle().getSerializedName();
    }

    /^*
     * Gets the faces excluded from this transform.
     *
     * @return the disallowed face names in configured order
     ^/
    public List<String> getDisallowedFaces() {
        return base.disallowedFaces().stream().map(Direction::getSerializedName).toList();
    }

    /^*
     * Gets the loot table configured on this entry.
     *
     * @return the loot table id, or {@code null} when none is configured
     ^/
    @Nullable
    public String getLootTableId() {
        return base.loot().map(key -> key.identifier().toString()).orElse(null);
    }

    /^*
     * Gets the strategy that decides where dropped resources appear.
     *
     * @return the serialized drop strategy, such as {@code "clicked_face"}
     ^/
    public String getDropStrategy() {
        return base.dropStrategy().getSerializedName();
    }

    /^*
     * Checks whether the replacement state uses neighboring block shapes when it is placed.
     *
     * @return whether the replacement state adjusts to its neighbors
     ^/
    public boolean updatesShapeFromNeighbors() {
        return base.updateFromNeighbors();
    }

    /^*
     * Checks whether applying the rule uses up one item from a stackable item stack.
     *
     * @return whether the rule consumes one stackable item on use
     ^/
    public boolean consumesStackableItemOnUse() {
        return base.consumeOnUse();
    }

    /^*
     * Gets the durability cost of applying this rule with a non-stackable item.
     *
     * @return the damage per use
     ^/
    public int getItemDamagePerUse() {
        return base.itemDamagePerUse();
    }
}
*///?}
