package com.jsmacrosce.jsmacros.client.mixin.access;

import com.jsmacrosce.doclet.DocletIgnore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.jsmacrosce.jsmacros.client.JsMacrosClient;
import com.jsmacrosce.jsmacros.client.access.IInventory;
import com.jsmacrosce.jsmacros.client.config.ClientConfigV2;
import org.jetbrains.annotations.ApiStatus;
//? if >=26.4 {
/*import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.ContainerInput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.gen.Invoker;
import java.util.List;
*///?}

@ApiStatus.Internal
@DocletIgnore
@Mixin(AbstractContainerScreen.class)
public abstract class MixinHandledScreen<T extends AbstractContainerMenu> extends Screen implements IInventory {

    protected MixinHandledScreen(Component title) {
        super(title);
    }

    //? if >=26.4 {
    /*@Shadow @Final
    private List<SlotGroup> slotGroups;

    @Override
    @Invoker("slotClicked")
    public abstract void jsmacros$slotClicked(@Nullable SlotWidget widget, int slotId, int button, ContainerInput input);
    *///?} else {
    @Shadow
    private Slot getHoveredSlot(double x, double y) {
        return null;
    }
    //?}

    @Shadow
    @Final
    protected T menu;

    @Shadow
    protected int leftPos;

    @Shadow
    protected int topPos;

    @Override
    public int jsmacros$getX() {
        return leftPos;
    }

    @Override
    public int jsmacros$getY() {
        return topPos;
    }

    //? if >=26.4 {
    /*@Override
    public List<SlotGroup> jsmacros_getSlotGroups() {
        return slotGroups;
    }
    *///?}

    @Override
    public Slot jsmacros_getSlotUnder(double x, double y) {
        // Test the pointer position even when keyboard navigation owns focus.
        //? if >=26.4 {
        /*for (SlotGroup group : slotGroups) {
            for (SlotWidget widget : group.children()) {
                if (widget.isActive() && x >= widget.getX() && x < widget.getRight()
                        && y >= widget.getY() && y < widget.getBottom()) {
                    return widget.slot();
                }
            }
        }
        return null;
        *///?} else {
        return getHoveredSlot(x, y);
        //?}
    }

    //? if <26.4 {
    //? if >=26.1 {
    /*@Inject(method = "extractSlot", at = @At("TAIL"))
    private void onDrawSlot(GuiGraphicsExtractor guiGraphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
    *///? } else if >=1.21.11 {
    /*@Inject(method = "renderSlot", at = @At("TAIL"))
    private void onDrawSlot(GuiGraphics guiGraphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
    *///? } else {
    @Inject(method = "renderSlot", at = @At("TAIL"))
    private void onDrawSlot(GuiGraphics guiGraphics, Slot slot, CallbackInfo ci) {
    //? }
        if (!JsMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).showSlotIndexes) return;

        if (!slot.isActive()) return;

        int index = menu.slots.indexOf(slot);
        //? if >=26.1 {
        /*guiGraphics.text(Minecraft.getInstance().font, String.valueOf(index), slot.x, slot.y, 0xCCFFFFFF, false);
        *///? } else {
        guiGraphics.drawString(Minecraft.getInstance().font, String.valueOf(index), slot.x, slot.y, 0xCCFFFFFF, false);
        //? }
    }
    //?}

}
