package com.jsmacrosce.jsmacros.client.mixin.events;

import com.jsmacrosce.jsmacros.client.util.SignCompat;
//? if >=26.3 {
/*import net.minecraft.world.level.block.entity.SignTextSlot;
*///?}

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.jsmacrosce.jsmacros.api.PlayerInput;
import com.jsmacrosce.jsmacros.client.api.event.impl.inventory.EventDropSlot;
import com.jsmacrosce.jsmacros.client.api.event.impl.player.EventAirChange;
import com.jsmacrosce.jsmacros.client.api.event.impl.player.EventEXPChange;
import com.jsmacrosce.jsmacros.client.api.event.impl.player.EventRiding;
import com.jsmacrosce.jsmacros.client.api.event.impl.player.EventSignEdit;
import com.jsmacrosce.jsmacros.client.movement.MovementQueue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Mixin(LocalPlayer.class)
abstract class MixinClientPlayerEntity extends AbstractClientPlayer {

    @Shadow
    public ClientInput input;
    @Shadow
    @Final
    public ClientPacketListener connection;
    @Shadow
    @Final
    protected Minecraft minecraft;

    // IGNORE
    public MixinClientPlayerEntity(ClientLevel world, GameProfile profile) {
        super(world, profile);
    }

    @Shadow
    public abstract boolean isMovingSlowly();

    @Override
    public void setAirSupply(int air) {
        if (air % 20 == 0) {
            new EventAirChange(air).trigger();
        }
        super.setAirSupply(air);
    }

    @Inject(at = @At("HEAD"), method = "setExperienceValues")
    public void onSetExperience(float progress, int total, int level, CallbackInfo info) {
        new EventEXPChange(progress, total, level, this.experienceProgress, this.totalExperience, this.experienceLevel).trigger();
    }

    @Inject(at = @At("HEAD"), method = "openTextEdit", cancellable = true)
    //? if >=26.3 {
    /*public void onOpenEditSignScreen(SignBlockEntity sign, SignTextSlot slot, CallbackInfo ci) {
        boolean front = slot == SignTextSlot.FRONT;
    *///?} else {
    public void onOpenEditSignScreen(SignBlockEntity sign, boolean front, CallbackInfo ci) {
    //?}
        var originalLines = SignCompat.messages(sign, front, minecraft.isTextFilteringEnabled());

        final EventSignEdit event = new EventSignEdit(new ArrayList<>(originalLines),
                sign.getBlockPos().getX(), sign.getBlockPos().getY(), sign.getBlockPos().getZ(), front);
        event.trigger();

        // Cleanup sign edit result, null or lines != 4 need to be fixed. Copy a full-size list so a
        // listener-supplied immutable list is never written to.
        List<String> signText = event.getSignTextForDispatch();
        List<String> lines = signText != null && signText.size() == 4 ? new ArrayList<>(signText) : null;
        if (lines == null) lines = Arrays.asList("", "", "", "");
        if (signText != null) {
            for (int i = 0; i < Math.min(4, signText.size()); i++) {
                lines.set(i, signText.get(i));
            }
        }

        // Replace text only if needed
        if (!Objects.equals(originalLines, lines)) {
            SignCompat.setMessages(sign, front, lines);
        }

        // Cancel only if needed
        if (event.shouldCloseScreen() || event.isCanceled()) {
            connection.send(SignCompat.update(sign, front, lines));
            ci.cancel();
        }
    }

    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/tutorial/Tutorial;onInput(Lnet/minecraft/client/player/ClientInput;)V"))
    public void overwriteInputs(CallbackInfo ci) {
        PlayerInput moveInput = MovementQueue.tick(minecraft.player);
        if (moveInput == null) {
            return;
        }
        this.setYRot(moveInput.yaw);
        this.setXRot(moveInput.pitch);
        // Replicates KeyboardInput#tick
        this.input.keyPresses = new Input(
                moveInput.movementForward > 0,
                moveInput.movementForward < 0,
                moveInput.movementSideways > 0,
                moveInput.movementSideways < 0,
                moveInput.jumping,
                moveInput.sneaking,
                moveInput.sprinting
        );
        var plIn = this.input.keyPresses;
        float f = KeyboardInput.calculateImpulse(plIn.forward(), plIn.backward());
        float g = KeyboardInput.calculateImpulse(plIn.left(), plIn.right());
        this.input.moveVector = new Vec2(g, f).normalized();
    }

    @Inject(method = "startRiding", at = @At(value = "RETURN", ordinal = 1))
    public void onStartRiding(Entity entity, boolean force,
                              //? if >1.21.8 {
            /*boolean sendEventAndTriggers,
                              *///?}
                              CallbackInfoReturnable<Boolean> cir) {
        new EventRiding(true, entity).trigger();
    }

    @Inject(method = "removeVehicle", at = @At("HEAD"))
    public void onStopRiding(CallbackInfo ci) {
        if (this.getVehicle() != null) {
            new EventRiding(false, this.getVehicle()).trigger();
        }
    }

    //? if <26.3 {
    @Inject(method = "drop", at = @At("HEAD"), cancellable = true)
    public void onDropSelected(boolean entireStack, CallbackInfoReturnable<Boolean> cir) {
        int selectedHotbarIndex = getInventory().getSelectedSlot();
        EventDropSlot event = new EventDropSlot(null, 36 + selectedHotbarIndex, entireStack);
        event.trigger();
        if (event.isCanceled()) {
            cir.setReturnValue(false);
        }
    }
    //?}

}
