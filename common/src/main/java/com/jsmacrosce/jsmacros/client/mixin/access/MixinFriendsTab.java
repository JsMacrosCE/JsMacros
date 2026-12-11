package com.jsmacrosce.jsmacros.client.mixin.access;

//? if >=26.2 {
/*import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.access.IFriendsTabState;
import org.jetbrains.annotations.ApiStatus;
import org.spongepowered.asm.mixin.Mixin;
*///?}
//? if >=26.4 {
/*
import com.jsmacrosce.jsmacros.client.access.IFriendsListFilter;
import com.jsmacrosce.jsmacros.client.access.IFriendsListOrder;
import net.minecraft.client.gui.screens.friends.FriendsListFilter;
import net.minecraft.client.gui.screens.friends.FriendsListOrder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
*///?}

//? if >=26.2 {
/*@Mixin(targets = "net.minecraft.client.gui.screens.friends.FriendsTab")
@ApiStatus.Internal
@DocletIgnore
public class MixinFriendsTab implements IFriendsTabState {

    //? if >=26.4 {
    /^@Shadow
    @Final
    private FriendsListFilter friendsListFilter;

    @Shadow
    @Final
    private FriendsListOrder friendsListOrder;
    ^///?}

    @Override
    public String jsmacros_getTabName() {
        return "friends";
    }

    @Override
    public String jsmacros_getSearch() {
        //? if >=26.4 {
        /^return ((IFriendsListFilter) friendsListFilter).jsmacros_getFilter();
        ^///?} else {
        return "";
        //?}
    }

    @Override
    public String jsmacros_getSort() {
        //? if >=26.4 {
        /^return ((IFriendsListOrder) friendsListOrder).jsmacros_getSort();
        ^///?} else {
        return null;
        //?}
    }

}
*///?}
