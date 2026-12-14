package com.jsmacrosce.jsmacros.client.gui.settings.settingcontainer;

import com.jsmacrosce.doclet.DocletIgnore;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import com.jsmacrosce.jsmacros.client.gui.settings.SettingsOverlay;
import com.jsmacrosce.wagyourgui.BaseScreen;
import com.jsmacrosce.wagyourgui.containers.MultiElementContainer;
import com.jsmacrosce.wagyourgui.elements.Button;
import com.jsmacrosce.wagyourgui.elements.Scrollbar;
import com.jsmacrosce.wagyourgui.overlays.SelectorDropdownOverlay;
import com.jsmacrosce.wagyourgui.overlays.TextPrompt;

import java.lang.reflect.InvocationTargetException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Edits a {@link List} of strings as a removable set of rows. The list is changed in place, so the
 * configuration manager persists it with the rest of the settings when the overlay closes.
 * When the option supplies choices, additions are picked from those choices; otherwise a text
 * prompt accepts an arbitrary value.
 */
@DocletIgnore
public class StringListSetting extends AbstractSettingContainer {
    public SettingsOverlay.SettingField<List<String>> setting;
    public FormattedCharSequence settingName;
    public final Map<String, StringEntry> entries = new LinkedHashMap<>();
    public int topScroll = 0;
    public int totalHeight = 0;

    public StringListSetting(int x, int y, int width, int height, Font textRenderer, SettingsOverlay parent, String[] group) {
        super(x, y, width, height, textRenderer, parent, group);
    }

    @Override
    public void init() {
        super.init();
        scroll = addRenderableWidget(new Scrollbar(x + width - 10, y + 12, 10, height - 12, 0, 0xFF000000, 0xFFFFFFFF, 2, this::onScrollbar));
        addRenderableWidget(new Button(x, y, 40, 10, textRenderer, 0, 0xFF000000, 0x7FFFFFFF, 0xFFFFFFFF, Component.translatable("jsmacrosce.add"), (btn) -> addValue()));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void addValue() {
        List<String> values;
        try {
            values = setting.get();
        } catch (IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
            return;
        }
        List<String> options = List.of();
        try {
            List<?> supplied = setting.getOptions();
            if (supplied != null) {
                options = ((List<String>) (List) supplied).stream().filter(e -> !values.contains(e)).collect(Collectors.toList());
            }
        } catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
            e.printStackTrace();
        }
        if (!options.isEmpty()) {
            List<String> choices = options;
            int dropdownHeight = Math.min(choices.size() * (textRenderer.lineHeight + 1) + 4, Math.max(textRenderer.lineHeight + 4, height - 12));
            openOverlay(new SelectorDropdownOverlay(x, y + 10, width / 2, dropdownHeight, choices.stream().map(Component::literal).collect(Collectors.toList()), textRenderer, getFirstOverlayParent(), (i) -> addField(choices.get(i))));
            return;
        }
        openOverlay(new TextPrompt(x + width / 4, y + height / 4, width / 2, height / 2, textRenderer, Component.translatable("jsmacrosce.setvalue"), "", getFirstOverlayParent(), this::addField));
    }

    public void addField(String value) {
        if (value.isEmpty() || entries.containsKey(value)) {
            return;
        }
        try {
            List<String> values = setting.get();
            if (!values.contains(value)) {
                values.add(value);
            }
        } catch (IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
            return;
        }
        StringEntry entry = new StringEntry(x, y + 12 + totalHeight - topScroll, width - 12, textRenderer, this, value);
        entries.put(value, entry);
        totalHeight += entry.height;
        updateScroll();
    }

    public void removeField(String value) {
        try {
            setting.get().remove(value);
        } catch (IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
            return;
        }
        StringEntry entry = entries.remove(value);
        if (entry == null) {
            return;
        }
        entry.getButtons().forEach(this::removeWidget);
        totalHeight -= entry.height;
        updateScroll();
    }

