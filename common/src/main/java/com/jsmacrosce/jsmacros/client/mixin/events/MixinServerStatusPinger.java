package com.jsmacrosce.jsmacros.client.mixin.events;

//? if >=26.4 {
/*import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.access.ContactServerData;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.protocol.status.ClientboundStatusResponsePacket;
import org.jetbrains.annotations.ApiStatus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.objectweb.asm.Opcodes;

@Mixin(targets = "net.minecraft.client.multiplayer.ServerStatusPinger$1")
@ApiStatus.Internal
@DocletIgnore
public abstract class MixinServerStatusPinger {

    @Shadow
    @Final
    private ServerData val$data;

    @Inject(
            method = "handleStatusResponse",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/multiplayer/ServerData;motd:Lnet/minecraft/network/chat/Component;",
                    opcode = Opcodes.PUTFIELD
            )
    )
    private void jsmacros$captureContact(ClientboundStatusResponsePacket packet, CallbackInfo ci) {
        if (val$data instanceof ContactServerData data) {
            data.jsmacros$setContactDetails(packet.status().contact().orElse(null));
        }
    }

}
*///?}
