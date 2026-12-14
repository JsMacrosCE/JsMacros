package com.jsmacrosce.jsmacros.client.mixin.access;

//? if >=26.2 {
/*import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.access.IFriendsTabState;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
*///?}
//? if >=26.4 {
/*import com.jsmacrosce.jsmacros.client.access.IFriendsListFilter;
import net.minecraft.client.gui.screens.friends.FriendsListFilter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
*///?}

//? if >=26.2 {
/*@Mixin(targets = "net.minecraft.client.gui.screens.friends.PendingTab")
@ApiStatus.Internal
@DocletIgnore
public class MixinPendingTab implements IFriendsTabState {

    //? if >=26.4 {
    /^@Shadow
    @Final
    private FriendsListFilter friendsListFilter;
    ^///?}

    @Override
    public String jsmacros_getTabName() {
        return "requests";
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
    public @Nullable String jsmacros_getSort() {
        return null;
    }

}
*///?}
