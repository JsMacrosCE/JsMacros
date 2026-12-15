package com.jsmacrosce.jsmacros.access;

import com.jsmacrosce.doclet.DocletCategory;

/** Provides a platform-independent view of a custom click event. */
@DocletCategory("UI/Text and Formatting")
public interface ICustomClickEvent {

    /** Returns the callback associated with this custom click event.
     * @return the callback associated with this custom click event
     */
    Runnable getEvent();

    /** Converts this custom click event to a platform-specific representation.
     * @return the platform-specific representation; its concrete type is implementation-defined
     */
    Object toPlatformClickEvent();

    /** Returns the action identifier.
     * @return the literal {@code "CUSTOM"}
     */
    default String getActionType() {
        return "CUSTOM";
    }
}
