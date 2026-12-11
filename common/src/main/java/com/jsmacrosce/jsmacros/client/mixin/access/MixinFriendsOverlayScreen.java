package com.jsmacrosce.jsmacros.client.mixin.access;

//? if >=26.2 {
/*import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.access.IFriendsOverlayScreen;
import com.jsmacrosce.jsmacros.client.access.IFriendsTabState;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.screens.friends.FriendsOverlayScreen;
import org.jetbrains.annotations.ApiStatus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(FriendsOverlayScreen.class)
@ApiStatus.Internal
@DocletIgnore
public class MixinFriendsOverlayScreen implements IFriendsOverlayScreen {

    @Shadow
    @Final
    private TabManager tabManager;

    @Override
    public String jsmacros_getTab() {
        Tab tab = tabManager.getCurrentTab();
        return tab instanceof IFriendsTabState state ? state.jsmacros_getTabName() : null;
    }

    @Override
    public String jsmacros_getSearch() {
        Tab tab = tabManager.getCurrentTab();
        return tab instanceof IFriendsTabState state ? state.jsmacros_getSearch() : "";
    }

    @Override
    public String jsmacros_getSort() {
        Tab tab = tabManager.getCurrentTab();
        return tab instanceof IFriendsTabState state ? state.jsmacros_getSort() : null;
    }

}
*///?}
