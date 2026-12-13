package com.jsmacrosce.jsmacros.client.mixin.events;

import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.api.event.impl.world.EventServerTransfer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.common.ClientboundTransferPacket;
import org.jetbrains.annotations.ApiStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(ClientCommonPacketListenerImpl.class)
@ApiStatus.Internal
@DocletIgnore
public abstract class MixinClientCommonPacketListener {

    @Inject(method = "handleTransfer", at = @At("TAIL"))
    private void jsmacros$fireServerTransfer(ClientboundTransferPacket packet, CallbackInfo ci) {
        //? if >=26.4 {
        /*Map<String, String> properties = Map.copyOf(packet.properties());
        *///?} else {
        Map<String, String> properties = null;
        //?}
        String host = packet.host();
        int port = packet.port();
        Minecraft.getInstance().schedule(() ->
                new EventServerTransfer(host, port, properties).trigger());
    }

}
