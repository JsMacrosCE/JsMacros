package com.jsmacrosce.jsmacros.client.mixin.access;

//? if >=26.4 {
/*import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.client.JsMacrosClient;
import com.jsmacrosce.jsmacros.client.config.ClientConfigV2;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import org.jetbrains.annotations.ApiStatus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(SlotGroup.class)
@ApiStatus.Internal
@DocletIgnore
public abstract class MixinSlotGroup {
    @Shadow @Final
    private List<SlotWidget> slots;

    @Inject(method = "extractWidgetRenderState", at = @At("TAIL"))
    private void jsmacros_drawSlotIndexes(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!JsMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).showSlotIndexes) return;

        var font = Minecraft.getInstance().font;
        for (SlotWidget widget : slots) {
            if (widget.isVisible() && widget.slot().isActive()) {
                graphics.text(font, Integer.toString(widget.slot().index), widget.getX() + 1, widget.getY() + 1, 0xCCFFFFFF, false);
            }
        }
    }
}
*///?}
