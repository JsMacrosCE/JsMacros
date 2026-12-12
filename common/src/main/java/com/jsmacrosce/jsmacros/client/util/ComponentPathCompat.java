package com.jsmacrosce.jsmacros.client.util;

import com.jsmacrosce.doclet.DocletIgnore;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.events.GuiEventListener;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * Reads the focused leaf from a {@link ComponentPath} on every supported target. Newer Minecraft
 * versions expose the leaf directly; older ones only expose the path nodes, so the last child is
 * followed to the end.
 */
@ApiStatus.Internal
@DocletIgnore
public final class ComponentPathCompat {

    private ComponentPathCompat() {
    }

    /**
     * Returns the deepest component in a focus path.
     *
     * @param path a focus path, or {@code null}
     * @return the focused leaf, or {@code null} when no path is supplied
     */
    @Nullable
    public static GuiEventListener leaf(@Nullable ComponentPath path) {
        //? if >=26.4 {
        /*return path == null ? null : path.leafComponent();
        *///? } else {
        if (path == null) {
            return null;
        }
        while (path instanceof ComponentPath.Path inner) {
            path = inner.childPath();
        }
        return path.component();
        //?}
    }

}
