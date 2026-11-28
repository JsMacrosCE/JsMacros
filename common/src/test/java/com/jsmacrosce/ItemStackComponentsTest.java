package com.jsmacrosce;

//? if >=26.1 {
/*import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.equipment.Equippable;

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

    private static void check(boolean success, String message) {
        checks++;
        if (!success) throw new AssertionError(message);
    }
}
*///?}
