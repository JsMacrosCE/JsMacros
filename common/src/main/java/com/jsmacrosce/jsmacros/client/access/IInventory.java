package com.jsmacrosce.jsmacros.client.access;

import com.jsmacrosce.doclet.DocletIgnore;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;

//? if >=26.4 {
/*import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.ContainerInput;
import org.jetbrains.annotations.Nullable;
*///?}

@ApiStatus.Internal
@DocletIgnore
public interface IInventory {
    int jsmacros$getX();

    int jsmacros$getY();

    Slot jsmacros_getSlotUnder(double x, double y);

    //? if >=26.4 {
    /*List<SlotGroup> jsmacros_getSlotGroups();

    /^*
     * Invokes the screen's own slot-click handler, preserving screen-specific behavior such as
     * creative-inventory clicks and the normal slot-click events.
     ^/
    void jsmacros$slotClicked(@Nullable SlotWidget widget, int slotId, int button, ContainerInput input);
    *///?}

}
