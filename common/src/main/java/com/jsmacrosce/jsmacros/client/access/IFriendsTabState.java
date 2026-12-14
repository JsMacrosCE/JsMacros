package com.jsmacrosce.jsmacros.client.access;

//? if >=26.2 {
/*import com.jsmacrosce.doclet.DocletIgnore;
import org.jetbrains.annotations.ApiStatus;

/^*
 * Mixin-backed view of the search and sort state owned by one Friends List tab. The concrete tab
 * classes are package-private, so the screen exposes them through this interface. This is an
 * access interface, not a script-facing type.
 ^/
@ApiStatus.Internal
@DocletIgnore
public interface IFriendsTabState {

    /^*
     * Returns the stable tab name.
     *
     * @return {@code "friends"} or {@code "requests"}
     ^/
    String jsmacros_getTabName();

    /^*
     * Returns the tab's search text.
     *
     * @return the current filter text
     ^/
    String jsmacros_getSearch();

    /^*
     * Returns the tab's sort order when it has one.
     *
     * @return {@code "presence"}, {@code "alphabetical"}, or {@code null} for a tab without sorting
     ^/
    String jsmacros_getSort();

}
*///?}
