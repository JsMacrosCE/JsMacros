package com.jsmacrosce.jsmacros.client.mixin.access;

import com.jsmacrosce.jsmacros.client.util.ComponentPathCompat;
import com.jsmacrosce.jsmacros.client.util.GuiCompat;
import com.jsmacrosce.jsmacros.client.util.ScreenDimensions;
import com.jsmacrosce.jsmacros.client.util.ScreenNarration;
import com.jsmacrosce.jsmacros.client.util.WidgetCompat;
import com.google.common.collect.ImmutableList;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import org.apache.commons.lang3.StringUtils;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.jsmacrosce.doclet.DocletIgnore;
import com.jsmacrosce.jsmacros.access.CustomClickEvent;
import com.jsmacrosce.jsmacros.api.math.Pos2D;
import com.jsmacrosce.jsmacros.api.math.Vec2D;
import com.jsmacrosce.jsmacros.client.JsMacrosClient;
import com.jsmacrosce.jsmacros.client.access.IScreenInternal;
import com.jsmacrosce.jsmacros.client.api.classes.render.Draw2D;
import com.jsmacrosce.jsmacros.client.api.classes.render.IDraw2D;
import com.jsmacrosce.jsmacros.client.api.classes.render.IScreen;
import com.jsmacrosce.jsmacros.client.api.classes.render.components.*;
import com.jsmacrosce.jsmacros.client.api.helper.TextHelper;
import com.jsmacrosce.jsmacros.client.api.helper.inventory.ItemStackHelper;
import com.jsmacrosce.jsmacros.client.api.helper.screen.*;
import com.jsmacrosce.jsmacros.core.MethodWrapper;
import com.jsmacrosce.jsmacros.util.TextUtil;
import com.jsmacrosce.wagyourgui.elements.Slider;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

//? if >=26.1 {
/*import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.TextAlignment;
*///?}
import net.minecraft.client.gui.GuiGraphics;

@SuppressWarnings("AddedMixinMembersNamePattern")
@ApiStatus.Internal
@DocletIgnore
@Mixin(Screen.class)
@Implements(@Interface(iface = IScreen.class, prefix = "soft$"))
public abstract class MixinScreen extends AbstractContainerEventHandler implements IScreen, IScreenInternal {
    @Unique
    private final Set<RenderElement> elements = new LinkedHashSet<>();
    @Unique
    @Nullable
    private MethodWrapper<Pos2D, Integer, Object, ?> onMouseDown;
    @Unique
    @Nullable
    private MethodWrapper<Vec2D, Integer, Object, ?> onMouseDrag;
    @Unique
    @Nullable
    private MethodWrapper<Pos2D, Integer, Object, ?> onMouseUp;
    @Unique
    @Nullable
    private MethodWrapper<Pos2D, Pos2D, Object, ?> onScroll;
    @Unique
    @Nullable
    private MethodWrapper<Integer, Integer, Object, ?> onKeyPressed;
    @Unique
    @Nullable
    private MethodWrapper<Character, Integer, Object, ?> onCharTyped;
    @Unique
    @Nullable
    private MethodWrapper<IScreen, Object, Object, ?> onInit;
    @Unique
    @Nullable
    private MethodWrapper<String, Object, Object, ?> catchInit;
    @Unique
    @Nullable
    private MethodWrapper<IScreen, Object, Object, ?> onClose;

    @Shadow
    public int width;
    @Shadow
    public int height;
    @Shadow
    @Final
    protected Component title;
    @Shadow
    public Minecraft minecraft;
    @Shadow
    public Font font;

