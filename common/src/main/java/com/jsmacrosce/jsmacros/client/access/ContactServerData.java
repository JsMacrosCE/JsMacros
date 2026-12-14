package com.jsmacrosce.jsmacros.client.access;

import com.jsmacrosce.doclet.DocletIgnore;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * Per-entry server contact details captured from a status response. The ping writes these onto
 * the {@code ServerData} instance used for that request, so concurrent pings keep separate
 * values.
 */
@ApiStatus.Internal
@DocletIgnore
public interface ContactServerData {

    /**
     * Gets the contact details from the latest status response, or {@code null} when none were
     * sent.
     *
     * @return the contact details, or {@code null}
     */
    @Nullable
    String jsmacros$getContactDetails();

    /**
     * Records the contact details from a status response.
     *
     * @param contactDetails the contact details, or {@code null} when absent
     */
    void jsmacros$setContactDetails(@Nullable String contactDetails);

}
