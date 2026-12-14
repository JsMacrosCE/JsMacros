package com.jsmacrosce.jsmacros.client.mixin.access;

import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.access.ISocialInteractionsScreen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

//? if >=26.4 {
/*import com.jsmacrosce.jsmacros.client.access.IFriendsListOrder;
import net.minecraft.client.gui.screens.friends.FriendsListOrder;
import org.spongepowered.asm.mixin.Final;
*///?}

import java.util.Locale;

@Mixin(SocialInteractionsScreen.class)
@ApiStatus.Internal
@DocletIgnore
public class MixinSocialInteractionsScreen implements ISocialInteractionsScreen {

    @Shadow
    @Nullable
    private EditBox searchBox;

    @Shadow
    private SocialInteractionsScreen.Page page;

    //? if >=26.4 {
    /*@Shadow
    @Final
    private FriendsListOrder friendsListOrder;
    *///?}

    @Override
    public String jsmacros_getPage() {
        //? if <26.4 {
        if (page == SocialInteractionsScreen.Page.HIDDEN) return "muted";
        //?}
        return page.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public String jsmacros_getSearch() {
        return searchBox == null ? "" : searchBox.getValue();
    }

    //? if >=26.4 {
    /*@Override
    public String jsmacros_getSort() {
        return ((IFriendsListOrder) friendsListOrder).jsmacros_getSort();
    }
    *///?}

}
