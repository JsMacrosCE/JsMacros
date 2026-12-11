package com.jsmacrosce;

//? if >=26.1 {
/*import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.BlockStateHelper;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
//? if >=26.3 {
// import net.minecraft.resources.ResourceKey;
//?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.network.Filterable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.BundleContents;
//? if >=26.3 {
// import net.minecraft.world.item.component.BrewingFuel;
// import net.minecraft.world.item.component.CookingFuel;
// import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
// import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
//?}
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
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.PlaySoundConsumeEffect;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.maps.MapId;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class ItemStackComponentsTest {
    private static int checks;

    public static void main(String[] args) {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        BuiltInRegistries.ITEM.listElements().forEach(holder -> {
            var defaults = DataComponentMap.builder().set(DataComponents.MAX_STACK_SIZE, 64);
            if (holder.value() == Items.DIAMOND_HELMET) {
                defaults.set(DataComponents.MAX_DAMAGE, 363)
                        .set(DataComponents.DAMAGE, 0)
                        .set(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).build());
            }
            holder.bindComponents(defaults.build());
        });

        checkEffectiveComponents();
        checkStoredItems();
        checkPotionContents();
        checkConsumption();
        checkBooks();
        checkEnchantments();
        checkFireworks();
        checkToolAndCooldown();
        checkAppearance();
        checkNavigationItems();
        //? if >=26.3 {
        // checkFuels();
        //?}
        System.out.println("ItemStackComponents: " + checks + " checks passed");
    }

    @SuppressWarnings("deprecation")
    private static void checkEffectiveComponents() {
        ItemStack helmet = new ItemStack(Items.DIAMOND_HELMET);
        ItemStackHelper stack = new ItemStackHelper(helmet);
        var components = stack.getComponents();
        check(components.getIds().equals(List.of("minecraft:damage", "minecraft:equippable",
                "minecraft:max_damage", "minecraft:max_stack_size")), "sorted default component IDs");
        check(components.getMaxDamage() == 363 && components.getDamage() == 0, "typed defaults");
        check(components.has("max_damage"), "unqualified ID");
        check(components.get("minecraft:max_damage").asNumberHelper().asInt() == 363, "encoded effective default");
        check(components.getChanges().getKeys().isEmpty(), "defaults are absent from the patch");
        check(stack.getNBT() == null, "legacy empty patch still returns null");
        check("head".equals(components.getEquippable().getSlot()), "default equipment slot");
        check(components.getArmorTrim() == null, "no trim");

        helmet.set(DataComponents.DAMAGE, 7);
        helmet.remove(DataComponents.EQUIPPABLE);
        check(components.getDamage() == 7, "existing view sees stack override");
        check(components.get("damage").asNumberHelper().asInt() == 7, "encoded override");
        check(!components.getIds().contains("minecraft:equippable"), "removed default absent from IDs");
        check(!components.has("equippable") && components.get("equippable") == null, "removed default is unavailable");
        check(components.getEquippable() == null, "removed equipment slot");
        check(components.getChanges().getKeys().equals(Set.of("minecraft:damage", "!minecraft:equippable")), "patch includes override and removal");
        check(!components.has("missing:test") && components.get("missing:test") == null, "unknown ID");
        check(!components.has("INVALID ID") && components.get("INVALID ID") == null, "invalid ID");
        check(new ItemStackHelper(ItemStack.EMPTY).getComponents().getIds().isEmpty(), "empty stack");

        helmet.remove(DataComponents.MAX_DAMAGE);
        check(components.getMaxDamage() == null && stack.getMaxDamage() == 0, "absent component and legacy damage behavior");
        CompoundTag customTag = new CompoundTag();
        customTag.putInt("test_value", 12);
        helmet.set(DataComponents.CUSTOM_DATA, CustomData.of(customTag));
        components.getCustomData().getRaw().putInt("test_value", 99);
        components.get("custom_data").asCompoundHelper().getRaw().putInt("test_value", 42);
        check(components.getCustomData().getRaw().getIntOr("test_value", 0) == 12, "typed and encoded tags are detached");
        components.getChanges().getRaw().remove("minecraft:custom_data");
        check(components.getChanges().getKeys().contains("minecraft:custom_data"), "encoded patch is detached");

        helmet.set(DataComponents.DAMAGE, -1);
        check(components.has("damage") && components.get("damage") == null, "invalid value is present but not encodable");
        check(components.getChanges() == null, "encoding failure is distinct from an empty patch");
    }

    private static void checkStoredItems() {
        ItemStack bundle = new ItemStack(Items.BUNDLE);
        bundle.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(List.of(
                ItemStackTemplate.fromNonEmptyStack(new ItemStack(Items.STONE, 16)),
                ItemStackTemplate.fromNonEmptyStack(new ItemStack(Items.DIRT, 16)))));
        var contents = new ItemStackHelper(bundle).getComponents().getBundleContents();
        check(contents.getFullness() == 0.5 && contents.getSelectedIndex() == -1, "bundle fullness and selection");
        var items = contents.getItems();
        check("minecraft:stone".equals(items.get(0).getItemId()) && "minecraft:dirt".equals(items.get(1).getItemId()), "bundle order");
        items.getFirst().getRaw().setCount(1);
        check(contents.getItems().getFirst().getCount() == 16, "bundle stack is copied");

        ItemStack shulker = new ItemStack(Items.SHULKER_BOX);
        var components = new ItemStackHelper(shulker).getComponents();
        check(components.getContainerContents() == null && components.getBundleContents() == null, "missing storage component");
        shulker.set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        check(components.getContainerContents().isEmpty(), "present but empty container");
        shulker.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(
                List.of(ItemStack.EMPTY, new ItemStack(Items.STONE, 3), ItemStack.EMPTY)));
        var slots = components.getContainerContents();
        check(slots.size() == 2 && slots.getFirst().isEmpty() && slots.get(1).getCount() == 3, "container slot gaps are preserved");
        slots.get(1).getRaw().setCount(1);
        check(components.getContainerContents().get(1).getCount() == 3, "container stack is copied");
    }

    private static void checkPotionContents() {
        ItemStack arrow = new ItemStack(Items.TIPPED_ARROW);
        MobEffectInstance customEffect = new MobEffectInstance(MobEffects.JUMP_BOOST, 12, 1);
        arrow.set(DataComponents.POTION_CONTENTS,
                new PotionContents(Optional.of(Potions.SWIFTNESS), Optional.of(0x123456), List.of(customEffect), Optional.empty()));
        var components = new ItemStackHelper(arrow).getComponents();
        var contents = components.getPotionContents();
        check("minecraft:swiftness".equals(contents.getPotionId()), "base potion ID on a tipped arrow");
        check(components.get("potion_contents").asCompoundHelper()
                .asString("potion").equals("minecraft:swiftness"), "built-in potion is encoded by ID without a connection");
        check(contents.getColor() == 0x123456, "custom potion color");
        var effects = contents.getEffects();
        check(effects.size() == 2 && "minecraft:speed".equals(effects.getFirst().getId())
                && effects.get(1).getStrength() == 1, "base and custom effect order");
        check(effects.get(1).getRaw() != customEffect && effects.get(1).getRaw().getDuration() == 12, "stored duration on a copied effect");
        arrow.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.WATER));
        check(components.getPotionContents().getEffects().isEmpty(), "present potion contents can have zero effects");
    }

    private static void checkConsumption() {
        ItemStack stack = new ItemStack(Items.POTION);
        var components = new ItemStackHelper(stack).getComponents();
        check(components.getConsumable() == null && components.getUseRemainder() == null, "missing use components");
        var effect = new MobEffectInstance(MobEffects.SPEED, 40);
        var removalTag = HolderSet.emptyNamed(BuiltInRegistries.MOB_EFFECT,
                TagKey.create(Registries.MOB_EFFECT, ResourceLocation.parse("test:removable")));
        stack.set(DataComponents.CONSUMABLE, Consumable.builder()
                .consumeSeconds(1.25f)
                .animation(ItemUseAnimation.DRINK)
                .sound(SoundEvents.GENERIC_DRINK)
                .hasConsumeParticles(false)
                .onConsume(new ClearAllStatusEffectsConsumeEffect())
                .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(effect), 0.25f))
                .onConsume(new RemoveStatusEffectsConsumeEffect(HolderSet.direct(MobEffects.SPEED)))
                .onConsume(new RemoveStatusEffectsConsumeEffect(removalTag))
                .onConsume(new TeleportRandomlyConsumeEffect())
                .onConsume(new PlaySoundConsumeEffect(SoundEvents.GENERIC_DRINK))
                .build());
        var use = components.getConsumable();
        check(use.getDurationSeconds() == 1.25f && use.getDurationTicks() == 25, "consumable duration units");
        check(use.getAnimation().equals("drink") && !use.hasParticles(), "consumable animation and particles");
        check(use.getSoundId().equals("minecraft:entity.generic.drink"), "consumable sound");
        check(components.getFood() == null, "consumable does not imply nutrition");
        var effects = use.getEffects();
        check(effects.getFirst().getTypeId().equals("minecraft:clear_all_effects")
                && effects.getFirst().getAppliedEffects() == null, "consumable effect order and action type");
        var apply = effects.get(1);
        check(apply.getApplyProbability() == 0.25f, "configured chance for status effect group");
        check(apply.getAppliedEffects().getFirst().getRaw() != effect
                && apply.getAppliedEffects().getFirst().getRaw().getDuration() == 40, "copied consumption status effect");
        check(effects.get(2).getRemovedEffectIds().equals(List.of("minecraft:speed"))
                && effects.get(2).getRemovedEffectTagId() == null, "explicit removal effect targets");
        check(effects.get(3).getRemovedEffectIds().isEmpty()
                && effects.get(3).getRemovedEffectTagId().equals("test:removable"), "unloaded effect tag preserves ID");
        check(effects.get(4).getTeleportDiameter() == 16
                && effects.get(5).getSoundId().equals("minecraft:entity.generic.drink"), "teleport and sound effects");

        //? if >=26.4 {
        /^stack.set(DataComponents.CONSUMABLE, Consumable.builder().noSound().build());
        check(components.getConsumable().getSoundId() == null, "silent consumable has no sound ID");

        stack.set(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
                .noEquidSound().setCanBeSheared(true).noShearingSound().build());
        var silentEquipment = components.getEquippable();
        check(silentEquipment.getEquipSoundId() == null, "silent equipment has no equip sound ID");
        check(silentEquipment.getShearingSoundId() == null, "silent equipment has no shearing sound ID");
        ^///?}

        stack.set(DataComponents.FOOD, new FoodProperties(5, 2.5f, true));
        check(components.getFood().getHunger() == 5 && components.getFood().getSaturation() == 2.5f
                && components.getFood().isAlwaysEdible(), "nutrition follows the stack");
        stack.set(DataComponents.USE_REMAINDER, new UseRemainder(
                ItemStackTemplate.fromNonEmptyStack(new ItemStack(Items.GLASS_BOTTLE))));
        var remainder = components.getUseRemainder();
        check(remainder.getItemId().equals("minecraft:glass_bottle"), "configured use remainder");
        remainder.getRaw().setCount(0);
        check(components.getUseRemainder().getCount() == 1, "use remainder is detached");
    }

    private static void checkBooks() {
        ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
        var components = new ItemStackHelper(stack).getComponents();
        var styled = Component.literal("First").withStyle(net.minecraft.ChatFormatting.BOLD);
        stack.set(DataComponents.WRITTEN_BOOK_CONTENT,
                new WrittenBookContent(new Filterable<>("Title", Optional.of("Filtered title")), "Author", 3,
                        List.of(new Filterable<>(styled, Optional.of(Component.literal("Filtered"))),
                                Filterable.passThrough(Component.literal("Second"))), true));
        var book = components.getWrittenBookContents();
        check(book.getTitle().equals("Title") && book.getTitle(true).equals("Filtered title")
                && book.getAuthor().equals("Author") && book.getGeneration() == 3, "written book metadata");
        check(book.getPages().getFirst().getString().equals("First")
                && book.getPages().getFirst().getRaw().getStyle().isBold(), "written pages keep formatting");
        check(book.getPages(true).getFirst().getString().equals("Filtered")
                && book.getPages(true).get(1).getString().equals("Second"), "filtered pages use stored alternate with fallback");
        check(components.getWritableBookContents() == null, "written and writable data are separate");
        stack.set(DataComponents.WRITABLE_BOOK_CONTENT,
                new WritableBookContent(List.of(new Filterable<>("Draft", Optional.of("Filtered draft")), Filterable.passThrough("Page two"))));
        var draft = components.getWritableBookContents();
        check(draft.getPages().equals(List.of("Draft", "Page two"))
                && draft.getPages(true).equals(List.of("Filtered draft", "Page two")), "writable pages are plain text");
    }

    private static void checkEnchantments() {
        ItemStack stack = new ItemStack(Items.ENCHANTED_BOOK);
        var helper = new ItemStackHelper(stack);
        var components = helper.getComponents();
        check(components.getStoredEnchantments() == null, "no stored enchantment component");
        stack.set(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        check(components.getStoredEnchantments().isEmpty(), "present but empty stored enchantments");
        var cost = new Enchantment.Cost(1, 1);
        var definition = Enchantment.definition(HolderSet.empty(), 1, 5, cost, cost, 1, EquipmentSlotGroup.MAINHAND);
        var enchantment = Holder.direct(new Enchantment(Component.literal("Fixture"), definition, HolderSet.empty(), DataComponentMap.EMPTY));
        var stored = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        stored.set(enchantment, 4);
        stack.set(DataComponents.STORED_ENCHANTMENTS, stored.toImmutable());
        check(components.getStoredEnchantments().getFirst().getLevel() == 4
                && helper.getEnchantments().isEmpty(), "stored enchantments are separate from applied ones");
        var applied = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        applied.set(enchantment, 2);
        stack.set(DataComponents.ENCHANTMENTS, applied.toImmutable());
        check(components.getStoredEnchantments().getFirst().getLevel() == 4
                && helper.getEnchantments().getFirst().getLevel() == 2, "existing applied enchantment access still works");
    }

    private static void checkFireworks() {
        ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET);
        var components = new ItemStackHelper(stack).getComponents();
        var startColors = new IntArrayList(new int[]{0x112233, 0x445566});
        var explosion = new FireworkExplosion(FireworkExplosion.Shape.CREEPER, startColors,
                new IntArrayList(new int[]{0xABCDEF}), true, false);
        stack.set(DataComponents.FIREWORKS, new Fireworks(2, List.of(FireworkExplosion.DEFAULT, explosion)));
        var rocket = components.getFireworks();
        check(rocket.getFlightDuration() == 2 && rocket.getExplosions().size() == 2, "rocket flight setting and explosions");
        check(rocket.getExplosions().getFirst().getShape().equals("small_ball")
                && rocket.getExplosions().get(1).getShape().equals("creeper"), "explosions preserve stored order");
        check(components.getFireworkExplosion() == null, "rocket list is separate from the star component");
        stack.set(DataComponents.FIREWORK_EXPLOSION, explosion);
        var star = components.getFireworkExplosion();
        var colorSnapshot = star.getColors();
        check(colorSnapshot.equals(List.of(0x112233, 0x445566)) && star.getFadeColors().equals(List.of(0xABCDEF)), "firework colors");
        check(star.hasTrail() && !star.hasTwinkle(), "firework appearance flags");
        startColors.set(0, 0);
        check(colorSnapshot.getFirst() == 0x112233, "firework color list is detached");
    }

    private static void checkToolAndCooldown() {
        ItemStack stack = new ItemStack(Items.DIAMOND_PICKAXE);
        var components = new ItemStackHelper(stack).getComponents();
        var stone = HolderSet.direct(Blocks.STONE.builtInRegistryHolder());
        var pickaxeBlocks = HolderSet.emptyNamed(BuiltInRegistries.BLOCK, BlockTags.MINEABLE_WITH_PICKAXE);
        stack.set(DataComponents.TOOL, new Tool(List.of(Tool.Rule.deniesDrops(stone), Tool.Rule.minesAndDrops(stone, 6),
                Tool.Rule.minesAndDrops(pickaxeBlocks, 6)), 1, 2, false));
        var tool = components.getTool();
        var state = new BlockStateHelper(Blocks.STONE.defaultBlockState());
        check(tool.getDamagePerBlock() == 2 && !tool.canDestroyBlocksInCreative(), "configured tool durability and creative flags");
        check(tool.getRules().getFirst().getMiningSpeed() == null
                && Boolean.FALSE.equals(tool.getRules().getFirst().getCorrectForDrops()), "unspecified speed differs from false drops");
        check(tool.getRules().getFirst().getBlockIds().equals(List.of("minecraft:stone"))
                && tool.getRules().getFirst().getBlockTagId() == null, "explicit tool targets");
        check(tool.getRules().getLast().getBlockIds().isEmpty()
                && tool.getRules().getLast().getBlockTagId().equals("minecraft:mineable/pickaxe"), "unloaded block tag preserves ID");
        check(tool.getMiningSpeed(state) == 6 && !tool.isCorrectForDrops(state), "tool settings use first matching rule per property");
        check(tool.getMiningSpeed(new BlockStateHelper(Blocks.DIRT.defaultBlockState())) == tool.getDefaultMiningSpeed(), "fallback speed");

        var modifier = new AttributeModifier(ResourceLocation.parse("test:mining"), 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS,
                ItemAttributeModifiers.builder().add(Attributes.ATTACK_SPEED, modifier, EquipmentSlotGroup.MAINHAND).build());
        var entry = components.getAttributeModifiers().getFirst();
        check(entry.getModifierId().equals("test:mining") && entry.getAttributeId().equals("minecraft:attack_speed"), "separate attribute and modifier IDs");
        check(entry.getAmount() == 0.5 && entry.getOperation().equals("add_multiplied_base")
                && entry.getSlotGroup().equals("mainhand"), "attribute modifier settings");

        stack.set(DataComponents.USE_COOLDOWN, new UseCooldown(1.25f));
        var cooldown = components.getUseCooldown();
        check(cooldown.getDurationSeconds() == 1.25f && cooldown.getDurationTicks() == 25
                && cooldown.getGroupId() == null, "configured cooldown without custom group");
        stack.set(DataComponents.USE_COOLDOWN, new UseCooldown(2, Optional.of(ResourceLocation.parse("test:shared"))));
        check(components.getUseCooldown().getGroupId().equals("test:shared"), "custom cooldown group");
    }

    private static void checkAppearance() {
        ItemStack stack = new ItemStack(Items.LEATHER_HELMET);
        var components = new ItemStackHelper(stack).getComponents();
        check(components.getDyedColor() == null && components.getCustomModelData() == null, "absent appearance components");
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(0xFF264080));
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(1.5f), List.of(true), List.of("winter"), List.of(0x264080)));
        check(components.getDyedColor() == 0x264080, "dye RGB");
        var model = components.getCustomModelData();
        check(model.getFloats().equals(List.of(1.5f)) && model.getFlags().equals(List.of(true))
                && model.getStrings().equals(List.of("winter")) && model.getColors().equals(List.of(0x264080)), "four custom model data lists");

        var playerType = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse("minecraft:player")).orElseThrow();
        stack.set(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).setAsset(EquipmentAssets.LEATHER)
                .setCameraOverlay(ResourceLocation.parse("test:overlay")).setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER)
                .setAllowedEntities(playerType).setDispensable(false).setSwappable(false)
                .setDamageOnHurt(false).setEquipOnInteract(true).setCanBeSheared(true).build());
        var equip = components.getEquippable();
        check(equip.getEquipmentAssetId().equals("minecraft:leather")
                && equip.getCameraOverlayId().equals("test:overlay")
                && equip.getEquipSoundId().equals("minecraft:item.armor.equip_leather"), "equipment appearance and sound");
        check(!equip.isDispensable() && !equip.isSwappable()
                && !equip.takesDamageOnHurt() && equip.canEquipOnInteract(), "configured equip flags");
        check(equip.getAllowedEntityTypeIds().equals(List.of("minecraft:player")) && equip.getAllowedEntityTypeTagId() == null,
                "equip restriction lists explicit entities");
        check(equip.canBeSheared() && equip.getShearingSoundId().equals("minecraft:item.shears.snip"), "equip shearing settings");

        var allowedTypes = HolderSet.emptyNamed(BuiltInRegistries.ENTITY_TYPE,
                TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse("test:wearers")));
        stack.set(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).setAllowedEntities(allowedTypes).build());
        equip = components.getEquippable();
        check(equip.getAllowedEntityTypeIds().isEmpty()
                && equip.getAllowedEntityTypeTagId().equals("test:wearers"), "unloaded entity type tag preserves ID");
    }

    private static void checkNavigationItems() {
        ItemStack compass = new ItemStack(Items.COMPASS);
        var compassComponents = new ItemStackHelper(compass).getComponents();
        check(compassComponents.getLodestoneTracker() == null, "compass without a tracker");

        var targetPos = new BlockPos.MutableBlockPos(12, 70, -9);
        compass.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(
                Optional.of(GlobalPos.of(Level.NETHER, targetPos)), false));
        var tracker = compassComponents.getLodestoneTracker();
        var pos = tracker.getTargetPos();
        check("minecraft:the_nether".equals(tracker.getTargetDimension())
                && pos.getX() == 12 && pos.getY() == 70 && pos.getZ() == -9, "lodestone target dimension and position");
        check(!tracker.isTracked() && pos.getRaw() != targetPos, "untracked targets are readable and positions are immutable");

        compass.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.empty(), true));
        tracker = compassComponents.getLodestoneTracker();
        check(tracker.isTracked() && tracker.getTargetPos() == null
                && tracker.getTargetDimension() == null, "tracker remains present after clearing its target");

        ItemStack map = new ItemStack(Items.FILLED_MAP);
        var mapComponents = new ItemStackHelper(map).getComponents();
        check(mapComponents.getMapId() == null, "map without an assigned ID");
        map.set(DataComponents.MAP_ID, new MapId(0));
        check(mapComponents.getMapId() == 0 && mapComponents.get("map_id").asNumberHelper().asInt() == 0, "zero is a valid map ID");
        map.set(DataComponents.MAP_ID, new MapId(42));
        check(mapComponents.getMapId() == 42, "existing view sees an updated map ID");
        map.remove(DataComponents.MAP_ID);
        check(mapComponents.getMapId() == null, "removed map ID is absent");
    }

    //? if >=26.3 {
    // private static void checkFuels() {
    //     ItemStack furnaceFuel = new ItemStack(Items.COAL);
    //     var components = new ItemStackHelper(furnaceFuel).getComponents();
    //     check(components.getCookingFuel() == null && components.getBrewingFuel() == null, "no fuel components");

    //     furnaceFuel.set(DataComponents.COOKING_FUEL,
    //             new CookingFuel(new ResolvableInt.Constant(1600), new ResolvableFloat.Constant(1.5F)));
    //     var cooking = components.getCookingFuel();
    //     check(cooking.getBurnTimeTicks() == 1600 && cooking.getBurnTimeProviderId() == null, "constant cooking time");
    //     check(cooking.getSpeedMultiplier() == 1.5F && cooking.getSpeedMultiplierProviderId() == null, "constant cooking speed");

    //     var burnProvider = ResourceKey.create(Registries.CONTEXT_INT_PROVIDER, ResourceLocation.parse("test:burn_time"));
    //     var speedProvider = ResourceKey.create(Registries.CONTEXT_FLOAT_PROVIDER, ResourceLocation.parse("test:speed"));
    //     furnaceFuel.set(DataComponents.COOKING_FUEL,
    //             new CookingFuel(new ResolvableInt.Reference(burnProvider), new ResolvableFloat.Reference(speedProvider)));
    //     cooking = components.getCookingFuel();
    //     check(cooking.getBurnTimeTicks() == null && "test:burn_time".equals(cooking.getBurnTimeProviderId()), "provider cooking time");
    //     check(cooking.getSpeedMultiplier() == null && "test:speed".equals(cooking.getSpeedMultiplierProviderId()), "provider cooking speed");

    //     ItemStack brewingFuel = new ItemStack(Items.BLAZE_POWDER);
    //     var brewingComponents = new ItemStackHelper(brewingFuel).getComponents();
    //     brewingFuel.set(DataComponents.BREWING_FUEL,
    //             new BrewingFuel(new ResolvableInt.Constant(20), new ResolvableFloat.Constant(1F)));
    //     var brewing = brewingComponents.getBrewingFuel();
    //     check(brewing.getUses() == 20 && brewing.getUsesProviderId() == null, "constant brewing uses");
    //     check(brewing.getSpeedMultiplier() == 1F && brewing.getSpeedMultiplierProviderId() == null, "constant brewing speed");
    // }
    //?}

    private static void check(boolean success, String message) {
        checks++;
        if (!success) throw new AssertionError(message);
    }
}
*///?}
