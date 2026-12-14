package com.jsmacrosce.jsmacros.client.api.event.impl.inventory;

import com.jsmacrosce.doclet.DocletCategory;

import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import com.jsmacrosce.doclet.DocletReplaceReturn;
import com.jsmacrosce.jsmacros.client.JsMacrosClient;
import com.jsmacrosce.jsmacros.client.api.classes.inventory.Inventory;
import com.jsmacrosce.jsmacros.core.event.BaseEvent;
import com.jsmacrosce.jsmacros.core.event.Event;

/**
 * Fires when the local player clicks a slot in an open container screen, including the player
 * inventory and the creative inventory. It covers every click the screen handles, and its fields
 * describe the click rather than its result.
 * <p>
 * Cancelling stops the click before the game mode sees it, so no packet is sent and no slot
 * changes; {@link EventDropSlot} is not raised for a cancelled click. In the creative inventory
 * the event fires before the screen decides whether to clone, drop, or ignore the click, so it can
 * describe a click that is later discarded.
 * <p>
 * For drops on their own, see {@link EventDropSlot}; for server-driven slot changes, see
 * {@link EventSlotUpdate}.
 * <pre>
 * JsMacros.on("ClickSlot", true, JavaWrapper.methodToJava(function (event) {
 *   if (event.mode === 1) {
 *     // mode 1 is the shift-click quick move, refuse it entirely
 *     event.cancel();
 *     return;
 *   }
 *   if (event.slot === -999) {
 *     // -999 is the out-of-window slot, nothing lives there to protect
 *     return;
 *   }
 *   const stack = event.getInventory().getSlot(event.slot);
 *   if (stack.getItemID() === "minecraft:diamond_sword") {
 *     Chat.log("diamond swords are not allowed to move out of this chest");
 *     event.cancel();
 *   }
 * }))
 * </pre>
 * @author Wagyourtail
 * @since 1.6.4
 */
@DocletCategory("Inventory")
@Event(value = "ClickSlot", cancellable = true)
public class EventClickSlot extends BaseEvent {
    protected final AbstractContainerScreen<?> screen;
    /**
     * Numeric id of the game's click action.<br>
     * {@code 0} is a plain pick up or place, {@code 1} is the shift-click quick move, {@code 2} is
     * a hotbar swap, {@code 3} is the creative middle-click clone, {@code 4} is a throw or drop,
     * {@code 5} is a right-click quick craft, and {@code 6} is a double-click pick up all, which
     * sweeps everything of that item type into the cursor.<br>
     * These ids correspond to the {@code ClickType} action ids on Minecraft 1.21.8.
     */
    public final int mode;
    /**
     * Which button or key produced the click, as a number.<br>
     * For a pick up or a throw this is the mouse button: {@code 0} for the left button, or for
     * dropping a single item, and {@code 1} for the right button, or for dropping the whole
     * stack. For a swap it is the hotbar slot that was pressed, {@code 0} through {@code 8}, or
     * {@code 40} for the offhand key. The creative inventory also uses {@code 9} and {@code 10}
     * for its two extra buttons.
     */
    @DocletReplaceReturn("ClickSlotButton")
    public final int button;
    /**
     * the index of the clicked slot in the open screen's menu, the same numbering
     * {@link Inventory#getSlot(int) getSlot()} uses.<br>
     * This is {@code -999}, the game's out-of-window slot, when the click landed outside the
     * container window. That case is also reported as a drop by
     * {@link com.jsmacrosce.jsmacros.client.api.event.impl.inventory.EventDropSlot}.
     */
    public final int slot;
    /**
     * The client's latest input type: {@code "mouse"}, {@code "keyboard"}, or {@code "none"}.
     * A scripted click can still report the last input from the player.
     *
     * @since 2.4.0
     */
    public final String lastInputType;

    /**
     * Stores the screen reference and click values unchanged, records the client's current input
     * type, and initializes the event with the client core.
     * A {@code null} screen is accepted and is not dereferenced here.
     * @param screen source container screen; may be {@code null}
     * @param mode numeric click-action ID; no click-type range is enforced
     * @param button action button or key number
     * @param slot source inventory-menu index; the out-of-window convention is not validated
     */
    public EventClickSlot(AbstractContainerScreen<?> screen, int mode, int button, int slot) {
        super(JsMacrosClient.clientCore);
        this.screen = screen;
        this.mode = mode;
        this.button = button;
        this.slot = slot;
        InputType type = Minecraft.getInstance().getLastInputType();
        this.lastInputType = type.isMouse() ? "mouse" : type.isKeyboard() ? "keyboard" : "none";
    }

    /**
     * Returns a fresh {@link Inventory} wrapper for the menu of the screen where the click
     * occurred. The wrapper refers to that same menu; {@code -999} is not a menu slot.
     *
     * @return the inventory of the screen this click happened in
     */
    public Inventory<?> getInventory() {
        return Inventory.create(screen);
    }

    /**
     * Formats a diagnostic string using the event name, stored slot, and screen name.
     * The result has the form {@code %s:{"slot": %d, "screen": "%s"}}; a null screen name appears as the quoted text {@code "null"}.
     * @return formatted diagnostic string; this is not JSON serialization
     */
    @Override
    public String toString() {
        return String.format("%s:{\"slot\": %d, \"screen\": \"%s\"}", this.getEventName(), slot, JsMacrosClient.getScreenName(screen));
    }

}
