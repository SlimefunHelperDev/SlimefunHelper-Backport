package me.matl114.mixins.versioned;

import java.util.Comparator;
import me.matl114.versioned.accessors.GuiRendererAccess;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin implements GuiRendererAccess {
    @Shadow
    @Final
    private static Comparator<GuiElementRenderState> ELEMENT_SORT_COMPARATOR;

    @Shadow
    @Final
    @Mutable
    private GuiRenderState renderState;

    // vanilla has no frame counter in this version, the item atlas is told about the end of a frame instead
    @Unique
    private int frameNumber;

    @Shadow
    private void clearUnusedOversizedItemRenderers() {}

    @Shadow
    private void prepareItemElements() {}

    @Shadow
    private void prepareText() {}

    @Shadow
    public abstract void endFrame();

    @Inject(method = "endFrame", at = @At("HEAD"))
    private void onEndFrame(CallbackInfo ci) {
        this.frameNumber++;
    }

    @Unique
    @Override
    public int getFrame() {
        return this.frameNumber;
    }

    // the vanilla render flow is not modified
    @Unique
    @Override
    public void prepareDetachedState(GuiRenderState detached, int frame) {
        if (this.frameNumber != frame) {
            // ages the atlas slots, so animated items are rendered again
            endFrame();
            this.frameNumber = frame;
            clearUnusedOversizedItemRenderers();
        }
        this.renderState = detached;
        prepareItemElements();
        prepareText();
        detached.sortElements(ELEMENT_SORT_COMPARATOR);
    }
}
