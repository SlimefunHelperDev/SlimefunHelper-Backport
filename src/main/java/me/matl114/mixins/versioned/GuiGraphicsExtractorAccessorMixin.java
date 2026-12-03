package me.matl114.mixins.versioned;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import me.matl114.versioned.accessors.GuiGraphicsExtractorAccess;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiGraphicsExtractor.class)
public interface GuiGraphicsExtractorAccessorMixin extends GuiGraphicsExtractorAccess {
    @Override
    @Accessor("guiRenderState")
    GuiRenderState getGuiRenderState();

    @Override
    @Accessor("guiSprites")
    TextureAtlas getGuiSprites();

    @Override
    @Accessor("deferredTooltip")
    Runnable getDeferredTooltip();

    @Override
    @Accessor("deferredTooltip")
    void setDeferredTooltip(Runnable tooltip);

    @Override
    @Invoker("innerBlit")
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
}
