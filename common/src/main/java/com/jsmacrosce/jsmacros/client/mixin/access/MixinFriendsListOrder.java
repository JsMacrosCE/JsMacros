package com.jsmacrosce.jsmacros.client.mixin.access;

//? if >=26.4 {
/*import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.access.IFriendsListOrder;
import net.minecraft.client.gui.screens.friends.FriendsListOrder;
import org.jetbrains.annotations.ApiStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Locale;

@Mixin(FriendsListOrder.class)
@ApiStatus.Internal
@DocletIgnore
public class MixinFriendsListOrder implements IFriendsListOrder {

    @Shadow
    private FriendsListOrder.SortBy sorting;

    @Override
    public String jsmacros_getSort() {
        return sorting.name().toLowerCase(Locale.ROOT);
    }

}
*///?}
