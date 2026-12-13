package com.jsmacrosce.jsmacros.client.api.event.impl.world;

import com.jsmacrosce.doclet.DocletCategory;
import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import com.jsmacrosce.jsmacros.api.math.Pos3D;
import com.jsmacrosce.jsmacros.client.JsMacrosClient;
import com.jsmacrosce.jsmacros.core.event.BaseEvent;
import com.jsmacrosce.jsmacros.core.event.Event;

/**
 * Fires when this client's per-level jukebox handler starts a song or handles an explicit stop.
 * Only clients near enough to receive the notification fire it, so this does not guarantee the
 * sound is audible.
 * <p>
 * A replacement song at the same position does not emit a separate stop: the start replaces the
 * previous song. On a stop, {@link #songId} is the last song observed starting at that position,
 * or {@code null} if this session did not observe the start.
 * <pre>
 * JsMacros.on("JukeboxPlayback", JavaWrapper.methodToJava(function (event) {
 *   Chat.log(`${event.state} ${event.songId ?? "unknown"} at ${event.position}`);
 * }))
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("World")
@Event(value = "JukeboxPlayback")
public class EventJukeboxPlayback extends BaseEvent {
    /**
     * Either {@code "START"} or {@code "STOP"}.
     */
    public final String state;
    /**
     * The jukebox block position.
     */
    public final Pos3D position;
    /**
     * The song registry id, or {@code null} when it cannot be resolved or a stop has no remembered
     * start for that block.
     */
    @Nullable
    public final String songId;

    /**
     * Creates a payload for one observed client jukebox notification. This does not start or stop
     * playback.
     *
     * @param state {@code "START"} or {@code "STOP"}
     * @param pos the jukebox block position
     * @param songId the song id, or {@code null} when unknown
     */
    public EventJukeboxPlayback(String state, BlockPos pos, @Nullable String songId) {
        super(JsMacrosClient.clientCore);
        this.state = state;
        this.position = new Pos3D(pos.getX(), pos.getY(), pos.getZ());
        this.songId = songId;
    }

    /**
     * Gets a diagnostic summary of the notification state, position, and nullable song id. This is
     * not JSON.
     *
     * @return the diagnostic summary
     */
    @Override
    public String toString() {
        return String.format("%s:{\"state\": \"%s\", \"position\": %s, \"songId\": \"%s\"}",
                this.getEventName(), state, position, songId);
    }

}
