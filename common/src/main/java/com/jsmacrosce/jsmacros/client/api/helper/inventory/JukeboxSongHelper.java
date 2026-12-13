package com.jsmacrosce.jsmacros.client.api.helper.inventory;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.api.helper.TextHelper;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;
import net.minecraft.core.Holder;
import net.minecraft.world.item.JukeboxSong;
import org.jetbrains.annotations.Nullable;

/**
 * Describes a jukebox song: its registry id, title, sound event, length and comparator output.
 * Obtain one from a music disc's {@link ItemStackComponentsHelper#getJukeboxPlayable()} or from
 * {@link com.jsmacrosce.jsmacros.client.api.classes.RegistryHelper#getJukeboxSong(String)}.
 * <pre>
 * const player = Player.getPlayer();
 * if (player !== null) {
 *   const song = player.getMainHand().getComponents().getJukeboxPlayable();
 *   if (song !== null) {
 *     Chat.log(`${song.getId()} lasts ${song.getLengthSeconds()} seconds`);
 *   }
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Items/Enchantments")
public final class JukeboxSongHelper extends BaseHelper<Holder<JukeboxSong>> {

    @DocletIgnore
    public JukeboxSongHelper(Holder<JukeboxSong> base) {
        super(base);
    }

    /**
     * Gets the song's registry id.
     *
     * @return the song id, or {@code null} for an inline song without a registry key
     */
    @Nullable
    @DocletReplaceReturn("JukeboxSongId | null")
    public String getId() {
        //? if >=1.21.11 {
        /*return base.unwrapKey().map(key -> key.identifier().toString()).orElse(null);
        *///?} else {
        return base.unwrapKey().map(key -> key.location().toString()).orElse(null);
        //?}
    }

    /**
     * Gets the display title, a translatable component supplied by the data pack.
     *
     * @return the song title
     */
    public TextHelper getDescription() {
        return TextHelper.wrap(base.value().description());
    }

    /**
     * Gets the registered sound event played for this song.
     *
     * @return the sound event id, or {@code null} if the sound has no registry key
     */
    @Nullable
    @DocletReplaceReturn("SoundId | null")
    public String getSoundEventId() {
        //? if >=1.21.11 {
        /*return base.value().soundEvent().unwrapKey().map(key -> key.identifier().toString()).orElse(null);
        *///?} else {
        return base.value().soundEvent().unwrapKey().map(key -> key.location().toString()).orElse(null);
        //?}
    }

    /**
     * Gets the song length configured by the data pack.
     *
     * @return the length in seconds
     */
    public float getLengthSeconds() {
        return base.value().lengthInSeconds();
    }

    /**
     * Gets the audio length rounded up to whole ticks. This is not the delay until the jukebox
     * stops: Minecraft adds 20 ticks of end padding before sending the stop notification. Use the
     * {@code STOP} event from {@code JukeboxPlayback} for the actual stop.
     *
     * @return the audio length in ticks
     */
    public int getLengthTicks() {
        return base.value().lengthInTicks();
    }

    /**
     * Gets the comparator signal strength produced while the song plays.
     *
     * @return the comparator output in the range {@code [0, 15]}
     */
    public int getComparatorOutput() {
        return base.value().comparatorOutput();
    }

    /**
     * Gets a diagnostic label containing the song's registry id.
     *
     * @return the diagnostic label
     */
    @Override
    public String toString() {
        return String.format("JukeboxSongHelper:{\"id\": \"%s\"}", getId());
    }

}
