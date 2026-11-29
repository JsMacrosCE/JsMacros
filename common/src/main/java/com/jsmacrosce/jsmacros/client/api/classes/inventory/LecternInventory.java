package com.jsmacrosce.jsmacros.client.api.classes.inventory;

import net.minecraft.client.gui.screens.inventory.LecternScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.component.WrittenBookContent;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.jsmacros.api.math.Pos2D;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;

/**
 * Wraps an open lectern. The menu holds the book in slot 0, and the page controls are menu
 * buttons rather than slots. Page navigation is sent to the server, so it works on remote
 * servers; the page number updates when the server resyncs the menu.
 * <pre>
 * const inv = Player.openInventory();
 * if (inv instanceof Inventories.Lectern) {
 *   Chat.log(`page ${inv.getPage() + 1} of ${inv.getPageCount()}`);
 *   if (inv.getPage() < inv.getPageCount() - 1) inv.nextPage();
 *   // Take the book when the lectern allows it.
 *   if (inv.canTakeBook()) inv.takeBook();
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Inventory")
@SuppressWarnings("unused")
public class LecternInventory extends Inventory<LecternScreen> {

    private static final int BOOK_IMAGE_SIZE = 192;

    /**
     * Wraps the supplied lectern screen and retains its menu for this helper.
     *
     * @param inventory the lectern screen to wrap
     */
    public LecternInventory(LecternScreen inventory) {
        super(inventory);
    }

    /**
     * Returns the book on the lectern.
     *
     * @return the book stack, or an empty stack when the lectern has no book
     */
    public ItemStackHelper getBook() {
        return new ItemStackHelper(lecternMenu().getBook());
    }

    /**
     * Returns the current page index. The index is zero-based; use {@code getPageCount()} to
     * display a one-based page number.
     *
     * @return the current page index
     */
    public int getPage() {
        return lecternMenu().getPage();
    }

    /**
     * Returns the number of pages in the book. A lectern without a written or writable book has
     * no pages.
     *
     * @return the page count, or zero when the book has no page data
     */
    public int getPageCount() {
        var book = lecternMenu().getBook();
        WrittenBookContent written = book.get(DataComponents.WRITTEN_BOOK_CONTENT);
        if (written != null) {
            return written.pages().size();
        }
        WritableBookContent writable = book.get(DataComponents.WRITABLE_BOOK_CONTENT);
        return writable == null ? 0 : writable.pages().size();
    }

    /**
     * Requests a page change. The change is sent to the server, which validates it against the
     * lectern's book.
     *
     * @param page zero-based page index
     * @throws IllegalArgumentException if the page is negative or past the end of the book
     */
    public void setPage(int page) {
        if (page < 0 || page >= getPageCount()) {
            throw new IllegalArgumentException("page must be between 0 and " + (getPageCount() - 1));
        }
        man.handleInventoryButtonClick(syncId, LecternMenu.BUTTON_PAGE_JUMP_RANGE_START + page);
    }

    /**
     * Requests the next page. Does nothing when the book is already on its last page.
     */
    public void nextPage() {
        if (getPage() < getPageCount() - 1) {
            man.handleInventoryButtonClick(syncId, LecternMenu.BUTTON_NEXT_PAGE);
        }
    }

    /**
     * Requests the previous page. Does nothing when the book is already on its first page.
     */
    public void previousPage() {
        if (getPage() > 0) {
            man.handleInventoryButtonClick(syncId, LecternMenu.BUTTON_PREV_PAGE);
        }
    }

    /**
     * Reports whether the local player may take the book. The server performs the final
     * permission check.
     *
     * @return {@code true} if the player may build and the lectern has a book
     */
    public boolean canTakeBook() {
        return player.mayBuild() && !getBook().isEmpty();
    }

    /**
     * Requests the book from the lectern. The server performs the final permission check.
     */
    public void takeBook() {
        man.handleInventoryButtonClick(syncId, LecternMenu.BUTTON_TAKE_BOOK);
    }

    /**
     * Returns the top-left corner of the lectern's book panel in GUI-scaled coordinates. The
     * lectern is a book view rather than a handled container screen, so it has no shared
     * screen-position accessor.
     *
     * @return the book panel position
     */
    @Override
    public Pos2D getScreenPos() {
        return new Pos2D(
                Math.max(0, (inventory.width - BOOK_IMAGE_SIZE) / 2),
                Math.max(0, (inventory.height - BOOK_IMAGE_SIZE) / 2)
        );
    }

    private LecternMenu lecternMenu() {
        return (LecternMenu) handler;
    }

    /**
     * Returns a diagnostic label containing the current page and page count.
     *
     * @return {@code LecternInventory:{"page": 0, "pages": 1}}
     */
    @Override
    public String toString() {
        return String.format("LecternInventory:{\"page\": %d, \"pages\": %d}", getPage(), getPageCount());
    }

}
