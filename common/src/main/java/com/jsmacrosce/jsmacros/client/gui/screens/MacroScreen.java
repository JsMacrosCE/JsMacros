package com.jsmacrosce.jsmacros.client.gui.screens;

import com.mojang.blaze3d.platform.InputConstants;
import com.jsmacrosce.jsmacros.client.api.event.impl.EventKey;
import com.jsmacrosce.jsmacros.client.util.GuiCompat;
import com.jsmacrosce.jsmacros.client.util.InputCompat;
import com.google.common.collect.ImmutableList;
import com.jsmacrosce.doclet.DocletIgnore;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import com.jsmacrosce.jsmacros.client.JsMacrosClient;
import com.jsmacrosce.jsmacros.client.config.ClientConfigV2;
import com.jsmacrosce.jsmacros.client.gui.containers.MacroContainer;
import com.jsmacrosce.jsmacros.client.gui.containers.MacroListTopbar;
import com.jsmacrosce.jsmacros.client.gui.containers.ServiceContainer;
import com.jsmacrosce.jsmacros.client.gui.containers.ServiceListTopbar;
import com.jsmacrosce.jsmacros.client.gui.overlays.AboutOverlay;
import com.jsmacrosce.jsmacros.client.gui.overlays.EventChooser;
import com.jsmacrosce.jsmacros.client.gui.overlays.FileChooser;
import com.jsmacrosce.jsmacros.client.gui.settings.SettingsOverlay;
import com.jsmacrosce.jsmacros.core.config.ScriptTrigger;
import com.jsmacrosce.jsmacros.core.event.BaseListener;
import com.jsmacrosce.jsmacros.core.event.Event;
import com.jsmacrosce.jsmacros.core.event.IEventListener;
import com.jsmacrosce.wagyourgui.BaseScreen;
import com.jsmacrosce.wagyourgui.containers.MultiElementContainer;
import com.jsmacrosce.wagyourgui.elements.Button;
import com.jsmacrosce.wagyourgui.elements.Scrollbar;
import com.jsmacrosce.wagyourgui.overlays.ConfirmOverlay;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

//? if >1.21.8 {
/*import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
*///?}

@DocletIgnore
public class MacroScreen extends BaseScreen {
    public enum Tab {
        KEYS,
        EVENTS,
        SERVICES
    }

    protected Tab tab = Tab.KEYS;
    protected MultiElementContainer<MacroScreen> topbar;
    protected Scrollbar macroScroll;
    protected List<MultiElementContainer<MacroScreen>> macros = new ArrayList<>();
    protected int topScroll;
    protected Button keyScreen;
    protected Button eventScreen;
    protected Button serviceScreen;
    protected Button runningBtn;
    protected Button aboutBtn;

    public MacroScreen(Screen parent) {
        this(parent, Tab.KEYS);
    }

    public MacroScreen(Screen parent, Tab tab) {
        super(Component.translatable("jsmacrosce.title"), parent);
        this.tab = tab;
    }