    private void updateScroll() {
        scroll.setScrollPages(totalHeight / (double) height);
        if (scroll.active) {
            scroll.scrollToPercent(0);
        } else {
            onScrollbar(0);
        }
    }

    public void onScrollbar(double pages) {
        topScroll = (int) (pages * height);
        int currentHeight = 0;
        int x = this.x + 1;
        int width = this.width - 12;
        for (StringEntry entry : entries.values()) {
            entry.setPos(x, y + 12 + currentHeight - topScroll, width, entry.height);
            entry.setVisible(entry.y >= y + 12 && entry.y + entry.height <= y + this.height + 2);
            currentHeight += entry.height;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addSetting(SettingsOverlay.SettingField<?> setting) {
        this.setting = (SettingsOverlay.SettingField<List<String>>) setting;
        this.settingName = BaseScreen.trimmed(textRenderer, Component.translatable(setting.option.translationKey()), width - 40);
        entries.values().forEach(entry -> entry.getButtons().forEach(this::removeWidget));
        entries.clear();
        totalHeight = 0;
        try {
            for (String value : this.setting.get()) {
                addField(value);
            }
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
        updateScroll();
    }

    @Override
    //? if >=26.1 {
    /*public void extractRenderState(final GuiGraphicsExtractor drawContext, int mouseX, int mouseY, final float delta) {
    *///? } else {
    public void render(final GuiGraphics drawContext, int mouseX, int mouseY, final float delta) {
    //? }
        //? if >=26.1 {
        /*drawContext.text(textRenderer, settingName, (int) (x + width / 2F - textRenderer.width(settingName) / 2F + 20), y + 1, 0xFFFFFFFF, false);
        *///? } else {
        drawContext.drawString(textRenderer, settingName, (int) (x + width / 2F - textRenderer.width(settingName) / 2F + 20), y + 1, 0xFFFFFFFF, false);
        //? }
        drawContext.fill(x, y + 10, x + width, y + 11, 0xFFFFFFFF);
        // Entries are plain text plus a remove button, so draw their labels here; only the buttons
        // are registered widgets and rendered by the overlay.
        //? if >=26.1 {
        /*for (StringEntry entry : entries.values()) {
            if (entry.getVisible()) {
                entry.extractRenderState(drawContext, mouseX, mouseY, delta);
            }
        }
        *///? } else {
        for (StringEntry entry : entries.values()) {
            if (entry.getVisible()) {
                entry.render(drawContext, mouseX, mouseY, delta);
            }
        }
        //? }
    }

    public static class StringEntry extends MultiElementContainer<StringListSetting> {
        protected final String value;

        public StringEntry(int x, int y, int width, Font textRenderer, StringListSetting parent, String value) {
            super(x, y, width, textRenderer.lineHeight + 2, textRenderer, parent);
            this.value = value;
            init();
        }

        @Override
        public void init() {
            super.init();
            addRenderableWidget(new Button(x + width - height, y, height, height, textRenderer, 0, 0xFF000000, 0x7FFFFFFF, 0xFFFFFFFF, Component.literal("X"), (btn) -> parent.removeField(value)));
        }

        @Override
        public void setPos(int x, int y, int width, int height) {
            super.setPos(x, y, width, height);
            for (AbstractWidget btn : buttons) {
                btn.setY(y);
            }
        }

        @Override
        //? if >=26.1 {
        /*public void extractRenderState(final GuiGraphicsExtractor drawContext, int mouseX, int mouseY, final float delta) {
        *///? } else {
        public void render(final GuiGraphics drawContext, int mouseX, int mouseY, final float delta) {
        //? }
            //? if >=26.1 {
            /*drawContext.text(textRenderer, BaseScreen.trimmed(textRenderer, Component.literal(value), width - height - 4), x + 2, y + 2, 0xFFFFFFFF, false);
            *///? } else {
            drawContext.drawString(textRenderer, BaseScreen.trimmed(textRenderer, Component.literal(value), width - height - 4), x + 2, y + 2, 0xFFFFFFFF, false);
            //? }
        }

    }

}
