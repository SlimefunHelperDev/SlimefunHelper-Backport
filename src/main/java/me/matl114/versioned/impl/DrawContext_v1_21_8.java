package me.matl114.versioned.impl;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.*;
import java.util.List;
import me.matl114.renderer.TextRenderers;
import me.matl114.renderer.text.ResourceFontTextDrawer;
import me.matl114.renderer.text.TextDrawer;
import me.matl114.renderer.text.VanillaTextDrawer;
import me.matl114.utils.collections.IndexEntry;
import me.matl114.versioned.accessors.GuiRendererStateAccess;
import me.matl114.versioned.api.MatrixStack;
import me.matl114.versioned.api.VDrawContext;
import me.matl114.versioned.api.VRender;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.GuiTextRenderState;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class DrawContext_v1_21_8 implements VDrawContext {
    private final GuiGraphics drawContext;
    private final MatrixStackImpl matrixStack;

    public DrawContext_v1_21_8(GuiGraphics context) {
        this.drawContext = context;
        this.matrixStack = new MatrixStackImpl(context.pose());
    }

    @Override
    public GuiGraphics pushMatrix() {
        this.matrixStack.pushMatrix();
        drawContext.pose().pushMatrix();
        drawContext.pose().set(matrixStack.peek());
        return drawContext;
    }

    @Override
    public void popMatrix() {
        drawContext.pose().popMatrix();
        this.matrixStack.popMatrix();
    }

    @Override
    public MatrixStack getMatrices() {
        return this.matrixStack;
    }

    public void setShaderColor(int rgba) {
        cachedShaderColor[0] = ARGB.red(rgba);
        cachedShaderColor[1] = ARGB.green(rgba);
        cachedShaderColor[2] = ARGB.blue(rgba);
        cachedShaderColor[3] = ARGB.alpha(rgba);
    }

    @Override
    public void setShaderColor(float red, float green, float blue, float alpha) {
        cachedShaderColor[0] = ARGB.as8BitChannel(red);
        cachedShaderColor[1] = ARGB.as8BitChannel(green);
        cachedShaderColor[2] = ARGB.as8BitChannel(blue);
        cachedShaderColor[3] = ARGB.as8BitChannel(alpha);
    }

    public void setShaderAlpha(float alpha) {
        cachedShaderColor[3] = ARGB.as8BitChannel(alpha);
    }

    // r g  b a
    private static final int[] cachedShaderColor = new int[4];

    static {
        Arrays.fill(cachedShaderColor, 255);
    }

    public static int getShaderRGB() {
        return (cachedShaderColor[3] << 24)
                | (cachedShaderColor[0] << 16)
                | (cachedShaderColor[1] << 8)
                | cachedShaderColor[2];
    }

    public static int getShaderRGB(int a) {
        return ARGB.multiply(getShaderRGB(), a);
    }

    public static int getCurrentDepthLevel() {
        return depthDeque.isEmpty() ? 0 : depthDeque.peekLast().index();
    }

    private static final ArrayDeque<IndexEntry<LayerSnapshot>> depthDeque = new ArrayDeque<>(4);
    private static final Map<GuiGraphics, Integer> maxLayerDepthByContext = new WeakHashMap<>();

    private record LayerSnapshot(GuiRenderState.Node layer, @Nullable ScreenRectangle bounds) {}

    public void pushLayer(int depth) {
        int level = getCurrentDepthLevel();
        int layerDepth = depth + level;
        maxLayerDepthByContext.merge(drawContext, layerDepth, Math::max);
        LayerSnapshot snapshot =
                new LayerSnapshot(drawContext.guiRenderState.current, drawContext.guiRenderState.lastElementBounds);
        depthDeque.addLast(new IndexEntry<>(layerDepth, snapshot));
        GuiRendererStateAccess.of(drawContext.guiRenderState).setLayerToDepth();
        drawContext.guiRenderState.lastElementBounds = null;
    }

    public void popLayer() {
        var idx = depthDeque.removeLast();
        drawContext.guiRenderState.current = idx.val().layer();
        drawContext.guiRenderState.lastElementBounds = idx.val().bounds();
    }

    @Override
    public void drawGuiTexture(ResourceLocation texture, int x, int y, int z, int width, int height) {
        var context = pushMatrix();
        try {
            if (z != 0) {
                pushLayer(z);
            }
            try {
                context.blitSprite(RenderPipelines.GUI_TEXTURED, texture, x, y, width, height, getShaderRGB());
            } finally {
                if (z != 0) {
                    popLayer();
                }
            }
        } finally {
            popMatrix();
        }
    }

    @Override
    public void drawGuiTexture(
            ResourceLocation texture, int i, int j, int k, int l, int x, int y, int z, int width, int height) {
        var context = pushMatrix();
        try {
            if (z != 0) {
                pushLayer(z);
            }
            try {
                context.blitSprite(
                        RenderPipelines.GUI_TEXTURED, texture, i, j, k, l, x, y, width, height, getShaderRGB());
            } finally {
                if (z != 0) {
                    popLayer();
                }
            }
        } finally {
            popMatrix();
        }
    }

    public void drawGuiTextureQuad(
            ResourceLocation texture, int x1, int x2, int y1, int y2, int z, float u1, float u2, float v1, float v2) {
        TextureAtlasSprite sprite = getGuiSprite(texture);
        float sMinU = sprite.getU0();
        float sMaxU = sprite.getU1();
        float sMinV = sprite.getV0();
        float sMaxV = sprite.getV1();
        // 映射：u 从 [0,1] 映射到 [sMinU, sMaxU]，v 同理
        float finalU1 = sMinU + u1 * (sMaxU - sMinU);
        float finalU2 = sMinU + u2 * (sMaxU - sMinU);
        float finalV1 = sMinV + v1 * (sMaxV - sMinV);
        float finalV2 = sMinV + v2 * (sMaxV - sMinV);
        this.drawTexturedQuad(sprite.atlasLocation(), x1, x2, y1, y2, z, finalU1, finalU2, finalV1, finalV2);
    }

    @Override
    public TextureAtlasSprite getGuiSprite(ResourceLocation id) {
        var context = pushMatrix();
        try {
            return Minecraft.getInstance().getGuiSprites().getSprite(id);
        } finally {
            popMatrix();
        }
    }

    @Override
    public void drawTexturedQuad(
            ResourceLocation texture, int x1, int x2, int y1, int y2, int z, float u1, float u2, float v1, float v2) {
        var context = pushMatrix();
        try {
            if (z != 0) {
                pushLayer(z);
            }
            try {
                context.innerBlit(
                        RenderPipelines.GUI_TEXTURED, texture, x1, x2, y1, y2, u1, u2, v1, v2, getShaderRGB());
            } finally {
                if (z != 0) {
                    popLayer();
                }
            }
        } finally {
            popMatrix();
        }
    }

    @Override
    public void drawText(TextDrawer textDrawer, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        var context = pushMatrix();
        try {
            TextDrawer currentDrawer = TextRenderers.resolve(textDrawer);
            if (currentDrawer instanceof VanillaTextDrawer vanillaTextDrawer
                    && currentDrawer.getClass() == VanillaTextDrawer.class) {
                context.drawString(vanillaTextDrawer.unwrap(), text, x, y, getShaderRGB(color), false);
            } else if (currentDrawer instanceof ResourceFontTextDrawer resourceFontTextDrawer) {
                addTextState(
                        resourceFontTextDrawer.unwrap(),
                        resourceFontTextDrawer.withFont(text),
                        x,
                        y,
                        getShaderRGB(color),
                        false,
                        resourceFontTextDrawer.getTextYOffset());
            } else {
                currentDrawer.draw(
                        text, x, y, getShaderRGB(color), false, matrixStack.peek3D(), DisplayMode.NORMAL, 0, 15728880);
            }
        } finally {
            popMatrix();
        }
    }

    @Override
    public void drawText(TextDrawer textDrawer, @Nullable String text, int x, int y, int color, boolean shadow) {
        if (text == null) {
            return;
        }
        var context = pushMatrix();
        try {
            TextDrawer currentDrawer = TextRenderers.resolve(textDrawer);
            if (currentDrawer instanceof VanillaTextDrawer vanillaTextDrawer
                    && currentDrawer.getClass() == VanillaTextDrawer.class) {
                context.drawString(vanillaTextDrawer.unwrap(), text, x, y, getShaderRGB(color), false);
            } else if (currentDrawer instanceof ResourceFontTextDrawer resourceFontTextDrawer) {
                addTextState(
                        resourceFontTextDrawer.unwrap(),
                        resourceFontTextDrawer.formattedString(text, true),
                        x,
                        y,
                        getShaderRGB(color),
                        false,
                        resourceFontTextDrawer.getTextYOffset());
            } else {
                currentDrawer.draw(
                        text, x, y, getShaderRGB(color), false, matrixStack.peek3D(), DisplayMode.NORMAL, 0, 15728880);
            }
        } finally {
            popMatrix();
        }
    }

    private void addTextState(
            Font textRenderer, FormattedCharSequence text, int x, int y, int color, boolean shadow, float yOffset) {
        if (ARGB.alpha(color) == 0) {
            return;
        }
        drawContext.guiRenderState.submitText(new GuiTextRenderState(
                textRenderer,
                text,
                new Matrix3x2f(drawContext.pose()).translate(0.0F, yOffset),
                x,
                y,
                color,
                0,
                shadow,
                drawContext.scissorStack.peek()));
    }

    @Override
    public void enableScissor(int x, int y, int width, int height) {
        var context = pushMatrix();
        try {
            context.enableScissor(x, y, width, height);
        } finally {
            popMatrix();
        }
    }

    @Override
    public void disableScissor() {
        var context = pushMatrix();
        try {
            context.disableScissor();
        } finally {
            popMatrix();
        }
    }

    @Override
    public void tryDraw() {}

    @Override
    public void fillGuiGradient(int x1, int y1, int x2, int y2, int color1, int color2, int depth) {
        var context = pushMatrix();
        try {
            if (depth != 0) {
                pushLayer(depth);
            }
            try {
                context.fillGradient(x1, y1, x2, y2, getShaderRGB(color1), getShaderRGB(color2));
            } finally {
                if (depth != 0) {
                    popLayer();
                }
            }
        } finally {
            popMatrix();
        }
    }

    @Override
    public void fillGuiGradient(
            int x1, int y1, int x2, int y2, int color1, int color2, int color3, int color4, int depth) {
        var context = pushMatrix();
        try {
            if (depth != 0) {
                pushLayer(depth);
            }
            try {
                context.guiRenderState.submitGuiElement(new ColoredQuad2DGuiElementRenderState(
                        RenderPipelines.GUI,
                        TextureSetup.noTexture(),
                        new Matrix3x2f(context.pose()),
                        x1,
                        y1,
                        x2,
                        y2,
                        color1,
                        color2,
                        color3,
                        color4,
                        context.scissorStack.peek()));
            } finally {
                if (depth != 0) {
                    popLayer();
                }
            }
        } finally {
            popMatrix();
        }
    }

    public static record ColoredQuad2DGuiElementRenderState(
            RenderPipeline pipeline,
            TextureSetup textureSetup,
            Matrix3x2fc pose,
            int x0,
            int y0,
            int x1,
            int y1,
            int col1,
            int col2,
            int col3,
            int col4,
            @Nullable ScreenRectangle scissorArea,
            @Nullable ScreenRectangle bounds)
            implements GuiElementRenderState {
        public ColoredQuad2DGuiElementRenderState(
                RenderPipeline pipeline,
                TextureSetup textureSetup,
                Matrix3x2fc pose,
                int x0,
                int y0,
                int x1,
                int y1,
                int col1,
                int col2,
                int col3,
                int col4,
                @Nullable ScreenRectangle scissorArea) {
            this(
                    pipeline,
                    textureSetup,
                    pose,
                    x0,
                    y0,
                    x1,
                    y1,
                    col1,
                    col2,
                    col3,
                    col4,
                    scissorArea,
                    createBounds(x0, y0, x1, y1, pose, scissorArea));
        }

        @Override
        public void buildVertices(VertexConsumer vertices, float depth) {
            Matrix3x2f pose = new Matrix3x2f(this.pose());
            vertices.addVertexWith2DPose(pose, (float) this.x0(), (float) this.y0(), depth)
                    .setColor(this.col1());
            vertices.addVertexWith2DPose(pose, (float) this.x0(), (float) this.y1(), depth)
                    .setColor(this.col2());
            vertices.addVertexWith2DPose(pose, (float) this.x1(), (float) this.y1(), depth)
                    .setColor(this.col3());
            vertices.addVertexWith2DPose(pose, (float) this.x1(), (float) this.y0(), depth)
                    .setColor(this.col4());
        }
    }

    public static record ColoredLine2DGuiElementRenderState(
            RenderPipeline pipeline,
            TextureSetup textureSetup,
            Matrix3x2fc pose,
            int x1,
            int x2,
            int y1,
            int y2,
            int color1,
            int color2,
            @Nullable ScreenRectangle scissorArea,
            @Nullable ScreenRectangle bounds)
            implements GuiElementRenderState {

        public ColoredLine2DGuiElementRenderState(
                RenderPipeline pipeline,
                TextureSetup textureSetup,
                Matrix3x2fc pose,
                int x1,
                int x2,
                int y1,
                int y2,
                int color1,
                int color2,
                @Nullable ScreenRectangle scissorArea) {
            this(
                    pipeline,
                    textureSetup,
                    pose,
                    x1,
                    x2,
                    y1,
                    y2,
                    color1,
                    color2,
                    scissorArea,
                    createBounds(x1, y1, x2, y2, pose, scissorArea));
        }

        @Override
        public void buildVertices(VertexConsumer vertices, float depth) {
            Vector3f normal = new Vector3f(x2() - x1(), y2() - y1(), 0).normalize();
            Matrix3x2f pose = new Matrix3x2f(this.pose());
            vertices.addVertexWith2DPose(pose, (float) this.x1(), (float) this.y1(), depth)
                    .setColor(this.color1())
                    .setNormal(normal.x, normal.y, normal.z);
            vertices.addVertexWith2DPose(pose, (float) this.x2(), (float) this.y2(), depth)
                    .setColor(this.color2())
                    .setNormal(normal.x, normal.y, normal.z);
        }
    }

    private static @Nullable ScreenRectangle createBounds(
            int x0, int y0, int x1, int y1, Matrix3x2fc pose, @Nullable ScreenRectangle scissorArea) {
        ScreenRectangle screenRect =
                (new ScreenRectangle(x0, y0, x1 - x0, y1 - y0)).transformMaxBounds(new Matrix3x2f(pose));
        return scissorArea != null ? scissorArea.intersection(screenRect) : screenRect;
    }

    @Override
    public void fill(int x1, int y1, int x2, int y2, int z, int color) {
        var context = pushMatrix();
        try {
            if (z != 0) {
                pushLayer(z);
            }
            try {
                context.fill(x1, y1, x2, y2, getShaderRGB(color));
            } finally {
                if (z != 0) {
                    popLayer();
                }
            }
        } finally {
            popMatrix();
        }
    }

    public void lineGuiGradient(int x1, int y1, int x2, int y2, int color1, int color2, int z) {
        var context = pushMatrix();
        try {
            if (z != 0) {
                pushLayer(z);
            }
            try {
                context.guiRenderState.submitGuiElement(new ColoredLine2DGuiElementRenderState(
                        VRender.getInstance().getDebugLinePipeline(),
                        TextureSetup.noTexture(),
                        new Matrix3x2f(context.pose()),
                        x1,
                        x2,
                        y1,
                        y2,
                        color1,
                        color2,
                        context.scissorStack.peek()));
            } finally {
                if (z != 0) {
                    popLayer();
                }
            }
        } finally {
            popMatrix();
        }
    }

    private void addInternal(Runnable runnable) {
        if (this.drawContext.deferredTooltip != null) {
            final Runnable prev = this.drawContext.deferredTooltip;
            this.drawContext.deferredTooltip = () -> {
                prev.run();
                runnable.run();
            };
        } else {
            this.drawContext.deferredTooltip = runnable;
        }
    }

    @Override
    public void drawTooltip(List<Component> text, Optional<TooltipComponent> data, int x, int y) {
        var trans = matrixStack.peek3D();
        var point1 = new Vector4f(x, y, 0, 1).mul(trans);
        // Tooltips are draw in delay callback, so transfer before the call
        if (text.isEmpty() && data.isEmpty()) {
            return;
        }
        addInternal(() -> {
            Font textRenderer = Minecraft.getInstance().font;
            List<ClientTooltipComponent> list = (List) text.stream()
                    .map(Component::getVisualOrderText)
                    .map(ClientTooltipComponent::create)
                    .collect(Util.toMutableList());
            data.ifPresent((datax) -> list.add(list.isEmpty() ? 0 : 1, ClientTooltipComponent.create(datax)));
            int maxDepth = maxLayerDepthByContext.getOrDefault(drawContext, 0);
            pushLayer(maxDepth + 1 - getCurrentDepthLevel());
            try {
                var context = pushMatrix();
                try {
                    context.renderTooltip(
                            textRenderer,
                            list,
                            (int) point1.x,
                            (int) point1.y,
                            DefaultTooltipPositioner.INSTANCE,
                            null);
                } finally {
                    popMatrix();
                }
            } finally {
                popLayer();
            }
        });
    }

    @Override
    public void drawItem(ItemStack stack, int x, int y, int seed, int z) {
        var context = pushMatrix();
        try {
            if (z != 0) {
                pushLayer(z);
            }
            try {
                context.renderItem(stack, x, y, seed);
            } finally {
                if (z != 0) {
                    popLayer();
                }
            }
        } finally {
            popMatrix();
        }
    }

    @Override
    public void drawItemInSlot(TextDrawer textDrawer, ItemStack stack, int x, int y, @Nullable String countOverride) {
        var context = pushMatrix();
        try {
            context.renderItemDecorations(
                    getTextRenderer(TextRenderers.resolve(textDrawer)), stack, x, y, countOverride);
        } finally {
            popMatrix();
        }
    }

    private Font getTextRenderer(TextDrawer textDrawer) {
        if (textDrawer instanceof VanillaTextDrawer vanillaTextDrawer) {
            return vanillaTextDrawer.unwrap();
        }
        throw new IllegalArgumentException("TextDrawer must expose a Minecraft TextRenderer");
    }
}
