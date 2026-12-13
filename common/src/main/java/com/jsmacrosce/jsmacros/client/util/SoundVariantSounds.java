package com.jsmacrosce.jsmacros.client.util;

import com.jsmacrosce.doclet.DocletIgnore;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.ApiStatus;

import java.util.Map;
import java.util.Optional;

/**
 * Builds the role-to-sound-id maps returned by animal sound-variant helpers. Sound fields are
 * required holders in 26.1-26.3 and optional holders from 26.4.
 */
@ApiStatus.Internal
@DocletIgnore
public final class SoundVariantSounds {
    private SoundVariantSounds() {
    }

    /**
     * Records a sound that the variant data always supplies.
     *
     * @param sounds map being built
     * @param role script-facing role name
     * @param sound the configured sound
     */
    public static void put(Map<String, String> sounds, String role, Holder<SoundEvent> sound) {
        String id = sound.unwrapKey()
                //? if >=1.21.11 {
                /*.map(key -> key.identifier().toString())
                *///?} else {
                .map(key -> key.location().toString())
                //?}
                .orElseGet(() -> sound.value().location().toString());
        sounds.put(role, id);
    }

    /**
     * Records a sound only when the variant configures an override for it.
     *
     * @param sounds map being built
     * @param role script-facing role name
     * @param sound the configured sound, or an empty optional
     */
    public static void put(Map<String, String> sounds, String role, Optional<Holder<SoundEvent>> sound) {
        sound.ifPresent(value -> put(sounds, role, value));
    }
}
