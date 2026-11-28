package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.NBTElementHelper;
import com.mojang.serialization.DynamicOps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Reads the current components of an item stack. Typed getters and ID lookup include the item's
 * defaults, with any changes or removals made to this stack. Use {@link #getChanges()} to read
 * only the saved changes. This view follows the stack passed to it; it does not follow a slot
 * when the slot gets a different stack.
 * <pre>
 * const components = Player.getPlayer()?.getMainHand().getComponents();
 * if (components != null) {
 *   const maxDamage = components.getMaxDamage();
 *   if (maxDamage !== null) Chat.log(`Maximum damage: ${maxDamage}`);
 *   const effects = components.getPotionContents()?.getEffects();
 *   if (effects != null) {
 *     for (const effect of effects) Chat.log(effect.getId());
 *   }
 * }
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Enchantments")
public final class ItemStackComponentsHelper {
    private final ItemStack stack;

    ItemStackComponentsHelper(ItemStack stack) {
        this.stack = stack;
    }

    /**
     * Lists the components present on this stack.
     *
     * @return registered component IDs in sorted order
     */
    public List<String> getIds() {
        return stack.getComponents().keySet().stream()
                .map(BuiltInRegistries.DATA_COMPONENT_TYPE::getKey)
                .filter(Objects::nonNull)
                .map(ResourceLocation::toString)
                .sorted()
                .toList();
    }

    /**
     * Checks whether a component is present, even if it does not have an NBT representation.
     *
     * @param id component ID; the {@code minecraft:} namespace can be omitted
     * @return whether the component is present; false for unknown or invalid IDs
     */
    public boolean has(String id) {
        DataComponentType<?> type = findComponentType(id);
        return type != null && stack.has(type);
    }

    /**
     * Reads one component as a detached NBT tag. Prefer a typed getter when one is available.
     * Use {@link #has(String)} to distinguish a missing component from one that cannot be encoded.
     * Without a connection, only built-in registries are available for encoding.
     *
     * @param id component ID; the {@code minecraft:} namespace can be omitted
     * @return the encoded value, or {@code null} if absent, unknown, invalid, or not encodable
     */
    @Nullable
    public NBTElementHelper<?> get(String id) {
        DataComponentType<?> type = findComponentType(id);
        return type == null ? null : encodeComponent(type);
    }

    /**
     * Reads the stack's saved changes as a detached NBT compound. Added and replaced values use
     * their component IDs as keys. Removals have keys such as {@code "!minecraft:damage"}.
     * Components that Minecraft does not save are omitted.
     *
     * @return the saved changes, an empty compound when there are none, or {@code null} if a
     *         saved change cannot be encoded
     */
    @Nullable
    public NBTElementHelper.NBTCompoundHelper getChanges() {
        DataComponentPatch patch = stack.getComponentsPatch();
        if (patch.isEmpty()) {
            return NBTElementHelper.wrapCompound(new CompoundTag());
        }
        return DataComponentPatch.CODEC.encodeStart(encodingOps(), patch).result()
                .map(tag -> NBTElementHelper.wrapCompound(((CompoundTag) tag).copy()))
                .orElse(null);
    }

    /**
     * Reads the stack's maximum damage, including a value inherited from the item.
     *
     * @return maximum damage, or {@code null} if the component is absent
     */
    @Nullable
    public Integer getMaxDamage() {
        return stack.get(DataComponents.MAX_DAMAGE);
    }

    /**
     * Reads the damage component before Minecraft clamps it to the stack's maximum damage.
     *
     * @return damage taken, or {@code null} if the component is absent
     */
    @Nullable
    public Integer getDamage() {
        return stack.get(DataComponents.DAMAGE);
    }

    /**
     * Reads arbitrary NBT attached through the {@code minecraft:custom_data} component.
     *
     * @return a copy of the custom data, or {@code null} if the component is absent
     */
    @Nullable
    public NBTElementHelper.NBTCompoundHelper getCustomData() {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : NBTElementHelper.wrapCompound(data.copyTag());
    }

    /**
     * Reads the items, fullness, and selection of a bundle.
     *
     * @return the bundle contents, or {@code null} if the component is absent
     */
    @Nullable
    public BundleContentsHelper getBundleContents() {
        BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);
        return contents == null ? null : new BundleContentsHelper(contents);
    }

    /**
     * Reads items stored in a stack such as a shulker box. List indices are zero-based slots;
     * gaps appear as empty stacks, and trailing empty slots may be omitted.
     *
     * @return copies in slot order, or {@code null} if the component is absent
     */
    @Nullable
    public List<ItemStackHelper> getContainerContents() {
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents == null) {
            return null;
        }
        //? if >=26.3 {
        /*Stream<ItemStack> items = contents.itemCopies();
        *///? } else if >=26.1 {
        /*Stream<ItemStack> items = contents.allItemsCopyStream();
        *///? } else {
        Stream<ItemStack> items = contents.stream();
        //? }
        return items.map(ItemStackHelper::new).toList();
    }

    /**
     * Reads the potion data stored on a stack, such as a potion or tipped arrow.
     *
     * @return the potion contents, or {@code null} if the component is absent
     */
    @Nullable
    public PotionContentsHelper getPotionContents() {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents == null ? null : new PotionContentsHelper(contents);
    }

    /**
     * Reads the component that specifies how the stack can be equipped.
     *
     * @return the equippable component, or {@code null} if it is absent
     */
    @Nullable
    public EquippableComponentHelper getEquippable() {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable == null ? null : new EquippableComponentHelper(equippable);
    }

    /**
     * Reads the material and pattern of the applied armor trim.
     *
     * @return the trim, or {@code null} if the stack is untrimmed
     */
    @Nullable
    public ArmorTrimHelper getArmorTrim() {
        ArmorTrim trim = stack.get(DataComponents.TRIM);
        return trim == null ? null : new ArmorTrimHelper(trim);
    }

    @Nullable
    private static DataComponentType<?> findComponentType(String id) {
        ResourceLocation identifier = ResourceLocation.tryParse(id);
        return identifier == null ? null : BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(identifier);
    }

    @Nullable
    private <T> NBTElementHelper<?> encodeComponent(DataComponentType<T> type) {
        T value = stack.get(type);
        var codec = type.codec();
        if (value == null || codec == null) {
            return null;
        }
        return codec.encodeStart(encodingOps(), value).result().map(Tag::copy).map(NBTElementHelper::wrap).orElse(null);
    }

    private static DynamicOps<Tag> encodingOps() {
        Minecraft client = Minecraft.getInstance();
        ClientPacketListener connection = client == null ? null : client.getConnection();
        RegistryAccess registries = connection == null
                ? RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY)
                : connection.registryAccess();
        return RegistryOps.create(NbtOps.INSTANCE, registries);
    }
}
