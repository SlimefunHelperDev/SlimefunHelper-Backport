package me.matl114.versioned.accessors;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;

public interface GuiGraphicsExtractorAccess {
    GuiRenderState getGuiRenderState();

    TextureAtlas getGuiSprites();

    Runnable getDeferredTooltip();

    void setDeferredTooltip(Runnable tooltip);

    void slimefunhelper$innerBlit(
            RenderPipeline pipeline,
            Identifier texture,
            int x0,
            int x1,
            int y0,
            int y1,
            float u0,
            float u1,
            float v0,
            float v1,
            int color);

    static GuiGraphicsExtractorAccess of(GuiGraphicsExtractor context) {
        return (GuiGraphicsExtractorAccess) context;
    }
}
