package com.jsmacrosce.jsmacros.client.api.classes.inventory;

import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.world.inventory.SmithingMenu;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;

/**
 * Reads the template, base, addition, and result of an open smithing table.
 * <pre>
 * const inv = Player.openInventory();
 * if (inv instanceof Inventories.Smithing) {
 *   Chat.log(`base ${inv.getBase().getItemId()} + addition ${inv.getAddition().getItemId()}`);
 *   const result = inv.getOutput();
 *   if (!result.isEmpty()) {
 *     Chat.log(`smiths into ${result.getItemId()}`);
 *   }
 * }
 * </pre>
 *
 * @author Etheradon
 * @since 1.8.4
 */
@DocletCategory("Inventory")
@SuppressWarnings("unused")
public class SmithingInventory extends Inventory<SmithingScreen> {

    /**
     * Wraps the supplied smithing screen and captures its menu and the current client player
     * through {@link Inventory}'s setup. This does not open or create a screen; scripts typically
     * obtain a wrapper for the current screen through {@link com.jsmacrosce.jsmacros.client.api.library.impl.FPlayer#openInventory()}.
     *
     * @param inventory the smithing screen to wrap
     */
    public SmithingInventory(SmithingScreen inventory) {
        super(inventory);
    }

    /**
     * Alias for {@link #getTemplate()}.
     *
     * @return the template item in the first slot.
     * @since 1.8.4
     * @deprecated Removal in 3.0.0: Use {@link #getTemplate()} instead.
     */
    @Deprecated
    public ItemStackHelper getLeftInput() {
        return getTemplate();
    }

    /**
     * Alias for {@link #getBase()}.
     *
     * @return the base item in the second slot.
     * @since 1.8.4
     * @deprecated Removal in 3.0.0: Use {@link #getBase()} instead.
     */
    @Deprecated
    public ItemStackHelper getRightInput() {
        return getBase();
    }

    /**
     * @return the smithing template in menu slot 0
     * @since 2.3.0
     */
    public ItemStackHelper getTemplate() {
        return getSlot(SmithingMenu.TEMPLATE_SLOT);
    }

    /**
     * @return the item being upgraded or trimmed, in menu slot 1
     * @since 2.3.0
     */
    public ItemStackHelper getBase() {
        return getSlot(SmithingMenu.BASE_SLOT);
    }

    /**
     * @return the material added to the base item, in menu slot 2
     * @since 2.3.0
     */
    public ItemStackHelper getAddition() {
        return getSlot(SmithingMenu.ADDITIONAL_SLOT);
    }

    /**
     * Reads the result shown by the smithing table. Scripts that used this method to read
     * the addition input on older JsMacros versions should use {@link #getAddition()}.
     *
     * @return the result in menu slot 3, or an empty stack if there is no result
     * @since 1.8.4
     */
    public ItemStackHelper getOutput() {
        return getSlot(SmithingMenu.RESULT_SLOT);
    }

    /**
     * Returns this wrapper's fixed diagnostic label.
     *
     * @return {@code SmithingInventory:{}}
     */
    @Override
    public String toString() {
        return String.format("SmithingInventory:{}");
    }

}
