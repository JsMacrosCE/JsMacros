package com.jsmacrosce.jsmacros.client.mixin.access;

import com.jsmacrosce.doclet.DocletIgnore;

//? if >=26.4 {
/*import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen.SignLineEditBox;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
*///?} else {
import net.minecraft.client.gui.font.TextFieldHelper;
import org.jetbrains.annotations.Nullable;
//?}
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.SignText;
import org.jetbrains.annotations.ApiStatus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.jsmacrosce.jsmacros.client.access.ISignEditScreen;

@Mixin(AbstractSignEditScreen.class)
@ApiStatus.Internal
@DocletIgnore
//? if >=26.4 {
/*public abstract class MixinSignEditScreen extends Screen implements ISignEditScreen {
    protected MixinSignEditScreen(Component title) {
        super(title);
    }
*///?} else {
public abstract class MixinSignEditScreen implements ISignEditScreen {
//?}

    @Shadow
    @Final
    private String[] messages;

//    @Shadow
//    @Final
//    private SignBlockEntity blockEntity;
//
//    @Shadow
//    @Final
//    private boolean front;

    //? if >=26.4 {
    /*@Shadow
    @Final
    private SignLineEditBox[] signLines;

    *///?}

    //? if >=26.3 {
    /*@Shadow
    @Final
    private SignText.Mutable text;
    *///?} else {
    @Shadow
    private SignText text;
    //?}

    //? if <26.4 {
    @Shadow
    @Nullable
    private TextFieldHelper signField;

    @Shadow
    private int line;
    //?}

    @Override
    public void jsmacros_setLine(int line, String text) {
        if (line < 0 || line >= this.messages.length) {
            throw new IndexOutOfBoundsException("Line index out of bounds: " + line);
        }

        // Seed the message so the 26.4 responder sees no change and leaves the block entity alone.
        //? if >=26.4 {
        /*EditBox editor = this.signLines[line];
        String message = text == null ? "" : text;
        if (message.length() > ServerboundSignUpdatePacket.MAX_STRING_LENGTH) {
            message = message.substring(0, ServerboundSignUpdatePacket.MAX_STRING_LENGTH);
        }
        this.messages[line] = message;
        if (editor != null) {
            int cursor = editor.getCursorPosition();
            int selection = editor.highlightPos;
            editor.setValue(message);
            editor.setHighlightPos(selection);
            editor.moveCursorTo(cursor, true);
            this.messages[line] = editor.getValue();
        }
        this.text.setLine(line, Component.literal(this.messages[line]));
        *///?} else if >=26.3 {
        /*this.messages[line] = text;
        this.text.setLine(line, Component.nullToEmpty(text));
        *///?} else {
        this.messages[line] = text;
        this.text = this.text.setMessage(line, Component.nullToEmpty(text)); // gui visual
        //?}
        // TODO: On sodium, this needs to be called on the main thread
        // this.blockEntity.setText(this.text, this.front); // block visual
    }

    @Override
    public void jsmacros_fixSelection() {
        //? if >=26.4 {
        /*if (getFocused() instanceof SignLineEditBox editor) {
            editor.moveCursorToEnd(false);
        }
        *///?} else {
        int pos = this.messages[this.line].length() + 1;
        if (this.signField != null) this.signField.setCursorPos(pos, false);
        //?}
    }

}