    @Shadow(aliases = {"method_37063", "m_142416_"})
    protected abstract <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T drawableElement);

    @Shadow(aliases = {"close", "method_25419", "m_7379_"})
    public abstract void onClose();

    @Shadow
    protected abstract void init();

    @Shadow
    public abstract void tick();

    @Shadow
    @Final
    private List<GuiEventListener> children;

    //? if >=1.21.11 {
    /*@Shadow
    protected static void defaultHandleGameClickEvent(ClickEvent clickEvent,
            Minecraft minecraft,
            @Nullable Screen screen)
    {
    }

    @Shadow
    protected static void defaultHandleClickEvent(ClickEvent clickEvent, Minecraft minecraft, @Nullable Screen screen)
    {
    }
    *///? }

    //? if <1.21.11 {
    @Shadow
    public abstract boolean handleComponentClicked(@Nullable Style style);
    //? }

    /**
     * Screens that reserve a border, such as Sodium's video settings screen, expose their content
     * rectangle instead of the raw fields; see {@link ScreenDimensions}.
     */
    @Override
    public int getWidth() {
        return ScreenDimensions.widthOf(this, width);
    }

    @Override
    public int getHeight() {
        return ScreenDimensions.heightOf(this, height);
    }

    @Override
    public List<Draw2DElement> getDraw2Ds() {
        List<Draw2DElement> list = new LinkedList<>();
        synchronized (elements) {
            for (Renderable e : elements) {
                if (e instanceof Draw2DElement) {
                    list.add((Draw2DElement) e);
                }
            }
        }
        return list;
    }

    @Override
    public Draw2DElement addDraw2D(Draw2D draw2D, int x, int y, int width, int height) {
        return addDraw2D(draw2D, x, y, width, height, 0);
    }

    @Override
    public Draw2DElement addDraw2D(Draw2D draw2D, int x, int y, int width, int height, int zIndex) {
        if (draw2D == null) {
            return null;
        }
        Draw2DElement d = draw2DBuilder(draw2D).pos(x, y).size(width, height).zIndex(zIndex).build();
        synchronized (elements) {
            elements.add(d);
        }
        return d;
    }

    @Override
    public IScreen removeDraw2D(Draw2DElement draw2D) {
        synchronized (elements) {
            elements.remove(draw2D);
        }
        return this;
    }

    @Override
    public List<Line> getLines() {
        List<Line> list = new LinkedList<>();
        synchronized (elements) {
            for (Renderable e : elements) {
                if (e instanceof Line) {
                    list.add((Line) e);
                }
            }
        }
        return list;
    }

    @Override
    public List<Text> getTexts() {
        List<Text> list = new LinkedList<>();
        synchronized (elements) {
            for (Renderable e : elements) {
                if (e instanceof Text) {
                    list.add((Text) e);
                }
            }
        }
        return list;
    }

    @Override
    public List<Rect> getRects() {
        List<Rect> list = new LinkedList<>();
        synchronized (elements) {
            for (Renderable e : elements) {
                if (e instanceof Rect) {
                    list.add((Rect) e);
                }
            }
        }
        return list;
    }

    @Override
    public List<Item> getItems() {
        List<Item> list = new LinkedList<>();
        synchronized (elements) {
            for (Renderable e : elements) {
                if (e instanceof Item) {
                    list.add((Item) e);
                }
            }
        }
        return list;
    }

    @Override
    public List<Image> getImages() {
        List<Image> list = new LinkedList<>();
        synchronized (elements) {
            for (Renderable e : elements) {
                if (e instanceof Image) {
                    list.add((Image) e);
                }
            }
        }
        return list;
    }

    @Override
    public List<TextFieldWidgetHelper> getTextFields() {
        Map<EditBox, TextFieldWidgetHelper> btns = new LinkedHashMap<>();
        for (RenderElement el : elements) {
            if (el instanceof TextFieldWidgetHelper) {
                btns.put(((TextFieldWidgetHelper) el).getRaw(), (TextFieldWidgetHelper) el);
            }
        }
        synchronized (children) {
            for (GuiEventListener e : children) {
                if (e instanceof EditBox && !btns.containsKey(e)) {
                    btns.put((EditBox) e, new TextFieldWidgetHelper((EditBox) e));
                }
            }
        }
        return ImmutableList.copyOf(btns.values());
    }

    @Override
    public List<ClickableWidgetHelper<?, ?>> getButtonWidgets() {
        Map<AbstractWidget, ClickableWidgetHelper<?, ?>> btns = new LinkedHashMap<>();
        for (RenderElement el : elements) {
            if (el instanceof ClickableWidgetHelper) {
                btns.put(((ClickableWidgetHelper<?, ?>) el).getRaw(), (ClickableWidgetHelper<?, ?>) el);
            }
        }
        synchronized (children) {
            for (GuiEventListener e : children) {
                if ((e instanceof Button) && !btns.containsKey(e)) {
                    btns.put((AbstractWidget) e, new ClickableWidgetHelper<>((AbstractWidget) e));
                }
            }
        }
        return ImmutableList.copyOf(btns.values());
    }

    @Override
    public List<RenderElement> getElements() {
        return ImmutableList.copyOf(elements);
    }

    @Override
    public void clear() {
        synchronized (elements) {
            for (RenderElement element : elements) {
                if (element instanceof ClickableWidgetHelper<?, ?> widget) {
                    children.remove(widget.getRaw());
                }
            }
            elements.clear();
        }
    }

    @Override
    public IScreen removeElement(RenderElement e) {
        synchronized (elements) {
            elements.remove(e);
            if (e instanceof ClickableWidgetHelper) {
                children.remove(((ClickableWidgetHelper<?, ?>) e).getRaw());
            }
        }
        return this;
    }

    @Override
    public <T extends RenderElement> T reAddElement(T e) {
        synchronized (elements) {
            elements.add(e);
            if (e instanceof ClickableWidgetHelper) {
                children.add(((ClickableWidgetHelper<?, ?>) e).getRaw());
            }
        }
        return e;
    }

    @Override
    public Text addText(String text, int x, int y, int color, boolean shadow) {
        return addText(text, x, y, color, 0, shadow, 1, 0);
    }

    @Override
    public Text addText(String text, int x, int y, int color, int zIndex, boolean shadow) {
        return addText(text, x, y, color, zIndex, shadow, 1, 0);
    }

    @Override
    public Text addText(String text, int x, int y, int color, boolean shadow, double scale, double rotation) {
        return addText(text, x, y, color, 0, shadow, scale, rotation);
    }

    @Override
    public Text addText(String text, int x, int y, int color, int zIndex, boolean shadow, double scale, double rotation) {
        Text t = new Text(text, x, y, color, zIndex, shadow, scale, (float) rotation).setParent(this);
        synchronized (elements) {
            elements.add(t);
        }
        return t;
    }

    @Override
    public Text addText(TextHelper text, int x, int y, int color, boolean shadow) {
        return addText(text, x, y, color, 0, shadow, 1, 0);
    }

    @Override
    public Text addText(TextHelper text, int x, int y, int color, int zIndex, boolean shadow) {
        return addText(text, x, y, color, zIndex, shadow, 1, 0);
    }

    @Override
    public Text addText(TextHelper text, int x, int y, int color, boolean shadow, double scale, double rotation) {
        return addText(text, x, y, color, 0, shadow, scale, rotation);
    }

    @Override
    public Text addText(TextHelper text, int x, int y, int color, int zIndex, boolean shadow, double scale, double rotation) {
        Text t = new Text(text, x, y, color, zIndex, shadow, scale, (float) rotation).setParent(this);
        synchronized (elements) {
            elements.add(t);
        }
        return t;
    }

    @Override
    public IScreen removeText(Text t) {
        synchronized (elements) {
            elements.remove(t);
        }
        return this;
    }

    @Override
    public Image addImage(int x, int y, int width, int height, String id, int imageX, int imageY, int regionWidth,
                          int regionHeight, int textureWidth, int textureHeight) {
        return addImage(x, y, width, height, 0, id, imageX, imageY, regionWidth, regionHeight, textureWidth, textureHeight, 0);
    }

    @Override
    public Image addImage(int x, int y, int width, int height, int zIndex, String id, int imageX, int imageY, int regionWidth, int regionHeight, int textureWidth, int textureHeight) {
        return addImage(x, y, width, height, zIndex, id, imageX, imageY, regionWidth, regionHeight, textureWidth, textureHeight, 0);
    }

    @Override
    public Image addImage(int x, int y, int width, int height, String id, int imageX, int imageY, int regionWidth,
                          int regionHeight, int textureWidth, int textureHeight, double rotation) {
        return addImage(x, y, width, height, 0, id, imageX, imageY, regionWidth, regionHeight, textureWidth, textureHeight, rotation);
    }

    /**
     * @since 1.4.0
     */
    @Override
    public Image addImage(int x, int y, int width, int height, int zIndex, String id, int imageX, int imageY, int regionWidth, int regionHeight, int textureWidth, int textureHeight, double rotation) {
        return addImage(x, y, width, height, zIndex, 0xFFFFFFFF, id, imageX, imageY, regionWidth, regionHeight, textureWidth, textureHeight, rotation);
    }

    /**
     * @since 1.6.5
     */
    @Override
    public Image addImage(int x, int y, int width, int height, int zIndex, int color, String id, int imageX, int imageY, int regionWidth, int regionHeight, int textureWidth, int textureHeight, double rotation) {
        Image i = new Image(x, y, width, height, zIndex, color, id, imageX, imageY, regionWidth, regionHeight, textureWidth, textureHeight, (float) rotation).setParent(this);
        synchronized (elements) {
            elements.add(i);
        }
        return i;
    }

    /**
     * @since 1.6.5
     */
    @Override
    public Image addImage(int x, int y, int width, int height, int zIndex, int alpha, int color, String id, int imageX, int imageY, int regionWidth, int regionHeight, int textureWidth, int textureHeight, double rotation) {
        Image i = new Image(x, y, width, height, zIndex, alpha, color, id, imageX, imageY, regionWidth, regionHeight, textureWidth, textureHeight, (float) rotation).setParent(this);
        synchronized (elements) {
            elements.add(i);
        }
        return i;
    }

    @Override
    public IScreen removeImage(Image i) {
        synchronized (elements) {
            elements.remove(i);
        }
        return this;
    }

    @Override
    public Rect addRect(int x1, int y1, int x2, int y2, int color) {
        Rect r = new Rect(x1, y1, x2, y2, color, 0F, 0).setParent(this);
        synchronized (elements) {
            elements.add(r);
        }
        return r;
    }

    @Override
    public Rect addRect(int x1, int y1, int x2, int y2, int color, int alpha) {
        return addRect(x1, y1, x2, y2, color, alpha, 0, 0);
    }

    @Override
    public Rect addRect(int x1, int y1, int x2, int y2, int color, int alpha, double rotation) {
        return addRect(x1, y1, x2, y2, color, alpha, rotation, 0);
    }

    @Override
    public Rect addRect(int x1, int y1, int x2, int y2, int color, int alpha, double rotation, int zIndex) {
        Rect r = new Rect(x1, y1, x2, y2, color, alpha, (float) rotation, zIndex).setParent(this);
        synchronized (elements) {
            elements.add(r);
        }
        return r;
    }

    @Override
    public IScreen removeRect(Rect r) {
        synchronized (elements) {
            elements.remove(r);
        }
        return this;
    }

    @Override
    public Line addLine(int x1, int y1, int x2, int y2, int color) {
        return addLine(x1, y1, x2, y2, color, 0);
    }

    @Override
    public Line addLine(int x1, int y1, int x2, int y2, int color, int zIndex) {
        return addLine(x1, y1, x2, y2, color, zIndex, 1);
    }

    @Override
    public Line addLine(int x1, int y1, int x2, int y2, int color, double width) {
        return addLine(x1, y1, x2, y2, color, 0, width);
    }

    @Override
    public Line addLine(int x1, int y1, int x2, int y2, int color, int zIndex, double width) {
        return addLine(x1, y1, x2, y2, color, zIndex, width, 0);
    }

    @Override
    public Line addLine(int x1, int y1, int x2, int y2, int color, double width, double rotation) {
        return addLine(x1, y1, x2, y2, color, 0, width, rotation);
    }

    @Override
    public Line addLine(int x1, int y1, int x2, int y2, int color, int zIndex, double width, double rotation) {
        Line r = new Line(x1, y1, x2, y2, color, (float) rotation, (float) width, zIndex).setParent(this);
        synchronized (elements) {
            elements.add(r);
        }
        return r;
    }

    @Override
    public IScreen removeLine(Line l) {
        synchronized (elements) {
            elements.remove(l);
        }
        return this;
    }

    @Override
    public Item addItem(int x, int y, String id) {
        return addItem(x, y, 0, id, true, 1, 0);
    }

    @Override
    public Item addItem(int x, int y, int zIndex, String id) {
        return addItem(x, y, zIndex, id, true, 1, 0);
    }

    @Override
    public Item addItem(int x, int y, String id, boolean overlay) {
        return addItem(x, y, 0, id, overlay, 1, 0);
    }

    @Override
    public Item addItem(int x, int y, int zIndex, String id, boolean overlay) {
        return addItem(x, y, zIndex, id, overlay, 1, 0);
    }

    @Override
    public Item addItem(int x, int y, String id, boolean overlay, double scale, double rotation) {
        return addItem(x, y, 0, id, overlay, scale, rotation);
    }

    @Override
    public Item addItem(int x, int y, int zIndex, String id, boolean overlay, double scale, double rotation) {
        Item i = new Item(x, y, zIndex, id, overlay, scale, (float) rotation).setParent(this);
        synchronized (elements) {
            elements.add(i);
        }
        return i;
    }

    @Override
    public Item addItem(int x, int y, ItemStackHelper item) {
        return addItem(x, y, 0, item, true, 1, 0);
    }

    @Override
    public Item addItem(int x, int y, int zIndex, ItemStackHelper item) {
        return addItem(x, y, zIndex, item, true, 1, 0);
    }

    @Override
    public Item addItem(int x, int y, ItemStackHelper item, boolean overlay) {
        return addItem(x, y, 0, item, overlay, 1, 0);
    }

    @Override
    public Item addItem(int x, int y, int zIndex, ItemStackHelper item, boolean overlay) {
        return addItem(x, y, zIndex, item, overlay, 1, 0);
    }

    @Override
    public Item addItem(int x, int y, ItemStackHelper item, boolean overlay, double scale, double rotation) {
        return addItem(x, y, 0, item, overlay, scale, rotation);
    }

    @Override
    public Item addItem(int x, int y, int zIndex, ItemStackHelper item, boolean overlay, double scale, double rotation) {
        Item i = new Item(x, y, zIndex, item, overlay, scale, (float) rotation).setParent(this);
        synchronized (elements) {
            elements.add(i);
        }
        return i;
    }

    @Override
    public IScreen removeItem(Item i) {
        synchronized (elements) {
            elements.remove(i);
        }
        return this;
    }

    @Override
    public String getScreenClassName() {
        return IScreen.super.getScreenClassName();
    }

    @Override
    public TextHelper getTitleText() {
        return TextHelper.wrap(title);
    }

    @Override
    public ClickableWidgetHelper<?, ?> addButton(int x, int y, int width, int height, String text,
                                                 MethodWrapper<ClickableWidgetHelper<?, ?>, IScreen, Object, ?> callback) {
        return addButton(x, y, width, height, 0, text, callback);
    }

    @Override
    public ClickableWidgetHelper<?, ?> addButton(int x, int y, int width, int height, int zIndex, String text, MethodWrapper<ClickableWidgetHelper<?, ?>, IScreen, Object, ?> callback) {
        AtomicReference<ClickableWidgetHelper<?, ?>> b = new AtomicReference<>(null);
        Button button = Button.builder(Component.literal(text), (btn) -> {
            try {
                callback.accept(b.get(), this);
            } catch (Throwable e) {
                JsMacrosClient.clientCore.profile.logError(e);
            }
            ClickableWidgetHelper.clickedOn(this);
        }).pos(x, y).size(width, height).build();
        b.set(new ClickableWidgetHelper<>(button, zIndex));
        synchronized (elements) {
            elements.add(b.get());
            children.add(button);
        }
        return b.get();
    }

    @Override
    public CheckBoxWidgetHelper addCheckbox(int x, int y, int width, int height, String text, boolean checked, boolean showMessage, MethodWrapper<CheckBoxWidgetHelper, IScreen, Object, ?> callback) {
        return addCheckbox(x, y, width, height, 0, text, checked, showMessage, callback);
    }

    @Override
    public CheckBoxWidgetHelper addCheckbox(int x, int y, int width, int height, String text, boolean checked, MethodWrapper<CheckBoxWidgetHelper, IScreen, Object, ?> callback) {
        return addCheckbox(x, y, width, height, 0, text, checked, callback);
    }

    @Override
    public CheckBoxWidgetHelper addCheckbox(int x, int y, int width, int height, int zIndex, String text, boolean checked, MethodWrapper<CheckBoxWidgetHelper, IScreen, Object, ?> callback) {
        return addCheckbox(x, y, width, height, zIndex, text, checked, true, callback);
    }

    @Override
    public CheckBoxWidgetHelper addCheckbox(int x, int y, int width, int height, int zIndex, String text, boolean checked, boolean showMessage, MethodWrapper<CheckBoxWidgetHelper, IScreen, Object, ?> callback) {
        AtomicReference<CheckBoxWidgetHelper> ref = new AtomicReference<>(null);

        Checkbox checkbox = Checkbox.builder(Component.literal(text), font).onValueChange((btn, value) -> {
            try {
                callback.accept(ref.get(), this);
            } catch (Exception e) {
                JsMacrosClient.clientCore.profile.logError(e);
            }
        }).pos(x, y).selected(checked).build();

        checkbox.setWidth(width);
        checkbox.setHeight(height);

        ref.set(new CheckBoxWidgetHelper(checkbox, zIndex));
        synchronized (elements) {
            elements.add(ref.get());
            children.add(checkbox);
        }
        return ref.get();
    }

    @Override
    public SliderWidgetHelper addSlider(int x, int y, int width, int height, String text, double value, int steps, MethodWrapper<SliderWidgetHelper, IScreen, Object, ?> callback) {
        return addSlider(x, y, width, height, 0, text, value, steps, callback);
    }

    @Override
    public SliderWidgetHelper addSlider(int x, int y, int width, int height, int zIndex, String text, double value, MethodWrapper<SliderWidgetHelper, IScreen, Object, ?> callback) {
        return addSlider(x, y, width, height, zIndex, text, value, Integer.MAX_VALUE, callback);
    }

    @Override
    public SliderWidgetHelper addSlider(int x, int y, int width, int height, String text, double value, MethodWrapper<SliderWidgetHelper, IScreen, Object, ?> callback) {
        return addSlider(x, y, width, height, 0, text, value, callback);
    }

    @Override
    public SliderWidgetHelper addSlider(int x, int y, int width, int height, int zIndex, String text, double value, int steps, MethodWrapper<SliderWidgetHelper, IScreen, Object, ?> callback) {
        AtomicReference<SliderWidgetHelper> ref = new AtomicReference<>(null);

        Slider slider = new Slider(x, y, width, height, Component.literal(text), value, (btn) -> {
            try {
                callback.accept(ref.get(), this);
            } catch (Exception e) {
                JsMacrosClient.clientCore.profile.logError(e);
            }
        }, steps);

        ref.set(new SliderWidgetHelper(slider, zIndex));
        synchronized (elements) {
            elements.add(ref.get());
            children.add(slider);
        }
        return ref.get();
    }

    @Override
    public LockButtonWidgetHelper addLockButton(int x, int y, MethodWrapper<LockButtonWidgetHelper, IScreen, Object, ?> callback) {
        return addLockButton(x, y, 0, callback);
    }

    @Override
    public LockButtonWidgetHelper addLockButton(int x, int y, int zIndex, MethodWrapper<LockButtonWidgetHelper, IScreen, Object, ?> callback) {
        AtomicReference<LockButtonWidgetHelper> ref = new AtomicReference<>(null);
        LockIconButton lockButton = new LockIconButton(x, y, (btn) -> {
            try {
                callback.accept(ref.get(), this);
            } catch (Exception e) {
                JsMacrosClient.clientCore.profile.logError(e);
            }
            ClickableWidgetHelper.clickedOn(this);
        });
        ref.set(new LockButtonWidgetHelper(lockButton, zIndex));
        synchronized (elements) {
            elements.add(ref.get());
            children.add(lockButton);
        }
        return ref.get();
    }

    @Override
    public CyclingButtonWidgetHelper<?> addCyclingButton(int x, int y, int width, int height, String[] values, String initial, MethodWrapper<CyclingButtonWidgetHelper<?>, IScreen, Object, ?> callback) {
        return addCyclingButton(x, y, width, height, 0, values, initial, callback);
    }

    @Override
    public CyclingButtonWidgetHelper<?> addCyclingButton(int x, int y, int width, int height, int zIndex, String[] values, String initial, MethodWrapper<CyclingButtonWidgetHelper<?>, IScreen, Object, ?> callback) {
        return addCyclingButton(x, y, width, height, zIndex, values, null, initial, "", callback);
    }

    @Override
    public CyclingButtonWidgetHelper<?> addCyclingButton(int x, int y, int width, int height, int zIndex, String[] values, String[] alternatives, String initial, String prefix, MethodWrapper<CyclingButtonWidgetHelper<?>, IScreen, Object, ?> callback) {
        return addCyclingButton(x, y, width, height, zIndex, values, alternatives, initial, prefix, null, callback);
    }

    @Override
    public CyclingButtonWidgetHelper<?> addCyclingButton(int x, int y, int width, int height, int zIndex, String[] values, String[] alternatives, String initial, String prefix, MethodWrapper<?, ?, Boolean, ?> alternateToggle, MethodWrapper<CyclingButtonWidgetHelper<?>, IScreen, Object, ?> callback) {
        AtomicReference<CyclingButtonWidgetHelper<?>> ref = new AtomicReference<>(null);
        CycleButton<String> cyclingButton;
        //? if >=1.21.11 {
        /*CycleButton.Builder<String> builder = CycleButton.builder(Component::literal, initial);
        *///? } else {
        CycleButton.Builder<String> builder = CycleButton.builder(Component::literal);
        //? }
        if (alternatives != null) {
            BooleanSupplier supplier = alternateToggle == null ? CycleButton.DEFAULT_ALT_LIST_SELECTOR : alternateToggle::get;
            builder.withValues(supplier, Arrays.asList(values), Arrays.asList(alternatives));
        } else {
            builder.withValues(values);
        }
        //? if <1.21.11 {
        builder.withInitialValue(initial);
        //? }

        prefix = prefix == null ? "" : prefix;
        if (StringUtils.isBlank(prefix)) {
            builder.displayOnlyValue();
        }

        cyclingButton = builder.create(x, y, width, height, Component.literal(prefix), (btn, val) -> {
            try {
                callback.accept(ref.get(), this);
            } catch (Exception e) {
                JsMacrosClient.clientCore.profile.logError(e);
            }
            ClickableWidgetHelper.clickedOn(this);
        });
        ref.set(new CyclingButtonWidgetHelper<>(cyclingButton, zIndex));
        synchronized (elements) {
            elements.add(ref.get());
            children.add(cyclingButton);
        }
        return ref.get();
    }

    @Override
    @DocletIgnore
    public IScreen removeButton(ClickableWidgetHelper<?, ?> btn) {
        synchronized (elements) {
            elements.remove(btn);
            this.children.remove(btn.getRaw());
        }
        return this;
    }

    @Override
    public TextFieldWidgetHelper addTextInput(int x, int y, int width, int height, String message,
                                              MethodWrapper<String, IScreen, Object, ?> onChange) {
        return addTextInput(x, y, width, height, 0, message, onChange);
    }

    @Override
    public TextFieldWidgetHelper addTextInput(int x, int y, int width, int height, int zIndex, String message, MethodWrapper<String, IScreen, Object, ?> onChange) {
        EditBox field = new EditBox(this.font, x, y, width, height, Component.literal(message));
        if (onChange != null) {
            field.setResponder(str -> {
                try {
                    onChange.accept(str, this);
                } catch (Throwable e) {
                    JsMacrosClient.clientCore.profile.logError(e);
                }
            });
        }
        TextFieldWidgetHelper w = new TextFieldWidgetHelper(field, zIndex);
        synchronized (elements) {
            elements.add(w);
            children.add(field);
        }
        return w;
    }

    @Override
    @DocletIgnore
    public IScreen removeTextInput(TextFieldWidgetHelper inp) {
        synchronized (elements) {
            elements.remove(inp);
            children.remove(inp.getRaw());
        }
        return this;
    }

    /**
     * Provides {@link IScreen#close()} by delegating to the screen's own close handling.
     *
     * <p>The {@code soft$} prefix is required: Mixin merges this method into the target as
     * {@code close()} and, because it is {@code @Intrinsic}, leaves an existing {@code close()}
     * alone. That existing method is real, not hypothetical: Yarn-mapped development environments
     * name {@code Screen.onClose()} {@code close()}. Declaring this method unprefixed makes Mixin
     * treat it as an intrinsic that was never renamed and abort with an invalid-mixin error there.
     */
    @Intrinsic
    public void soft$close() {
        onClose();
    }

    @Override
    public IScreen setOnMouseDown(@Nullable MethodWrapper<Pos2D, Integer, Object, ?> onMouseDown) {
        this.onMouseDown = onMouseDown;
        return this;
    }

    @Override
    public IScreen setOnMouseDrag(@Nullable MethodWrapper<Vec2D, Integer, Object, ?> onMouseDrag) {
        this.onMouseDrag = onMouseDrag;
        return this;
    }

    @Override
    public IScreen setOnMouseUp(@Nullable MethodWrapper<Pos2D, Integer, Object, ?> onMouseUp) {
        this.onMouseUp = onMouseUp;
        return this;
    }

    @Override
    public IScreen setOnScroll(@Nullable MethodWrapper<Pos2D, Pos2D, Object, ?> onScroll) {
        this.onScroll = onScroll;
        return this;
    }

    @Override
    public IScreen setOnKeyPressed(@Nullable MethodWrapper<Integer, Integer, Object, ?> onKeyPressed) {
        this.onKeyPressed = onKeyPressed;
        return this;
    }

    @Override
    public IScreen setOnCharTyped(@Nullable MethodWrapper<Character, Integer, Object, ?> onCharTyped) {
        this.onCharTyped = onCharTyped;
        return this;
    }

    @Override
    public IScreen setOnInit(@Nullable MethodWrapper<IScreen, Object, Object, ?> onInit) {
        this.onInit = onInit;
        return this;
    }

    @Override
    public IScreen setOnFailInit(@Nullable MethodWrapper<String, Object, Object, ?> catchInit) {
        this.catchInit = catchInit;
        return this;
    }

    @Override
    public IScreen setOnClose(@Nullable MethodWrapper<IScreen, Object, Object, ?> onClose) {
        this.onClose = onClose;
        return this;
    }

    @Override
    public IScreen reloadScreen() {
        minecraft.execute(() -> GuiCompat.setScreen(minecraft, (Screen) (Object) this));
        return this;
    }

    @Override
    public ButtonWidgetHelper.ButtonBuilder buttonBuilder() {
        return new ButtonWidgetHelper.ButtonBuilder(this);
    }

    @Override
    public CheckBoxWidgetHelper.CheckBoxBuilder checkBoxBuilder() {
        return new CheckBoxWidgetHelper.CheckBoxBuilder(this);
    }

    @Override
    public CheckBoxWidgetHelper.CheckBoxBuilder checkBoxBuilder(boolean checked) {
        return new CheckBoxWidgetHelper.CheckBoxBuilder(this).checked(checked);
    }

    @Override
    public CyclingButtonWidgetHelper.CyclicButtonBuilder<?> cyclicButtonBuilder(MethodWrapper<Object, ?, TextHelper, ?> valueToText) {
        return new CyclingButtonWidgetHelper.CyclicButtonBuilder<>(this, valueToText);
    }

    @Override
    public LockButtonWidgetHelper.LockButtonBuilder lockButtonBuilder() {
        return new LockButtonWidgetHelper.LockButtonBuilder(this);
    }

    @Override
    public LockButtonWidgetHelper.LockButtonBuilder lockButtonBuilder(boolean locked) {
        return new LockButtonWidgetHelper.LockButtonBuilder(this).locked(locked);
    }

    @Override
    public SliderWidgetHelper.SliderBuilder sliderBuilder() {
        return new SliderWidgetHelper.SliderBuilder(this);
    }

    @Override
    public TextFieldWidgetHelper.TextFieldBuilder textFieldBuilder() {
        return new TextFieldWidgetHelper.TextFieldBuilder(this, font);
    }

    @Override
    public ButtonWidgetHelper.TexturedButtonBuilder texturedButtonBuilder() {
        return new ButtonWidgetHelper.TexturedButtonBuilder(this);
    }

    @Override
    public void jsmacros_render(GuiGraphics drawContext, int mouseX, int mouseY, float delta) {
        if (drawContext == null) {
            return;
        }

        synchronized (elements) {
            Iterator<RenderElement> iter = elements.stream().sorted(Comparator.comparingInt(RenderElement::getZIndex)).iterator();
            Text hoverText = null;

            while (iter.hasNext()) {
                RenderElement e = iter.next();
                e.render(drawContext, mouseX, mouseY, delta);
                if (e instanceof Text t) {
                    if (mouseX > t.x && mouseX < t.x + t.getWidth() && mouseY > t.y && mouseY < t.y + font.lineHeight) {
                        hoverText = t;
                    }
                }
            }

            //? if >=26.1 {
            /*if (hoverText != null) {
                ActiveTextCollector textCollector = drawContext.textRenderer();
                textCollector.accept(
                    TextAlignment.LEFT,
                    hoverText.x,
                    hoverText.y,
                    textCollector.defaultParameters().withOpacity(0.0F),
                    hoverText.text);
            }
            *///? } else {
            if (hoverText != null) {
                drawContext.renderComponentHoverEffect(font, TextUtil.componentStyleAtWidth(font, hoverText.text, mouseX - hoverText.x), mouseX, mouseY);
            }
            //? }
        }
    }

    /**
     * Dispatches the registered mouse-down callback and handles clicks on clickable text.
     *
     * @param mouseX The mouse click's x coordinate
     * @param mouseY The mouse click's y coordinate
     * @param button The clicked mouse button; 0 is left, 1 is right, and 2 is middle
     */
    @Override
    @DocletIgnore
    public void jsmacros_mouseClicked(double mouseX, double mouseY, int button) {
        if (onMouseDown != null) {
            try {
                onMouseDown.accept(new Pos2D(mouseX, mouseY), button);
            } catch (Throwable e) {
                JsMacrosClient.clientCore.profile.logError(e);
            }
        }
        Text hoverText = null;

        // TODO: (1.21.11) Move this to use ActiveTextCollector.ClickableStyleFinder
        synchronized (elements) {
            for (RenderElement e : elements) {
                if (e instanceof Text t) {
                    if (mouseX > t.x && mouseX < t.x + t.getWidth() && mouseY > t.y && mouseY < t.y + font.lineHeight) {
                        hoverText = t;
                        break;
                    }
                }
            }
        }

        if (hoverText != null) {
            Style style = TextUtil.componentStyleAtWidth(font, hoverText.text, (int) mouseX - hoverText.x);
            //? if <1.21.11 {
            handleComponentClicked(style);
            //? } else {
            /*if (style != null) {
                ClickEvent clickEvent = style.getClickEvent();
                // If you're reading this debugging, This is bare reimplementation of handleComponentClicked from
                // 1.21.10 that doesn't include the seemingly ChatScreen specific text insertion.
                if (clickEvent != null) {
                    if (minecraft.player != null) {
                        defaultHandleGameClickEvent(clickEvent, minecraft, (Screen) (Object) this);
                    } else {
                        defaultHandleClickEvent(clickEvent, minecraft, (Screen) (Object) this);
                    }
                }
            }
            *///? }
        }
    }

    @Override
    public void jsmacros_mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (onMouseDrag != null) {
            try {
                onMouseDrag.accept(new Vec2D(mouseX, mouseY, mouseX + deltaX, mouseY + deltaY), button);
            } catch (Throwable e) {
                JsMacrosClient.clientCore.profile.logError(e);
            }
        }
    }

    @Override
    public void jsmacros_mouseReleased(double mouseX, double mouseY, int button) {
        if (onMouseUp != null) {
            try {
                onMouseUp.accept(new Pos2D(mouseX, mouseY), button);
            } catch (Throwable e) {
                JsMacrosClient.clientCore.profile.logError(e);
            }
        }
    }

    @Override
    public void jsmacros_keyPressed(int keyCode, int scanCode, int modifiers) {
        if (onKeyPressed != null) {
            try {
                onKeyPressed.accept(keyCode, modifiers);
            } catch (Throwable e) {
                JsMacrosClient.clientCore.profile.logError(e);
            }
        }
    }

    @Override
    public void jsmacros_charTyped(char chr, int modifiers) {
        if (onCharTyped != null) {
            try {
                onCharTyped.accept(chr, modifiers);
            } catch (Throwable e) {
                JsMacrosClient.clientCore.profile.logError(e);
            }
        }
    }

    @Override
    public void jsmacros_mouseScrolled(double mouseX, double mouseY, double horiz, double vert) {
        if (onScroll != null) {
            try {
                onScroll.accept(new Pos2D(mouseX, mouseY), new Pos2D(horiz, vert));
            } catch (Throwable e) {
                JsMacrosClient.clientCore.profile.logError(e);
            }
        }
    }

    @Inject(at = @At("RETURN"), method = "init()V")
    protected void init(CallbackInfo info) {
        synchronized (elements) {
            elements.clear();
        }
        if (onInit != null) {
            try {
                onInit.accept(this);
            } catch (Throwable e) {
                try {
                    if (catchInit != null) {
                        catchInit.accept(e.toString());
                    } else {
                        throw e;
                    }
                } catch (Throwable f) {
                    JsMacrosClient.clientCore.profile.logError(f);
                }
            }
        }
        getDraw2Ds().forEach(e -> e.getDraw2D().init());
    }

    //TODO: switch to enum extension with mixin 9.0 or whenever Mumfrey gets around to it
    //? if >=1.21.11 {
    /*@Inject(method = "defaultHandleGameClickEvent", at = @At("HEAD"), cancellable = true)
    private static void onHandleTextClick(ClickEvent clickEvent, Minecraft minecraft, Screen screen, CallbackInfo ci) {
        handleCustomClickEvent(clickEvent, ci);
    }

    @Inject(method = "defaultHandleClickEvent", at = @At("HEAD"), cancellable = true)
    private static void onHandleTextClickWithoutPlayer(ClickEvent clickEvent, Minecraft minecraft, Screen screen, CallbackInfo ci) {
        handleCustomClickEvent(clickEvent, ci);
    }
    *///? } else if >1.21.5 {
    @Inject(method = "handleComponentClicked", at = @At("HEAD"), cancellable = true)
    private void onHandleTextClick(Style style, CallbackInfoReturnable<Boolean> cir) {
        handleCustomClickEvent(style == null ? null : style.getClickEvent(), cir);
    }
    //?} else {
    /*@Inject(at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;error(Ljava/lang/String;Ljava/lang/Object;)V", remap = false), method = "handleComponentClicked", cancellable = true)
    public void onHandleTextClick(Style style, CallbackInfoReturnable<Boolean> cir) {
        handleCustomClickEvent(style == null ? null : style.getClickEvent(), cir);
    }
    *///?}

    // For pre-1.21.11
    private static void handleCustomClickEvent(ClickEvent clickEvent, CallbackInfoReturnable<Boolean> cir) {
        if (clickEvent instanceof CustomClickEvent) {
            ((CustomClickEvent) clickEvent).event().run();
            cir.setReturnValue(true);
            cir.cancel();
        }
    }

    /**
     * Runs a JsMacros custom click action. On 1.21.11+ both the game click handler and its
     * player-less fallback are hooked, because the game handler requires a player and the
     * fallback would otherwise only log that it does not know the click event.
     */
    // For 1.21.11+
    private static void handleCustomClickEvent(ClickEvent clickEvent, CallbackInfo ci) {
        if (clickEvent instanceof CustomClickEvent) {
            ((CustomClickEvent) clickEvent).event().run();
            ci.cancel();
        }
    }

    @Override
    @Nullable
    public ClickableWidgetHelper<?, ?> getFocusedWidget() {
        GuiEventListener leaf = jsmacros$focusedLeaf();
        if (leaf instanceof EditBox editBox) {
            return new TextFieldWidgetHelper(editBox);
        }
        if (leaf instanceof AbstractWidget widget) {
            return new ClickableWidgetHelper<>(widget);
        }
        return null;
    }

    @Override
    @Nullable
    public ScreenControlHelper getFocusedControl() {
        GuiEventListener leaf = jsmacros$focusedLeaf();
        return leaf == null ? null : new ScreenControlHelper(leaf, (Screen) (Object) this);
    }

    @Override
    public boolean isWidgetFocused(ClickableWidgetHelper<?, ?> widget) {
        return widget != null && widget.getRaw() == jsmacros$focusedLeaf();
    }

    @Override
    public IScreen focusWidget(ClickableWidgetHelper<?, ?> widget) {
        if (widget != null) {
            GuiEventListener raw = widget.getRaw();
            minecraft.schedule(() -> {
                if (GuiCompat.screen(minecraft) != (Screen) (Object) this) {
                    return;
                }
                if (raw instanceof AbstractWidget abstractWidget
                        && (!WidgetCompat.isVisible(abstractWidget) || !WidgetCompat.isActive(abstractWidget))) {
                    return;
                }
                if (children().contains(raw)) {
                    setFocused(raw);
                }
            });
        }
        return this;
    }

    @Override
    public IScreen clearWidgetFocus() {
        minecraft.schedule(() -> {
            if (GuiCompat.screen(minecraft) == (Screen) (Object) this) {
                ((Screen) (Object) this).clearFocus();
            }
        });
        return this;
    }

    @Override
    public String getFocusedWidgetNarration() {
        GuiEventListener leaf = jsmacros$focusedLeaf();
        if (leaf instanceof NarratableEntry entry) {
            return ScreenNarration.collect(entry, leaf.isFocused());
        }
        return "";
    }

    @Unique
    @Nullable
    private GuiEventListener jsmacros$focusedLeaf() {
        GuiEventListener leaf = ComponentPathCompat.leaf(getCurrentFocusPath());
        if (leaf instanceof AbstractWidget widget
                && (!WidgetCompat.isVisible(widget) || !WidgetCompat.isActive(widget))) {
            return null;
        }
        return leaf;
    }

    @Override
    public MethodWrapper<IScreen, Object, Object, ?> getOnClose() {
        return onClose;
    }

}
