package com.jsmacrosce.jsmacros.client.util;

import com.jsmacrosce.doclet.DocletIgnore;
import net.minecraft.client.gui.components.AbstractWidget;
import org.jetbrains.annotations.ApiStatus;

/**
 * Reads the visibility and active state of a widget across the supported targets. Minecraft 26.4
 * exposes these as accessors; older targets keep the public fields.
 */
@ApiStatus.Internal
@DocletIgnore
public final class WidgetCompat {
    private WidgetCompat() {
    }

    public static boolean isVisible(AbstractWidget widget) {
        //? if >=26.4 {
        /*return widget.isVisible();
        *///?} else {
        return widget.visible;
        //?}
    }

    public static boolean isActive(AbstractWidget widget) {
        //? if >=26.4 {
        /*return widget.isActive();
        *///?} else {
        return widget.active;
        //?}
    }
}
