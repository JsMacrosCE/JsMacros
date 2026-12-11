package com.jsmacrosce.jsmacros.client.mixin.access;

//? if >=26.4 {
/*import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.access.IFriendsListFilter;
import net.minecraft.client.gui.screens.friends.FriendsListFilter;
import org.jetbrains.annotations.ApiStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(FriendsListFilter.class)
@ApiStatus.Internal
@DocletIgnore
public class MixinFriendsListFilter implements IFriendsListFilter {

    @Shadow
    private String filter;

    @Override
    public String jsmacros_getFilter() {
        return filter;
    }

}
*///?}
