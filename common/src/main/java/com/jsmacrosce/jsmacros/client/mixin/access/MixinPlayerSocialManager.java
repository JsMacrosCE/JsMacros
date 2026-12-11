package com.jsmacrosce.jsmacros.client.mixin.access;

import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.access.IPlayerSocialManager;
import com.mojang.authlib.minecraft.UserApiService;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import org.jetbrains.annotations.ApiStatus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Mixin(PlayerSocialManager.class)
@ApiStatus.Internal
@DocletIgnore
public class MixinPlayerSocialManager implements IPlayerSocialManager {

    @Shadow
    private boolean onlineMode;

    @Shadow
    private CompletableFuture<?> pendingBlockListRefresh;

    @Shadow
    @Final
    private UserApiService service;

    @Override
    public boolean jsmacros_isBlockListReady() {
        return !onlineMode || pendingBlockListRefresh.isDone();
    }

    @Override
    public boolean jsmacros_isBlockedNow(UUID id) {
        return onlineMode && pendingBlockListRefresh.isDone() && service.isBlockedPlayer(id);
    }

}
