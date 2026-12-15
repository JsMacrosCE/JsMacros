package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.world.item.component.WritableBookContent;

import java.util.List;

/**
 * Reads the plain-text pages stored in a book and quill.
 * <pre>
 * const draft = Player.getPlayer()?.getMainHand().getComponents().getWritableBookContents();
 * if (draft != null) {
 *   for (const page of draft.getPages()) Chat.log(page);
 * }
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Contents and Data")
public final class WritableBookContentsHelper extends BaseHelper<WritableBookContent> {
    WritableBookContentsHelper(WritableBookContent book) {
        super(book);
    }

    /** @return the pages in book order, before selecting any filtered versions */
    public List<String> getPages() {
        return getPages(false);
    }

    /**
     * Reads the saved pages without opening the book.
     *
     * @param filtered whether to prefer the stored filtered text on each page when available
     * @return the plain-text pages in book order
     */
    public List<String> getPages(boolean filtered) {
        return base.getPages(filtered).toList();
    }
}
