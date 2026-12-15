package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletReplaceReturn;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.equipment.Equippable;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Describes where a stack can be equipped, how it looks when worn, and its equipment rules.
 * <pre>
 * const stack = Player.getPlayer()?.getMainHand();
 * const slot = stack?.getComponents().getEquippable()?.getSlot();
 * if (slot === "body") Chat.log("This item goes in an animal's body slot.");
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Equipment and Enchantments")
public final class EquippableComponentHelper extends BaseHelper<Equippable> {
    EquippableComponentHelper(Equippable equippable) {
        super(equippable);
    }

    /**
     * Returns the slot specified by this component. The item can still have restrictions on who
     * can wear it.
     *
     * @return the slot name, such as {@code "head"}, {@code "body"}, or {@code "saddle"}
     */
    public String getSlot() {
        return base.slot().getSerializedName();
    }

    /** @return the equip sound ID, or {@code null} on Minecraft 26.4 and later if there is no sound */
    //? if >=26.4 {
    /*@Nullable
    *///?}
    public String getEquipSoundId() {
        //? if >=26.4 {
        /*return base.equipSound().map(sound -> sound.value().location().toString()).orElse(null);
        *///?} else {
        return base.equipSound().value().location().toString();
        //?}
    }

    /** @return the equipment asset ID for the worn item, or {@code null} if none is configured */
    @Nullable
    public String getEquipmentAssetId() {
        return base.assetId()
                //? if >=1.21.11 {
                /*.map(ResourceKey::identifier)
                *///? } else {
                .map(ResourceKey::location)
                //? }
                .map(Object::toString).orElse(null);
    }

    /** @return the camera overlay ID for the wearer, or {@code null} if none is configured */
    @Nullable
    public String getCameraOverlayId() {
        return base.cameraOverlay().map(Object::toString).orElse(null);
    }

    /**
     * Lists the entity types currently included in the restriction. Tags whose members are not
     * loaded have an empty list; use {@link #getAllowedEntityTypeTagId()} to read the tag itself.
     * Entity types in the list still need to support the equipment slot.
     *
     * @return allowed entity type IDs, or {@code null} if unrestricted by this component
     */
    @Nullable
    @DocletReplaceReturn("JavaList<EntityId>")
    public List<String> getAllowedEntityTypeIds() {
        return base.allowedEntities().map(types -> types.isBound()
                ? types.stream().map(Holder::getRegisteredName).toList()
                : List.<String>of()).orElse(null);
    }

    /** @return the allowed entity type tag ID without {@code "#"}, or {@code null} if no tag is used */
    @Nullable
    @DocletReplaceReturn("MobTag | null")
    public String getAllowedEntityTypeTagId() {
        return base.allowedEntities().flatMap(types -> types.unwrapKey()).map(TagKey::location).map(Object::toString).orElse(null);
    }

    /** @return whether a dispenser is allowed to equip this item */
    public boolean isDispensable() {
        return base.dispensable();
    }

    /** @return whether using the item can swap it with equipment in the target slot */
    public boolean isSwappable() {
        return base.swappable();
    }

    /** @return whether the item is configured to take durability damage when the wearer is hurt */
    public boolean takesDamageOnHurt() {
        return base.damageOnHurt();
    }

    /** @return whether interacting with a compatible entity can equip the item onto it */
    public boolean canEquipOnInteract() {
        return base.equipOnInteract();
    }

    //? if >=1.21.8 {
    /** @return whether the item can be removed from the wearer using shears */
    public boolean canBeSheared() {
        return base.canBeSheared();
    }

    /** @return the shearing sound ID, or {@code null} on Minecraft 26.4 and later if there is no sound */
    //? if >=26.4 {
    /*@Nullable
    *///?}
    public String getShearingSoundId() {
        //? if >=26.4 {
        /*return base.shearingSound().map(sound -> sound.value().location().toString()).orElse(null);
        *///?} else {
        return base.shearingSound().value().location().toString();
        //?}
    }
    //? }
}
