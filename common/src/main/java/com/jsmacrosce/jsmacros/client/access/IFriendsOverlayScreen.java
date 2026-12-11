package com.jsmacrosce.jsmacros.client.access;

//? if >=26.2 {
/*import com.jsmacrosce.doclet.DocletIgnore;
import org.jetbrains.annotations.ApiStatus;

/^*
 * Mixin-backed access to the selected tab, search text, and sort order of the Friends List screen.
 * This is an access interface, not a script-facing type.
 ^/
@ApiStatus.Internal
@DocletIgnore
public interface IFriendsOverlayScreen {

    /^*
     * Returns the selected tab as a stable name.
     *
     * @return {@code "friends"} or {@code "requests"}, or {@code null} before a tab is selected
     ^/
    String jsmacros_getTab();

    /^*
     * Returns the search text of the selected tab.
     *
     * @return the search text, or an empty string when no tab is selected or search is unavailable
     ^/
    String jsmacros_getSearch();

    /^*
     * Returns the sort order of the friends tab.
     *
     * @return {@code "presence"}, {@code "alphabetical"}, or {@code null} for the requests tab
     ^/
    String jsmacros_getSort();

}
*///?}