    @Override
    protected void init() {
        super.init();
        macros.clear();

        keyScreen = this.addRenderableWidget(new Button(0, 0, this.width / 6 - 1, 20, font, 0, 0xFF000000, 0x7FFFFFFF, 0xFFFFFFFF, Component.translatable("jsmacrosce.keys"), btn -> selectTab(Tab.KEYS)));

        eventScreen = this.addRenderableWidget(new Button(this.width / 6 + 1, 0, this.width / 6 - 1, 20, font, 0, 0xFF000000, 0x7FFFFFFF, 0xFFFFFFFF, Component.translatable("jsmacrosce.events"), btn -> selectTab(Tab.EVENTS)));

        serviceScreen = this.addRenderableWidget(new Button(2 * this.width / 6 + 2, 0, this.width / 6 - 1, 20, font, 0, 0xFF000000, 0x7FFFFFFF, 0xFFFFFFFF, Component.translatable("jsmacrosce.services"), btn -> selectTab(Tab.SERVICES)));

        this.addRenderableWidget(new Button(this.width * 5 / 6 + 1, 0, this.width / 6 - 1, 20, font, 0, 0xFF000000, 0x7FFFFFFF, 0xFFFFFFFF, Component.translatable("jsmacrosce.settings"), (btn) -> {
            openOverlay(new SettingsOverlay(this.width / 4, this.height / 4, this.width / 2, this.height / 2, font, this));
        }));

        switch (tab) {
            case KEYS -> keyScreen.setColor(0x4FFFFFFF);
            case EVENTS -> eventScreen.setColor(0x4FFFFFFF);
            case SERVICES -> serviceScreen.setColor(0x4FFFFFFF);
        }

        topbar = createTopbar();

        topScroll = 40;
        macroScroll = this.addRenderableWidget(new Scrollbar(this.width * 23 / 24 - 4, 50, 8, this.height - 75, 0, 0xFF000000, 0xFFFFFFFF, 2, this::onScrollbar));

        runningBtn = this.addRenderableWidget(new Button(0, this.height - 12, this.width / 12, 12, font, 0, 0xFF000000, 0x7FFFFFFF, 0xFFFFFFFF, Component.translatable("jsmacrosce.running"), (btn) -> {
            assert minecraft != null;
            GuiCompat.setScreen(minecraft, new CancelScreen(this));
        }));

        aboutBtn = this.addRenderableWidget(new Button(this.width * 11 / 12, this.height - 12, this.width / 12, 12, font, 0, 0xFF000000, 0x7FFFFFFF, 0xFFFFFFFF, Component.translatable("jsmacrosce.about"), (btn) -> this.openOverlay(new AboutOverlay(this.width / 4, this.height / 4, this.width / 2, this.height / 2, font, this))));

        switch (tab) {
            case KEYS -> addKeyMacros();
            case EVENTS -> addEventMacros();
            case SERVICES -> addServices();
        }
    }

    private void selectTab(Tab next) {
        // The tab row is normally inert while an overlay is open, since opening an overlay
        // deactivates the hosting widgets. Rebuilding here would drop the overlay without
        // running its close hook, so refuse the switch if it is ever reached that way.
        if (tab == next || overlay != null) {
            return;
        }
        if (tab == Tab.SERVICES) {
            JsMacrosClient.clientCore.services.save();
        }
        tab = next;
        setFocused(null);
        reload();
    }

    protected MultiElementContainer<MacroScreen> createTopbar() {
        if (tab == Tab.SERVICES) {
            return new ServiceListTopbar(this, this.width / 12, 25, this.width * 5 / 6, 14, this.font);
        }
        return new MacroListTopbar(this, this.width / 12, 25, this.width * 5 / 6, 14, this.font,
                tab == Tab.EVENTS ? ScriptTrigger.TriggerType.EVENT : ScriptTrigger.TriggerType.KEY_RISING);
    }

