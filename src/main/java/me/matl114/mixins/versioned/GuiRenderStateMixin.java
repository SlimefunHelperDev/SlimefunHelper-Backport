package me.matl114.mixins.versioned;

import me.matl114.versioned.accessors.GuiRenderStateLayerAccess;
import me.matl114.versioned.accessors.GuiRendererStateAccess;
import me.matl114.versioned.impl.DrawContext_v1_21_8;
import net.minecraft.client.gui.render.state.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GuiRenderState.class)
public abstract class GuiRenderStateMixin implements GuiRendererStateAccess {
    @Shadow
    public GuiRenderState.Layer currentLayer;

    @Shadow
    public abstract void goUpLayer();

    @Shadow
    public abstract void goDownLayer();

    @Override
    public void setLayerToDepth() {
        int depth = GuiRenderStateLayerAccess.of(this.currentLayer).getDepth();
        int targetDepth = DrawContext_v1_21_8.getCurrentDepthLevel();

        while (depth < targetDepth) {
            this.goUpLayer();
            depth++;
            GuiRenderStateLayerAccess.of(this.currentLayer).setDepth(depth);
        }

        while (depth > targetDepth) {
            this.goDownLayer();
            depth--;
            GuiRenderStateLayerAccess.of(this.currentLayer).setDepth(depth);
        }
    }
}
