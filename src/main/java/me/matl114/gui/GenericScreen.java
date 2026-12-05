package me.matl114.gui;

import java.util.Iterator;
import me.matl114.accessors.gui.ScreenAccess;
import me.matl114.gui.basic.Draggable;
import me.matl114.gui.basic.DrawableWidget;
import me.matl114.hooks.IMBlockerHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.MustBeInvokedByOverriders;

public class GenericScreen extends Screen implements NarratableEntry, Draggable {
    protected int backgroundWidth;
    protected int backgroundDefaultHeight;
    protected int backgroundHeight;
    protected int x;
    protected int y;
    protected Component titleLabel;
    protected float currentShrink = 1.0F;
    public static final Minecraft mc = Minecraft.getInstance();

    public GenericScreen setTitleLabel(Component text) {
        this.titleLabel = text;
        return this;
    }

    public Component getTitleLabel(DrawableWidget widget) {
        return titleLabel;
    }

    public GenericScreen(Component title, int backgroundWidth, int backgroundDefaultHeight) {
        super(title);
        setTitleLabel(title);
        this.backgroundDefaultHeight = backgroundDefaultHeight;
        this.backgroundWidth = backgroundWidth;
        this.backgroundHeight = backgroundDefaultHeight;
    }

    @MustBeInvokedByOverriders
    protected void init0() {
        this.x = (this.width - this.backgroundWidth) / 2;
        if (this.height > this.backgroundDefaultHeight + 24) {
            this.backgroundHeight = this.backgroundDefaultHeight;
            this.y = (this.height - this.backgroundHeight) / 2;
        } else {
            this.y = 12;
            this.backgroundHeight = this.height - 24;
        }
    }

    protected void init() {
        super.init();
        init0();
        refreshWidgets();
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    @MustBeInvokedByOverriders
    protected void refreshWidgets() {}

    @Override
    public final boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        // call for all children
        Iterator var5 = this.children().iterator();
        GuiEventListener element;
        do {
            if (!var5.hasNext()) {
                return false;
            }

            element = (GuiEventListener) var5.next();
            if (element.isMouseOver(mouseX, mouseY)
                    && element.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)) {
                return true;
            }
        } while (true);
    }

    protected Draggable draggingElement = null;
    protected int draggingButton = -1;

    protected boolean doubleClicking = false;

    @Override
    public final boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == this.draggingButton) {
            releaseDrag(this, mouseX, mouseY);
            this.draggingButton = -1;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    boolean lastFocusedOnChatIMBlocker = false;

    @Override
    public final boolean mouseClicked(double mouseX, double mouseY, int button) {
        // remove the fucking super method
        boolean val = false;
        for (GuiEventListener element : this.children()) {
            if (element.mouseClicked(mouseX, mouseY, button)) {
                this.setFocused(element);
                if (button == 0) {
                    this.setDragging(true);
                }

                val = true;
                break;
            }
        }
        if (button == 0 || button == 1) {
            if (startDrag(this, mouseX, mouseY)) {
                this.draggingButton = button;
            }
        }
        IMBlockerHooks imBlockerHooks = IMBlockerHooks.getInstance();
        if (imBlockerHooks.isEnabled()) {
            if (shouldNotExecuteInInput()) {
                if (!lastFocusedOnChatIMBlocker) {
                    imBlockerHooks.setPreferredState(shouldNotExecuteInInput());
                    lastFocusedOnChatIMBlocker = true;
                    imBlockerHooks.setEnglishState(true);
                }
            } else {
                lastFocusedOnChatIMBlocker = false;
                imBlockerHooks.setPreferredState(false);
            }
        }
        return val;
    }

    public boolean shouldNotExecuteInInput() {
        var focused = this.getFocused();
        return WidgetUtils.isInputing(focused);
    }

    @Override
    public final boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        return this.draggingElement != null
                && button == this.draggingButton
                && this.draggingElement.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    public final boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (super.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
            // we mixin the input field of these
            // it will return tru at keyPressed
        } else if (this.minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            this.onClose();
            return true;
        }
        return true;
    }

    public final void renderBackground(GuiGraphics context, int mouseX, int mouseY, float deltaTicks) {
        if (minecraft.level == null) {
            super.renderBackground(context, mouseX, mouseY, deltaTicks);
        }
    }

    protected final void rebuildWidgets() {
        super.rebuildWidgets();
    }

    public final void resetScreen() {
        // schedule refresh
        this.rebuildWidgets();
        // mc.executeSync(()->this.init(mc,mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight()));
    }

    public final void resizeScreen(int width, int height) {
        this.init(this.minecraft, width, height);
    }

    @Override
    public void updateNarration(NarrationElementOutput builder) {}

    @Override
    public NarrationPriority narrationPriority() {
        return this.isFocused() ? NarratableEntry.NarrationPriority.FOCUSED : NarratableEntry.NarrationPriority.NONE;
    }
    // implement our shit interface for dragging
    @Override
    public void releaseDrag(Screen screen, double mouseX, double mouseY) {
        if (draggingElement != null) {
            // stop dragging here
            draggingElement.releaseDrag(this, mouseX, mouseY);
            draggingElement = null;
        }
    }

    @Override
    public boolean startDrag(Screen screen, double mouseX, double mouseY) {
        for (var iter : this.children()) {
            if (iter instanceof Draggable drag && drag.startDrag(this, mouseX, mouseY)) {
                // start drag this element
                draggingElement = drag;
                return true;
            }
        }
        return false;
    }

    public ScreenAccess access() {
        return ScreenAccess.of(this);
    }
}
