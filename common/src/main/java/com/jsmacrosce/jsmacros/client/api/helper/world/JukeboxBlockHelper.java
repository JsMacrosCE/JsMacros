package com.jsmacrosce.jsmacros.client.api.helper.world;

import com.jsmacrosce.doclet.DocletCategory;
import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.core.helpers.BaseHelper;

//? if >=26.4 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
*///?}
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Reads the state of a jukebox block. On Minecraft 26.4 and later, the playlist methods also
 * inspect the block above the jukebox and its playlist-mode flag.
 * <p>
 * This reports the synchronized block state, not the playing song or its timer. Use the
 * {@code JukeboxPlayback} event for song start and stop, and on 26.4 and later use
 * {@code Inventories.Jukebox} for the next disc in an open playlist. Insert or eject discs with
 * normal block interaction so the server performs the change.
 * <pre>
 * const jukebox = World.getJukeboxBlock(10, 64, -10);
 * if (jukebox !== null) {
 *   Chat.log(`record: ${jukebox.hasRecord()}`);
 * }
 * </pre>
 *
 * @since 2.4.0
 */
@DocletCategory("Misc Helpers")
@SuppressWarnings("unused")
public class JukeboxBlockHelper extends BaseHelper<BlockState> {
    private final BlockPos pos;
    private final BlockEntity blockEntity;
    //? if >=26.4 {
    /*@Nullable
    private final ClientLevel level;
    *///?}

    /**
     * Wraps a jukebox state and position. The block entity may be absent on the client even when
     * the state is present.
     *
     * @param base the jukebox block state
     * @param blockEntity the block entity at the same position, or {@code null}
     * @param pos the jukebox position
     */
    public JukeboxBlockHelper(BlockState base, @Nullable BlockEntity blockEntity, BlockPos pos) {
        this(base, blockEntity, pos,
                blockEntity != null && blockEntity.getLevel() instanceof ClientLevel clientLevel ? clientLevel : null);
    }

    @DocletIgnore
    public JukeboxBlockHelper(BlockState base, @Nullable BlockEntity blockEntity, BlockPos pos, @Nullable ClientLevel level) {
        super(base);
        this.pos = pos;
        this.blockEntity = blockEntity;
        //? if >=26.4 {
        /*this.level = level;
        *///?}
    }

    /**
     * Gets the jukebox position.
     *
     * @return the block position
     */
    public BlockPosHelper getBlockPos() {
        return new BlockPosHelper(pos);
    }

    /**
     * Reports whether the block state says a record is present. This flag is synchronized
     * separately from the block entity, so it remains useful when the record item is unavailable.
     *
     * @return {@code true} if the jukebox holds a record
     */
    public boolean hasRecord() {
        return base.getValue(JukeboxBlock.HAS_RECORD);
    }

    //? if >=26.4 {
    /*/^*
     * Gets the block state's playlist-mode flag.
     *
     * @return {@code true} if playlist mode is set
     ^/
    public boolean isPlaylistMode() {
        return base.getValue(JukeboxBlock.PLAYLIST_MODE);
    }

    /^*
     * Reports whether the block above satisfies Minecraft's playlist rule: it must be in
     * {@code #minecraft:jukebox_containers} and have a container block entity, and a double chest
     * is rejected. Data packs can add blocks to the tag. Returns {@code false} after a dimension
     * change because the captured level is no longer current.
     *
     * @return {@code true} if a valid playlist container is above the jukebox in the captured level
     ^/
    public boolean hasPlaylistContainer() {
        ClientLevel currentLevel = Minecraft.getInstance().level;
        return level != null && level == currentLevel
                && JukeboxBlockEntity.isInPlaylistMode(level, pos);
    }

    /^*
     * Gets the position of the block above the jukebox, which is the playlist container position
     * when playlist mode is active.
     *
     * @return the block position directly above the jukebox
     ^/
    public BlockPosHelper getPlaylistContainerPos() {
        return new BlockPosHelper(pos.above());
    }
    *///?}

    /**
     * Gets the captured block entity, or {@code null} if the client has none. Its record item and
     * song timer are not kept in sync by a dedicated packet, so do not use it to track the playing
     * disc.
     *
     * @return the raw block entity, or {@code null}
     */
    @Nullable
    public BlockEntity getRawBlockEntity() {
        return blockEntity;
    }

    /**
     * Gets a diagnostic label containing the stored block coordinates.
     *
     * @return the diagnostic label
     */
    @Override
    public String toString() {
        return String.format("JukeboxBlockHelper:{\"x\": %d, \"y\": %d, \"z\": %d}", pos.getX(), pos.getY(), pos.getZ());
    }

}
