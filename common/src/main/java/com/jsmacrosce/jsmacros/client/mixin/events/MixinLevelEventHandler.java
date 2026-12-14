package com.jsmacrosce.jsmacros.client.mixin.events;

import com.jsmacrosce.doclet.DocletIgnore;

import com.jsmacrosce.jsmacros.client.api.event.impl.world.EventJukeboxPlayback;
import net.minecraft.client.renderer.LevelEventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.item.JukeboxSong;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

/**
 * Tracks jukebox notifications for one client level. The handler owns its map, so a position from
 * an earlier dimension cannot be mistaken for the current dimension. Starting a replacement song
 * at an occupied position overwrites the remembered song without emitting a separate stop, which
 * matches the client handler's own replacement behavior.
 */
@Mixin(LevelEventHandler.class)
@DocletIgnore
public class MixinLevelEventHandler {
    @Unique
    private Map<BlockPos, String> jsmacros$jukeboxSongs = new HashMap<>();

    @Inject(method = "playJukeboxSong", at = @At("TAIL"))
    private void jsmacros$onJukeboxPlay(Holder<JukeboxSong> songHolder, BlockPos pos, CallbackInfo ci) {
        BlockPos immutablePos = pos.immutable();
        String songId = songHolder.unwrapKey()
                //? if >=1.21.11 {
                /*.map(resourceKey -> resourceKey.identifier().toString())
                *///?} else {
                .map(resourceKey -> resourceKey.location().toString())
                //?}
                .orElse(null);
        jsmacros$jukeboxSongs.put(immutablePos, songId);
        new EventJukeboxPlayback("START", immutablePos, songId).trigger();
    }

    @Inject(method = "stopJukeboxSongAndNotifyNearby", at = @At("TAIL"))
    private void jsmacros$onJukeboxStop(BlockPos pos, CallbackInfo ci) {
        BlockPos immutablePos = pos.immutable();
        String songId = jsmacros$jukeboxSongs.remove(immutablePos);
        new EventJukeboxPlayback("STOP", immutablePos, songId).trigger();
    }
}
