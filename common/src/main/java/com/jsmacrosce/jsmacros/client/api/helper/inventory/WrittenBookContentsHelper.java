package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.client.api.helper.TextHelper;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.world.item.component.WrittenBookContent;

import java.util.List;

/**
 * Reads a signed book's metadata and styled pages without opening the book screen.
 * <pre>
 * const book = Player.getPlayer()?.getMainHand().getComponents().getWrittenBookContents();
 * if (book != null) {
 *   Chat.log(`${book.getTitle()} by ${book.getAuthor()}`);
 *   for (const page of book.getPages()) Chat.log(page.getString());
 * }
 * </pre>
 *
 * @since 2.3.0
 */
@DocletCategory("Items/Contents and Data")
public final class WrittenBookContentsHelper extends BaseHelper<WrittenBookContent> {
    WrittenBookContentsHelper(WrittenBookContent book) {
        super(book);
    }

    /** @return the title before selecting any filtered version */
    public String getTitle() {
        return getTitle(false);
    }

    /**
     * Reads the book's title.
     *
     * @param filtered whether to prefer the stored filtered title when available
     * @return the selected title
     */
    public String getTitle(boolean filtered) {
        return base.title().get(filtered);
    }

    /** @return the author name stored in the book */
    public String getAuthor() {
        return base.author();
    }

    /** @return the copy generation: 0 for original, 1 for copy, 2 for copy of a copy, or 3 for tattered */
    public int getGeneration() {
        return base.generation();
    }

    /** @return the formatted pages in book order, before selecting any filtered versions */
    public List<TextHelper> getPages() {
        return getPages(false);
    }

    /**
     * Reads pages with their formatting intact. It does not resolve dynamic text in the pages.
     *
     * @param filtered whether to prefer the stored filtered text on each page when available
     * @return the formatted pages in book order
     */
    public List<TextHelper> getPages(boolean filtered) {
        return base.getPages(filtered).stream().map(page -> TextHelper.wrap(page.copy())).toList();
    }
}
