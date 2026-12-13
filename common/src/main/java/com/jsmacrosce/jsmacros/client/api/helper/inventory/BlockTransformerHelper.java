package com.jsmacrosce.jsmacros.client.api.helper.inventory;

//? if >=26.3 {
/*import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.doclet.DocletReplaceReturn;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/^*
 * Reads a block transformer and its ordered transform entries. Read a transformer from an item's
 * block-transformer component or from the registry; this helper only describes the configuration,
 * so it never changes a block.
 * <pre>
 * const transformer = Client.getRegistryManager().getBlockTransformer("minecraft:axe");
 * if (transformer != null) {
 *   for (const entry of transformer.getTransforms()) Chat.log(entry.getTransformType());
 * }
 * </pre>
 *
 * @since 2.4.0
 ^/
@DocletCategory("Items/Enchantments")
public final class BlockTransformerHelper extends BaseHelper<Holder<BlockTransformer>> {
    /^* Wraps a holder.
     * @param base the holder to wrap
     ^/
    @DocletIgnore
    public BlockTransformerHelper(Holder<BlockTransformer> base) {
        super(base);
    }

    /^*
     * Checks whether the transformer is stored inline rather than named in the registry.
     *
     * @return {@code true} when the transformer has no registry id
     ^/
    public boolean isInline() {
        return base.unwrapKey().isEmpty();
    }

    /^*
     * Gets the registry id of a named transformer.
     *
     * @return the registry id, or {@code null} when the transformer is inline
     ^/
    @Nullable
    @DocletReplaceReturn("BlockTransformerId | null")
    public String getId() {
        return base.unwrapKey().map(key -> key.identifier().toString()).orElse(null);
    }

    /^*
     * Gets the transform entries in Minecraft's check order.
     *
     * @return the ordered transform entries
     ^/
    public List<BlockTransformHelper> getTransforms() {
        return base.value().transforms().stream().map(BlockTransformHelper::new).toList();
    }
}
*///?}
