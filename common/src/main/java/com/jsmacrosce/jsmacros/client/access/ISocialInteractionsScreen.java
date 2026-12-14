package com.jsmacrosce.jsmacros.client.access;

import com.jsmacrosce.doclet.DocletIgnore;
import org.jetbrains.annotations.ApiStatus;

/**
 * Mixin-backed access to the page, search text, and sort order of the Other Players screen. This
 * is an access interface, not a script-facing type.
 */
@ApiStatus.Internal
@DocletIgnore
public interface ISocialInteractionsScreen {

    /**
     * Returns the selected page as a lower-case name.
     *
     * @return {@code "all"}, {@code "muted"}, or {@code "blocked"}
     */
    String jsmacros_getPage();

    /**
     * Returns the current search text.
     *
     * @return the search text, or an empty string when the field is not initialized yet
     */
    String jsmacros_getSearch();

    //? if >=26.4 {
    /*/^*
     * Returns the selected friend-list sort order.
     *
     * @return {@code "presence"} or {@code "alphabetical"}
     ^/
    String jsmacros_getSort();
    *///?}

}
