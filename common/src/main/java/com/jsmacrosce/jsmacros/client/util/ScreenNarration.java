package com.jsmacrosce.jsmacros.client.util;

import com.jsmacrosce.doclet.DocletIgnore;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.ScreenNarrationCollector;
import org.jetbrains.annotations.ApiStatus;
//? if >=26.3 {
/*import net.minecraft.client.gui.narration.NarrationTrigger;
*///?}

/**
 * Collects the text a screen widget would give the narrator, without requiring the narrator to be
 * enabled. This uses Minecraft's own narration pipeline so slot, button and group text matches what
 * the game would read aloud.
 */
@ApiStatus.Internal
@DocletIgnore
public final class ScreenNarration {

    private ScreenNarration() {
    }

    /**
     * Returns the narration text for a widget by temporarily collecting it with a fresh
     * {@link ScreenNarrationCollector}.
     *
     * @param entry the widget or other narratable element to read
     * @param focused whether the element currently owns keyboard focus; newer targets use this to
     *                select the keyboard narration trigger
     * @return the collected narration text, or an empty string when the element contributes none
     */
    public static String collect(NarratableEntry entry, boolean focused) {
        ScreenNarrationCollector collector = new ScreenNarrationCollector();
        //? if >=26.3 {
        /*collector.update(entry::updateNarration, focused ? NarrationTrigger.KEYBOARD : NarrationTrigger.MOUSE);
        *///? } else {
        collector.update(entry::updateNarration);
        //?}
        return collector.collectNarrationText(true);
    }

}
