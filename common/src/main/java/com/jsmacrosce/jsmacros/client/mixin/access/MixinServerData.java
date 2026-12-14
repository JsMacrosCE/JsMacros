package com.jsmacrosce.jsmacros.client.mixin.access;

//? if >=26.4 {
/*import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.access.ContactServerData;
import net.minecraft.client.multiplayer.ServerData;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ServerData.class)
@ApiStatus.Internal
@DocletIgnore
public abstract class MixinServerData implements ContactServerData {

    @Unique
    @Nullable
    private volatile String jsmacros$contactDetails;

    @Override
    @Nullable
    public String jsmacros$getContactDetails() {
        return jsmacros$contactDetails;
    }

    @Override
    public void jsmacros$setContactDetails(@Nullable String contactDetails) {
        this.jsmacros$contactDetails = contactDetails;
    }

}
*///?}
