package com.jsmacrosce.jsmacros.client.access;

import com.jsmacrosce.doclet.DocletIgnore;
import org.jetbrains.annotations.ApiStatus;

import java.util.UUID;

/**
 * Mixin-backed, non-blocking reads of the client's account block list. This is an access
 * interface, not a script-facing type.
 */
@ApiStatus.Internal
@DocletIgnore
public interface IPlayerSocialManager {

    /**
     * Reports whether the cached block list can answer a query without waiting for its refresh.
     *
     * @return {@code true} when online mode is off or the refresh has finished
     */
    boolean jsmacros_isBlockListReady();

    /**
     * Tests the cached block list without joining its refresh future.
     *
     * @param id player UUID
     * @return {@code true} when online mode is on, the refresh has finished, and the player is blocked
     */
    boolean jsmacros_isBlockedNow(UUID id);

}
