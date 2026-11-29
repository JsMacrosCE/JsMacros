package com.jsmacrosce.jsmacros.client.api.classes.inventory;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.TamableAnimal;
import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.access.IAbstractMountInventoryScreen;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;
import com.jsmacrosce.jsmacros.client.api.helper.world.entity.specialized.passive.NautilusEntityHelper;

//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
*///? }

/**
 * Wraps an open Nautilus or Zombie Nautilus inventory. Slot 0 is the saddle, slot 1 is body
 * armor, and the player inventory follows. The menu is available for both mount types.
 * <pre>
 * const inv = Player.openInventory();
 * if (inv instanceof Inventories.Nautilus) {
 *   const nautilus = inv.getNautilus();
 *   Chat.log(`${nautilus.getType()} saddled: ${inv.isSaddled()}`);
 *   if (inv.hasArmorSlot() && inv.getArmor().isEmpty()) {
 *     Chat.log("the armor slot is empty");
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
//? if >=1.21.11 {
/*@DocletCategory("Inventory")
*///? } else {
@DocletIgnore
//?}
@SuppressWarnings("unused")
public class NautilusInventory extends Inventory<Screen> {

    @Nullable
    private final TamableAnimal nautilus;

    /**
     * Wraps the supplied nautilus screen and captures its mount for this helper.
     *
     * @param inventory the nautilus inventory screen to wrap
     */
    public NautilusInventory(Screen inventory) {
        super(inventory);
        //? if >=1.21.11 {
        /*this.nautilus = (AbstractNautilus) ((IAbstractMountInventoryScreen) inventory).jsmacros_getEntity();
        *///? } else {
        this.nautilus = null;
        //?}
    }

    /**
     * Returns a helper for the mount this inventory belongs to.
     *
     * @return the Nautilus or Zombie Nautilus being viewed
     * @throws IllegalStateException on Minecraft versions that do not have a Nautilus inventory
     */
    public NautilusEntityHelper getNautilus() {
        if (nautilus == null) {
            throw new IllegalStateException("Nautilus inventories are only available on 1.21.11 and later");
        }
        return new NautilusEntityHelper(nautilus);
    }

    /**
     * Reports whether the saddle slot is enabled in this menu.
     *
     * @return {@code true} if the mount accepts a saddle
     */
    public boolean canBeSaddled() {
        return handler.getSlot(0).isActive();
    }

    /**
     * Reports whether the mount currently has a saddle equipped.
     *
     * @return {@code true} if the mount is saddled
     */
    public boolean isSaddled() {
        return getNautilus().isSaddled();
    }

    /**
     * Returns the saddle slot, whether or not the mount can use a saddle.
     *
     * @return the saddle item
     */
    public ItemStackHelper getSaddle() {
        return getSlot(0);
    }

    /**
     * Reports whether the body-armor slot is enabled in this menu.
     *
     * @return {@code true} if the mount accepts body armor
     */
    public boolean hasArmorSlot() {
        return handler.getSlot(1).isActive();
    }

    /**
     * Returns the body-armor slot, whether or not the mount can use it.
     *
     * @return the body-armor item
     */
    public ItemStackHelper getArmor() {
        return getSlot(1);
    }

    /**
     * Reports whether the mount is currently dashing.
     *
     * @return {@code true} while a dash is in progress
     */
    public boolean isDashing() {
        return getNautilus().isDashing();
    }

    /**
     * Returns the mount's remaining dash cooldown.
     *
     * @return the cooldown in ticks; zero means a dash can be started
     */
    public int getJumpCooldown() {
        return getNautilus().getJumpCooldown();
    }

    /**
     * Returns a diagnostic label containing the current saddle state.
     *
     * @return {@code NautilusInventory:{"saddled": true}} or {@code false}
     */
    @Override
    public String toString() {
        return String.format("NautilusInventory:{\"saddled\": %b}", isSaddled());
    }

}
