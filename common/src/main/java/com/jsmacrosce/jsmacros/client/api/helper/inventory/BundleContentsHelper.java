package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.world.item.component.BundleContents;

import java.util.List;

/**
 * Reads the contents, fullness, and current selection of a bundle.
 * <pre>
 * const bundle = Player.getPlayer()?.getMainHand().getComponents().getBundleContents();
 * if (bundle != null) {
 *   Chat.log(`Bundle is ${Math.round(bundle.getFullness() * 100)}% full`);
 *   for (const stack of bundle.getItems()) Chat.log(stack.getItemId());
 * }
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Contents and Data")
public final class BundleContentsHelper extends BaseHelper<BundleContents> {
    BundleContentsHelper(BundleContents contents) {
        super(contents);
    }

    /**
     * Returns copies of the bundle's stacks in the order stored by Minecraft.
     *
     * @return the stored stacks
     */
    public List<ItemStackHelper> getItems() {
        //? if >=26.3 {
        /*return base.itemCopies().map(ItemStackHelper::new).toList();
        *///? } else {
        return base.itemCopyStream().map(ItemStackHelper::new).toList();
        //? }
    }

    /**
     * Returns how much capacity the contents use. Item stack limits and nested bundles affect this
     * value. This throws if Minecraft cannot calculate the weight of invalid contents.
     *
     * @return the fraction of capacity used, with 0 for empty and 1 for full; overfilled bundles can exceed 1
     */
    public double getFullness() {
        //? if >=26.1 {
        /*return base.weight().getOrThrow().doubleValue();
        *///? } else {
        return base.weight().doubleValue();
        //? }
    }

    /**
     * Returns the selection stored on this bundle, used when taking an item out.
     *
     * @return the zero-based index into {@link #getItems()}, or -1 if no item is selected
     */
    public int getSelectedIndex() {
        //? if >=26.1 {
        /*return base.getSelectedItemIndex();
        *///? } else {
        return base.getSelectedItem();
        //? }
    }
}
