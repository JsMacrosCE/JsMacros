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
 * Reads one block-transform entry. Use {@link #getData()} for the complete codec form, including
 * the resulting block-state provider, or the typed getters below for common fields. The entry is
 * descriptive only; it is not executed.
 *
 * @since 2.4.0
 ^/
@DocletCategory("Items/Enchantments")
public final class BlockTransformHelper extends BaseHelper<BlockTransformer.BlockTransformData> {
    BlockTransformHelper(BlockTransformer.BlockTransformData base) {
        super(base);
    }

    /^*
     * Encodes this entry with its codec. Encoding uses the current connection's registry
     * operations, so a connection is required and retained holders from another connection may not
     * encode. The returned compound is a detached copy; changing it does not change this entry.
     *
     * @return the encoded entry, or {@code null} if it cannot be encoded
     * @throws IllegalStateException if there is no connection to supply registry operations
     ^/
    @Nullable
    public NBTElementHelper<?> getData() {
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
     * @return the serialized particle name, such as {@code "wax_on"} or {@code "none"}
     ^/
    public String getParticle() {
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
     * Checks whether neighboring blocks receive an update after the transform.
     *
     * @return whether neighbor updates are requested
     ^/
    public boolean isUpdateFromNeighbors() {
        return base.updateFromNeighbors();
    }

    /^*
     * Checks whether using the item consumes the transform.
     *
     * @return whether the item is consumed on use
     ^/
    public boolean isConsumeOnUse() {
        return base.consumeOnUse();
    }

    /^*
     * Gets how much damage the item takes for each use.
     *
     * @return the damage per use
     ^/
    public int getItemDamagePerUse() {
        return base.itemDamagePerUse();
    }
}
*///?}
