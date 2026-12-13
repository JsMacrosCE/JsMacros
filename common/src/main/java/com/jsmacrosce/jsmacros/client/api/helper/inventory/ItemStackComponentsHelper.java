package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.NBTElementHelper;
import com.mojang.serialization.DynamicOps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.BundleContents;
//? if >=26.3 {
/*import net.minecraft.world.item.component.BrewingFuel;
import net.minecraft.world.item.component.CookingFuel;
*///? }
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.level.saveddata.maps.MapId;
import org.jetbrains.annotations.Nullable;
//? if >=26.1 {
/*import com.jsmacrosce.jsmacros.client.api.helper.DyeColorHelper;
*///? }

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Reads the current components of an item stack. Typed getters and ID lookup include the item's
 * defaults, with any changes or removals made to this stack. Use {@link #getIds()} and
 * {@link #get(String)} to read components that have no typed getter, and
 * {@link ItemHelper#getStackWithNbt(String)} to build a new stack from the same component syntax.
 * Use {@link #getChanges()} to read only the saved changes. This view follows the stack passed to
 * it; it does not follow a slot when the slot gets a different stack.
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
     * Gets the song a music disc can play in a jukebox. The component is present on music discs
     * and other items a jukebox accepts; it is not the song currently playing at any block.
     * Before Minecraft 26.1, a song stored only as a registry key needs a connection to resolve.
     *
     * @return the playable song, or {@code null} if the component is absent or a keyed song
     *         cannot be resolved without a connection
     * @since 2.4.0
     */
    @Nullable
    public JukeboxSongHelper getJukeboxPlayable() {
        JukeboxPlayable playable = stack.get(DataComponents.JUKEBOX_PLAYABLE);
        if (playable == null) {
            return null;
        }
        //? if >=26.1 {
        /*return new JukeboxSongHelper(playable.song());
        *///?} else {
        var song = playable.song();
        var direct = song.contents().left();
        if (direct.isPresent()) {
            return new JukeboxSongHelper(direct.get());
        }
        var key = song.contents().right().orElse(null);
        if (key == null) {
            return null;
        }
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) {
            return null;
        }
        return connection.registryAccess().lookupOrThrow(Registries.JUKEBOX_SONG)
                .get(key)
                .map(JukeboxSongHelper::new)
                .orElse(null);
        //?}
    }

    /**
     * Reads the nutrition of this stack, including any changes to the item's defaults.
     *
     * @return the food properties, or {@code null} if the component is absent
     */
    @Nullable
    public FoodComponentHelper getFood() {
        FoodProperties food = stack.get(DataComponents.FOOD);
        return food == null ? null : new FoodComponentHelper(food);
    }

    /**
     * Reads how this stack is consumed, including its use duration, animation, and configured effects.
     *
     * @return the consumable component, or {@code null} if it is absent
     */
    @Nullable
    public ConsumableComponentHelper getConsumable() {
        Consumable consumable = stack.get(DataComponents.CONSUMABLE);
        return consumable == null ? null : new ConsumableComponentHelper(consumable);
    }

    /**
     * Reads the configured remainder after item use, such as the glass bottle left by a potion.
     *
     * @return a copy of the remainder stack, or {@code null} if the component is absent
     */
    @Nullable
    public ItemStackHelper getUseRemainder() {
        UseRemainder remainder = stack.get(DataComponents.USE_REMAINDER);
        if (remainder == null) {
            return null;
        }
        //? if >=26.1 {
        /*return new ItemStackHelper(remainder.convertInto().create());
        *///? } else {
        return new ItemStackHelper(remainder.convertInto().copy());
        //? }
    }

    /**
     * Reads a signed book's metadata and formatted pages.
     *
     * @return the written book contents, or {@code null} if the component is absent
     */
    @Nullable
    public WrittenBookContentsHelper getWrittenBookContents() {
        WrittenBookContent book = stack.get(DataComponents.WRITTEN_BOOK_CONTENT);
        return book == null ? null : new WrittenBookContentsHelper(book);
    }

    /**
     * Reads the plain-text pages stored in a book and quill.
     *
     * @return the writable book contents, or {@code null} if the component is absent
     */
    @Nullable
    public WritableBookContentsHelper getWritableBookContents() {
        WritableBookContent book = stack.get(DataComponents.WRITABLE_BOOK_CONTENT);
        return book == null ? null : new WritableBookContentsHelper(book);
    }

    /**
     * Reads enchantments stored for transfer to another item, such as those in an enchanted book.
     * Use {@link ItemStackHelper#getEnchantments()} for enchantments applied to the stack itself.
     *
     * @return the stored enchantments with levels, or {@code null} if the component is absent
     */
    @Nullable
    public List<EnchantmentHelper> getStoredEnchantments() {
        ItemEnchantments enchantments = stack.get(DataComponents.STORED_ENCHANTMENTS);
        return enchantments == null ? null : EnchantmentHelper.wrapEnchantments(enchantments);
    }

    /**
     * Reads a firework rocket's flight duration and explosions.
     *
     * @return the rocket data, or {@code null} if the component is absent
     */
    @Nullable
    public FireworksHelper getFireworks() {
        Fireworks fireworks = stack.get(DataComponents.FIREWORKS);
        return fireworks == null ? null : new FireworksHelper(fireworks);
    }

    /**
     * Reads the explosion stored on a firework star.
     *
     * @return the explosion, or {@code null} if the component is absent
     */
    @Nullable
    public FireworkExplosionHelper getFireworkExplosion() {
        FireworkExplosion explosion = stack.get(DataComponents.FIREWORK_EXPLOSION);
        return explosion == null ? null : new FireworkExplosionHelper(explosion);
    }

    /**
     * Reads this stack's mining rules and durability cost per block.
     *
     * @return the tool component, or {@code null} if it is absent
     */
    @Nullable
    public ToolComponentHelper getTool() {
        Tool tool = stack.get(DataComponents.TOOL);
        return tool == null ? null : new ToolComponentHelper(tool);
    }

    /**
     * Lists the stack's configured attribute modifiers and the equipment slots they apply to.
     *
     * @return the modifier entries, or {@code null} if the component is absent
     */
    @Nullable
    public List<ItemAttributeModifierHelper> getAttributeModifiers() {
        ItemAttributeModifiers attributes = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        return attributes == null ? null : attributes.modifiers().stream().map(ItemAttributeModifierHelper::new).toList();
    }

    /**
     * Reads the cooldown the item is configured to start on use. For the player's current
     * cooldown progress, use {@link ItemStackHelper#getCooldownProgress()}.
     *
     * @return the cooldown settings, or {@code null} if the component is absent
     */
    @Nullable
    public UseCooldownHelper getUseCooldown() {
        UseCooldown cooldown = stack.get(DataComponents.USE_COOLDOWN);
        return cooldown == null ? null : new UseCooldownHelper(cooldown);
    }

    /**
     * Reads the dye color applied to a stack, for example dyed leather armor.
     *
     * @return the 24-bit RGB color, or {@code null} if the component is absent
     */
    @Nullable
    public Integer getDyedColor() {
        DyedItemColor color = stack.get(DataComponents.DYED_COLOR);
        return color == null ? null : color.rgb() & 0xFFFFFF;
    }

    /**
     * Reads custom model data that resource packs can use to change the item's appearance.
     *
     * @return the custom model data, or {@code null} if the component is absent
     */
    @Nullable
    public CustomModelDataHelper getCustomModelData() {
        CustomModelData modelData = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        return modelData == null ? null : new CustomModelDataHelper(modelData);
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

    /**
     * Reads the lodestone tracker stored on the stack, such as a compass linked to a lodestone.
     * A tracker can be present even after Minecraft has cleared its target.
     *
     * @return the tracker, or {@code null} if the component is absent
     */
    @Nullable
    public LodestoneTrackerHelper getLodestoneTracker() {
        LodestoneTracker tracker = stack.get(DataComponents.LODESTONE_TRACKER);
        return tracker == null ? null : new LodestoneTrackerHelper(tracker);
    }

    /**
     * Reads the numeric ID that identifies a filled map's saved data.
     *
     * @return the map ID, which can be zero, or {@code null} if the stack has no map ID
     */
    @Nullable
    public Integer getMapId() {
        MapId mapId = stack.get(DataComponents.MAP_ID);
        return mapId == null ? null : mapId.id();
    }

    //? if >=26.3 {
    /*
    /^*
     * Reads how this stack fuels a furnace, including any speed multiplier. Burn time and speed
     * can be fixed values or resolve through data-pack number providers.
     *
     * @return the fuel settings, or {@code null} if the component is absent
     ^/
    @Nullable
    public CookingFuelHelper getCookingFuel() {
    CookingFuel fuel = stack.get(DataComponents.COOKING_FUEL);
    return fuel == null ? null : new CookingFuelHelper(fuel);
    }

    /^*
     * Reads how this stack fuels a brewing stand, including any speed multiplier. Uses and speed
     * can be fixed values or resolve through data-pack number providers.
     *
     * @return the fuel settings, or {@code null} if the component is absent
     ^/
    @Nullable
    public BrewingFuelHelper getBrewingFuel() {
    BrewingFuel fuel = stack.get(DataComponents.BREWING_FUEL);
    return fuel == null ? null : new BrewingFuelHelper(fuel);
    }
    *///? }

    //? if >=1.21.10 {
    /*
    /^*
     * Gets the entity type and copied NBT from the {@code entity_data} component. The NBT does not
     * repeat the type's {@code id} key.
     *
     * @return the typed entity data, or {@code null} when the component is absent
     ^/
    @Nullable
    public TypedEntityDataHelper getEntityData() {
        var data = stack.get(DataComponents.ENTITY_DATA);
        if (data == null) {
            return null;
        }
        var type = BuiltInRegistries.ENTITY_TYPE.getKey(data.type());
        return new TypedEntityDataHelper(data, type == null ? null : type.toString());
    }

    /^*
     * Gets the block-entity type and copied NBT from the {@code block_entity_data} component. The
     * NBT does not repeat the type's {@code id} key.
     *
     * @return the typed block-entity data, or {@code null} when the component is absent
     ^/
    @Nullable
    public TypedEntityDataHelper getBlockEntityData() {
        var data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null) {
            return null;
        }
        var type = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(data.type());
        return new TypedEntityDataHelper(data, type == null ? null : type.toString());
    }
    *///?}

    //? if >=26.1 {
    /*
    /^*
     * Gets the separate {@code dye} component as a dye color. Unlike {@link #getDyedColor()}, this
     * stores a dye id instead of an RGB value.
     *
     * @return the dye color, or {@code null} when the component is absent
     ^/
    @Nullable
    public DyeColorHelper getDye() {
        var color = stack.get(DataComponents.DYE);
        return color == null ? null : new DyeColorHelper(color);
    }
    *///?}

    /**
     * Gets the stack's tooltip display settings.
     *
     * @return the tooltip display, or {@code null} when the component is absent
     */
    @Nullable
    public TooltipDisplayHelper getTooltipDisplay() {
        var display = stack.get(DataComponents.TOOLTIP_DISPLAY);
        return display == null ? null : new TooltipDisplayHelper(display);
    }

    //? if >=26.3 {
    /*
    /^*
     * Gets the block transformer held by this stack. This describes the configuration without
     * running it.
     *
     * @return the block transformer, or {@code null} when the component is absent
     ^/
    @Nullable
    public BlockTransformerHelper getBlockTransformer() {
        var transformer = stack.get(DataComponents.BLOCK_TRANSFORMER);
        return transformer == null ? null : new BlockTransformerHelper(transformer);
    }
    *///?}

    //? if >=26.4 {
    /*
    /^*
     * Gets the ordered dispenser behavior list held by this stack. This describes the steps without
     * running them.
     *
     * @return the dispenser behavior list, or {@code null} when the component is absent
     ^/
    @Nullable
    public DispenseBehaviorListHelper getDispenseBehavior() {
        var behaviors = stack.get(DataComponents.DISPENSE_BEHAVIOR);
        return behaviors == null ? null : new DispenseBehaviorListHelper(behaviors);
    }
    *///?}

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