    private void addKeyMacros() {
        Set<IEventListener> listeners = JsMacrosClient.clientCore.eventRegistry.getListenersSnapshot()
                .getOrDefault(EventKey.class.getAnnotation(Event.class).value(), Set.of());
        List<ScriptTrigger> triggers = new ArrayList<>();
        for (IEventListener event : listeners) {
            if (event instanceof BaseListener && ((BaseListener) event).getRawTrigger().triggerType != ScriptTrigger.TriggerType.EVENT) {
                triggers.add(((BaseListener) event).getRawTrigger());
            }
        }
        triggers.sort(JsMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).getSortComparator());
        for (ScriptTrigger trigger : triggers) {
            addMacro(trigger);
        }
    }

    private void addEventMacros() {
        List<ScriptTrigger> triggers = new ArrayList<>();
        for (String event : ImmutableList.copyOf(JsMacrosClient.clientCore.eventRegistry.events)) {
            for (IEventListener macro : JsMacrosClient.clientCore.eventRegistry.getListeners(event)) {
                if (macro instanceof BaseListener && ((BaseListener) macro).getRawTrigger().triggerType == ScriptTrigger.TriggerType.EVENT) {
                    triggers.add(((BaseListener) macro).getRawTrigger());
                }
            }
        }
        for (IEventListener macro : JsMacrosClient.clientCore.eventRegistry
                .getListenersSnapshot().getOrDefault("", Set.of())) {
            if (macro instanceof BaseListener) {
                triggers.add(((BaseListener) macro).getRawTrigger());
            }
        }
        triggers.sort(JsMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).getSortComparator());
        for (ScriptTrigger trigger : triggers) {
            addMacro(trigger);
        }
    }

    private void addServices() {
        List<String> services = new ArrayList<>(JsMacrosClient.clientCore.services.getServices());
        services.sort(JsMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).getServiceSortComparator());
        for (String service : services) {
            addService(service);
        }
    }

    // Key macros are captured only while the keys tab is visible; the event and service tabs
    // leave key releases to the normal screen handlers.
    @Override
    //? if >1.21.8 {
    /*public boolean keyReleased(KeyEvent keyEvent) {
    int modifiers = InputCompat.modifiers(keyEvent.modifiers());
    *///?} else {
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
    //?}
        if (tab == Tab.KEYS) {
            String translationKey = EventKey.getKeyModifiers(modifiers);
            if (!translationKey.isEmpty()) {
                translationKey += "+";
            }
            //? if >1.21.8 {
            /*translationKey += InputConstants.getKey(keyEvent).getName();
            *///?} else {
            translationKey += InputConstants.getKey(keyCode, scanCode).getName();
            //?}
            for (MacroContainer macro : (List<MacroContainer>) (List) macros) {
                if (!macro.onKey(translationKey)) {
                    return false;
                }
            }
        }

        //? if >1.21.8 {
        /*return super.keyReleased(keyEvent);
         *///?} else {
        return super.keyReleased(keyCode, scanCode, modifiers);
        //?}
    }

    @Override
    //? if >1.21.8 {
    /*public boolean mouseReleased(MouseButtonEvent buttonEvent) {
        boolean hasShift = buttonEvent.hasShiftDown();
        boolean hasCtrl = buttonEvent.hasControlDown();
        boolean hasAlt = buttonEvent.hasAltDown();
        int button = buttonEvent.button();
    *///?} else {
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean hasShift = hasShiftDown();
        boolean hasCtrl = hasControlDown();
        boolean hasAlt = hasAltDown();
    //?}
        if (tab == Tab.KEYS) {
            int mods = 0;
            if (hasShift) {
                mods += 1;
            }
            if (hasCtrl) {
                mods += 2;
            }
            if (hasAlt) {
                mods += 4;
            }
            String translationKey = EventKey.getKeyModifiers(mods);
            if (!translationKey.isEmpty()) {
                translationKey += "+";
            }
            translationKey += InputConstants.Type.MOUSE.getOrCreate(button).getName();
            for (MacroContainer macro : (List<MacroContainer>) (List) macros) {
                if (!macro.onKey(translationKey)) {
                    return false;
                }
            }
        }
        //? if >1.21.8 {
        /*return super.mouseReleased(buttonEvent);
        *///?} else {
        return super.mouseReleased(mouseX, mouseY, button);
        //?}
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horiz, double vert) {
        if (overlay == null) {
            // TODO: This doesn't make sense? Why would we trigger a drag event when we scrolL??
            //  If this is *really* what we want, we'll need to make a fake event
            //  Later note: I believe this is how scrolling is done in the editor?
            //? if <=1.21.8 {
            macroScroll.mouseDragged(mouseX, mouseY, 0, 0, -vert * 2);
            //?}
        }
        return super.mouseScrolled(mouseX, mouseY, horiz, vert);
    }

    public void addMacro(ScriptTrigger macro) {
        macros.add(new MacroContainer(this.width / 12, topScroll + macros.size() * 16, this.width * 5 / 6, 14, this.font, macro, this));
        macroScroll.setScrollPages(((macros.size() + 1) * 16) / (double) Math.max(1, this.height - 40));
    }

    public void addService(String service) {
        macros.add(new ServiceContainer(this.width / 12, topScroll + macros.size() * 16, this.width * 5 / 6, 14, this.font, this, service));
        macroScroll.setScrollPages(((macros.size() + 1) * 16) / (double) Math.max(1, this.height - 40));
    }

    public void setFile(MultiElementContainer<MacroScreen> macro) {
        final Path path;
        final Consumer<File> setFile;
        if (macro instanceof ServiceContainer service) {
            path = service.getTrigger().file;
            setFile = service::setFile;
        } else {
            MacroContainer macroContainer = (MacroContainer) macro;
            path = macroContainer.getRawMacro().scriptFile;
            setFile = macroContainer::setFile;
        }
        final File folder = JsMacrosClient.clientCore.config.macroFolder;
        File file = path.isAbsolute() ? path.toFile() : folder.toPath().resolve(path).toFile();
        File dir = file.equals(folder) ? folder : file.getParentFile();
        openOverlay(new FileChooser(width / 4, height / 4, width / 2, height / 2, this.font, dir, file, this, setFile, this::editFile));
    }

    public void setEvent(MacroContainer macro) {
        openOverlay(new EventChooser(width / 4, height / 4, width / 2, height / 2, this.font, macro.getRawMacro().event, this, macro::setEventType));
    }

    public void runFile() {
        openOverlay(new FileChooser(width / 4, height / 4, width / 2, height / 2, this.font, JsMacrosClient.clientCore.config.macroFolder, null, this, (file) -> {
            JsMacrosClient.clientCore.exec(new ScriptTrigger(ScriptTrigger.TriggerType.EVENT, "", file.toPath(), true, false), null);
        }, this::editFile));
    }

    public void confirmRemoveMacro(MultiElementContainer<MacroScreen> macro) {
        openOverlay(new ConfirmOverlay(width / 2 - 100, height / 2 - 50, 200, 100, this.font, Component.translatable("jsmacrosce.confirmdeletemacro"), this, (conf) -> removeMacro(macro)));
    }

    public void removeMacro(MultiElementContainer<MacroScreen> macro) {
        if (macro instanceof ServiceContainer service) {
            JsMacrosClient.clientCore.services.unregisterService(service.service);
        } else {
            JsMacrosClient.clientCore.eventRegistry.removeScriptTrigger(((MacroContainer) macro).getRawMacro());
        }
        for (AbstractWidget b : macro.getButtons()) {
            removeWidget(b);
        }
        macros.remove(macro);
        setMacroPos();
    }

    private void onScrollbar(double page) {
        topScroll = 40 - (int) (page * (height - 40));
        setMacroPos();
    }

    public void setMacroPos() {
        int i = 0;
        for (MultiElementContainer<MacroScreen> m : macros) {
            m.setVisible(topScroll + i * 16 >= 40);
            m.setPos(this.width / 12, topScroll + (i++) * 16, this.width * 5 / 6, 14);
        }
    }

    public void editFile(File file) {
        if (file != null && file.exists() && file.isFile()) {
            if (JsMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).externalEditor) {
                String[] args = JsMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).externalEditorCommand.split("\\s+");
                for (int i = 0; i < args.length; ++i) {
                    args[i] = args[i]
                            .replace("%File", file.getAbsolutePath())
                            .replace("%MacroFolder", JsMacrosClient.clientCore.config.macroFolder.getAbsolutePath())
                            .replace("%Folder", file.getParentFile().getAbsolutePath());
                    File f = file;
                    if (args[i].startsWith("%Parent")) {
                        for (int j = Integer.getInteger(args[i].replace("%Parent", "")); j > 0; --j) {
                            f = f.getParentFile();
                        }
                        args[i] = f.getAbsolutePath();
                    }
                }
                try {
                    new ProcessBuilder(args).start();
                    return;
                } catch (IOException ignored) {
                }
                if (System.getenv("PATHEXT") != null && !args[0].contains(".")) {
                    String arg0 = args[0];
                    for (String ext : System.getenv("PATHEXT").split(";")) {
                        args[0] = arg0 + ext;
                        try {
                            new ProcessBuilder(args).start();
                            return;
                        } catch (IOException ignored) {
                        }
                    }
                }
                System.out.println(System.getenv("PATH"));
                System.out.printf("Failed to run cmd '%s'", JsMacrosClient.clientCore.config.getOptions(ClientConfigV2.class).externalEditorCommand);
            }
            assert minecraft != null;
            GuiCompat.setScreen(minecraft, new EditorScreen(this, file));
        }
    }

    @Override
    //? if >=26.1 {
    /*public void extractRenderState(final GuiGraphicsExtractor drawContext, int mouseX, int mouseY, final float delta) {
    *///? } else {
    public void render(final GuiGraphics drawContext, int mouseX, int mouseY, final float delta) {
    //? }
        if (drawContext == null) {
            return;
        }

        //? if <=1.21.5 {
        /*this.renderBackground(drawContext, mouseX, mouseY, delta);
        *///?}

        //? if >=26.1 {
        /*topbar.extractRenderState(drawContext, mouseX, mouseY, delta);
        *///? } else {
        topbar.render(drawContext, mouseX, mouseY, delta);
        //? }

        for (GuiEventListener b : ImmutableList.copyOf(this.children())) {
            if (b instanceof Renderable) {
                GuiCompat.render((Renderable) b, drawContext, mouseX, mouseY, delta);
            }
        }

        for (MultiElementContainer<MacroScreen> macro : ImmutableList.copyOf(this.macros)) {
            //? if >=26.1 {
            /*macro.extractRenderState(drawContext, mouseX, mouseY, delta);
            *///? } else {
            macro.render(drawContext, mouseX, mouseY, delta);
            //? }
        }
        drawContext.fill(this.width * 5 / 6 - 1, 0, this.width * 5 / 6 + 1, 20, 0xFFFFFFFF);
        drawContext.fill(this.width / 6 - 1, 0, this.width / 6 + 1, 20, 0xFFFFFFFF);
        drawContext.fill(this.width / 6 * 2, 0, this.width / 6 * 2 + 2, 20, 0xFFFFFFFF);
        drawContext.fill(this.width / 6 * 3 + 1, 0, this.width / 6 * 3 + 3, 20, 0xFFFFFFFF);
        drawContext.fill(0, 20, width, 22, 0xFFFFFFFF);
        //? if >=26.1 {
        /*drawContext.centeredText(this.font, JsMacrosClient.clientCore.profile.getCurrentProfileName(), this.width * 8 / 12, 5, 0xFF7F7F7F);
        *///? } else {
        drawContext.drawCenteredString(this.font, JsMacrosClient.clientCore.profile.getCurrentProfileName(), this.width * 8 / 12, 5, 0xFF7F7F7F);
        //? }

        if (overlay != null) {
            //? if >=26.1 {
            /*overlay.extractRenderState(drawContext, mouseX, mouseY, delta);
            *///? } else {
            overlay.render(drawContext, mouseX, mouseY, delta);
            //? }
        }
    }

    @Override
    public void updateSettings() {
        reload();
    }

    @Override
    public void removed() {
        // Rebuilding on a tab change does not call removed(), so selectTab() saves services
        // separately. This covers leaving the menu entirely from the services tab.
        if (tab == Tab.SERVICES) {
            JsMacrosClient.clientCore.services.save();
        }
        JsMacrosClient.clientCore.profile.saveProfile();
        super.removed();
    }
}
