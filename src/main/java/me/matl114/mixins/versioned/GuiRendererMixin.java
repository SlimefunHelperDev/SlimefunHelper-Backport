package me.matl114.mixins.versioned;

import java.util.Comparator;
import me.matl114.versioned.accessors.GuiRendererAccess;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin implements GuiRendererAccess {
    @Shadow
    @Final
    private static Comparator<GuiElementRenderState> ELEMENT_SORT_COMPARATOR;

    @Shadow
    @Final
    @Mutable
    GuiRenderState renderState;

    @Shadow
    private int frameNumber;

    @Shadow
    private void clearUnusedOversizedItemRenderers() {}

    @Shadow
    private void prepareItemElements() {}

    @Shadow
    private void prepareText() {}

    @Unique
    @Override
    public int getFrame() {
        return this.frameNumber;
    }

    // only adds methods, the vanilla render flow is not modified
    @Unique
    @Override
    public void prepareDetachedState(GuiRenderState detached, int frame) {
        if (this.frameNumber != frame) {
            this.frameNumber = frame;
            clearUnusedOversizedItemRenderers();
        }
        this.renderState = detached;
        prepareItemElements();
        prepareText();
        detached.sortElements(ELEMENT_SORT_COMPARATOR);
    }
}
