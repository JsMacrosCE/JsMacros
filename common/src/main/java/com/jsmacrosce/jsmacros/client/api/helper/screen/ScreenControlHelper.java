package com.jsmacrosce.jsmacros.client.api.helper.screen;

import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;
import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.api.helper.TextHelper;
import com.jsmacrosce.jsmacros.client.util.ScreenNarration;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;

/**
 * Wraps whichever screen element currently owns focus, including elements that are not ordinary
 * buttons such as recipe-book entries, trade rows, enchantment options and creative tabs. Use it
 * to identify what the keyboard is on and to read the text the game would narrate for it.
 * <p>
 * The helper refers to the live element; it does not copy or cache widget state. A screen may
 * return a different element as focus moves.
 * <pre>
 * const screen = Hud.getOpenScreen();
 * if (screen) {
 *   const control = screen.getFocusedControl();
 *   if (control) {
 *     Chat.log(`${control.getType()}: ${control.getNarration()}`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Screen and UI Elements")
@SuppressWarnings("unused")
public class ScreenControlHelper extends BaseHelper<GuiEventListener> {

    @Nullable
    private final Screen screen;

    /**
     * Wraps the supplied focused element. Obtain instances from a screen rather than constructing
     * them directly.
     *
     * @param base the focused screen element
     */
    public ScreenControlHelper(GuiEventListener base) {
        this(base, null);
    }

    /**
     * Wraps a focused element together with the screen that owns it, so controls that reuse a
     * generic button can still be named after their screen role.
     *
     * @param base the focused screen element
     * @param screen the screen that owns the element, or {@code null} when unknown
     */
    @DocletIgnore
    public ScreenControlHelper(GuiEventListener base, @Nullable Screen screen) {
        super(base);
        this.screen = screen;
    }

    /**
     * Returns a short, stable kind name for the element. Known kinds include {@code slot},
     * {@code slot_group}, {@code recipe}, {@code recipe_alternative}, {@code enchantment},
     * {@code trade}, {@code tab}, {@code creative_tab}, {@code stonecutter_recipe},
     * {@code loom_pattern}, {@code text_field}, {@code button} and {@code widget}. Other elements
     * report their game class's simple name.
     *
     * @return a stable element kind name
     */
    public String getType() {
        String name = base.getClass().getSimpleName();
        String screenName = screen == null ? "" : screen.getClass().getSimpleName();
        if (base instanceof AbstractButton) {
            if ("StonecutterScreen".equals(screenName)) {
                return "stonecutter_recipe";
            }
            if ("LoomScreen".equals(screenName)) {
                return "loom_pattern";
            }
        }
        if (("ItemTabButton".equals(name) || "TabButton".equals(name))
                && "CreativeModeInventoryScreen".equals(screenName)) {
            return "creative_tab";
        }
        if (name.endsWith("SlotWidget")) {
            return "slot";
        }
        return switch (name) {
            case "SlotGroup" -> "slot_group";
            case "RecipeButton" -> "recipe";
            case "OverlayRecipeButton" -> "recipe_alternative";
            case "EnchantmentOptionButton" -> "enchantment";
            case "TradeOfferButton" -> "trade";
            case "ItemTabButton", "TabButton" -> "tab";
            case "EditBox" -> "text_field";
            case "Button", "ImageButton" -> "button";
            default -> name.isEmpty() ? (base instanceof AbstractWidget ? "widget" : "component") : name;
        };
    }

    /**
     * Returns the wrapped element's fully qualified game class name. Prefer {@link #getType()}
     * when a stable kind is enough, because this name changes when Minecraft renames the class.
     *
     * @return the fully qualified game class name
     */
    public String getClassName() {
        return base.getClass().getName();
    }

    /**
     * Returns whether the wrapped element is an ordinary game widget rather than a bare screen
     * component.
     *
     * @return whether the element is an ordinary widget
     */
    public boolean isWidget() {
        return base instanceof AbstractWidget;
    }

    /**
     * Returns the current chat label when the element is a widget. This is the label or message
     * held by the widget, not its narration text.
     *
     * @return the widget label, or {@code null} when the element is not a widget
     */
    @Nullable
    public TextHelper getText() {
        if (base instanceof AbstractWidget widget) {
            return TextHelper.wrap(widget.getMessage());
        }
        return null;
    }

    /**
     * Returns the wrapped element as a widget helper when it is an ordinary game widget, so its
     * position, size and active state can be read with the usual widget API.
     *
     * @return a widget helper, or {@code null} when the element is not an ordinary widget
     */
    @Nullable
    public ClickableWidgetHelper<?, ?> getWidget() {
        if (base instanceof EditBox editBox) {
            return new TextFieldWidgetHelper(editBox);
        }
        if (base instanceof AbstractWidget widget) {
            return new ClickableWidgetHelper<>(widget);
        }
        return null;
    }

    /**
     * Returns the text Minecraft's narrator would read for the wrapped element. This follows the
     * game's narration rules, including slot position and usage text, and does not require the
     * narrator to be enabled.
     *
     * @return the narration text, or an empty string when the element contributes none
     */
    public String getNarration() {
        if (base instanceof NarratableEntry entry) {
            return ScreenNarration.collect(entry, base.isFocused());
        }
        return "";
    }

    /**
     * Returns whether the element currently owns focus.
     *
     * @return {@code true} while the element owns focus
     */
    public boolean isFocused() {
        return base.isFocused();
    }

    /**
     * @return the kind name followed by the widget label or game class name
     */
    @Override
    public String toString() {
        TextHelper text = getText();
        return String.format("ScreenControlHelper:{\"type\": \"%s\", \"text\": \"%s\"}", getType(), text == null ? "" : text.getString());
    }

}
