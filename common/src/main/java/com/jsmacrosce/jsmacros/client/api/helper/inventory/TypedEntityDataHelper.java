package com.jsmacrosce.jsmacros.client.api.helper.inventory;

//? if >=1.21.10 {
/*import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.NBTElementHelper;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.world.item.component.TypedEntityData;
import org.jetbrains.annotations.Nullable;

/^*
 * Reads typed entity or block-entity data from an item component. The type id and NBT are
 * separate; the NBT does not repeat the type's {@code id} key.
 * <pre>
 * const data = Player.getPlayer()?.getMainHand().getComponents().getEntityData();
 * if (data != null) Chat.log(`${data.getTypeId()}: ${data.getNbt()}`);
 * </pre>
 *
 * @since 2.4.0
 ^/
@DocletCategory("Items/Contents and Data")
public final class TypedEntityDataHelper extends BaseHelper<TypedEntityData<?>> {
    @Nullable
    private final String typeId;

    TypedEntityDataHelper(TypedEntityData<?> base, @Nullable String typeId) {
        super(base);
        this.typeId = typeId;
    }

    /^*
     * Gets the entity or block-entity type id.
     *
     * @return the type id, or {@code null} when the type is not in its built-in registry
     ^/
    @Nullable
    public String getTypeId() {
        return typeId;
    }

    /^*
     * Gets a copy of the stored NBT without the type's {@code id} key.
     *
     * @return a copy of the data
     ^/
    public NBTElementHelper.NBTCompoundHelper getNbt() {
        return NBTElementHelper.wrapCompound(base.copyTagWithoutId());
    }
}
*///?}
