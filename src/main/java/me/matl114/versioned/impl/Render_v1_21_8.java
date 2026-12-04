package me.matl114.versioned.impl;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.awt.*;
import java.util.Arrays;
import java.util.List;
import me.matl114.hacks.utils.RenderUtils;
import me.matl114.renderer.TextRenderers;
import me.matl114.utils.render.ColorQuad;
import me.matl114.utils.render.Quad;
import me.matl114.utils.render.UV;
import me.matl114.versioned.api.VRender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.*;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.text.OrderedText;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class Render_v1_21_8 implements VRender, VRender.WrapRenderOperation {
    // RGBA
    public int[] cacheRenderColor = new int[4];

    {
        Arrays.fill(cacheRenderColor, 255);
    }

    private static final MinecraftClient mc = MinecraftClient.getInstance();
    // mapping MultiBufferSource - VertexConsumerProvider
    // BufferSource - Immediate
    // PoseStack - MatrixStack
    public static VertexConsumerProvider.Immediate getVCP() {
        return mc.getBufferBuilders().getEntityVertexConsumers();
    }

    public static final RenderPipeline DEBUG_LINES =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.RENDERTYPE_LINES_SNIPPET)
                    .withLocation(Identifier.tryParse("slimefunhelper:pipeline/debug_lines"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .build());

    public static final RenderLayer LINES = RenderLayer.of(
            "slimefunhelper:debug_lines",
            1536,
            DEBUG_LINES,
            RenderLayer.MultiPhaseParameters.builder()
                    .layering(RenderPhase.VIEW_OFFSET_Z_LAYERING)
                    .target(RenderPhase.ITEM_ENTITY_TARGET)
                    .build(false));

    public static final RenderPipeline.Snippet DEBUG_LINES_STRIP_SNIPPET = RenderPipeline.builder(
                    new RenderPipeline.Snippet[] {
                        RenderPipelines.TRANSFORMS_PROJECTION_FOG_SNIPPET, RenderPipelines.GLOBALS_SNIPPET
                    })
            .withVertexShader("core/rendertype_lines")
            .withFragmentShader("core/rendertype_lines")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withCull(false)
            .withVertexFormat(VertexFormats.POSITION_COLOR_NORMAL, VertexFormat.DrawMode.LINES)
            .buildSnippet();

    public static final RenderPipeline DEBUG_LINES_STRIP =
            RenderPipelines.register(RenderPipeline.builder(DEBUG_LINES_STRIP_SNIPPET)
                    .withLocation(Identifier.tryParse("slimefunhelper:pipeline/debug_lines_strip"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .build());

    @ApiStatus.Experimental
    public static final RenderLayer LINES_STRIP = RenderLayer.of(
            "slimefunhelper:debug_lines_strip",
            1536,
            DEBUG_LINES_STRIP,
            RenderLayer.MultiPhaseParameters.builder()
                    .layering(RenderPhase.VIEW_OFFSET_Z_LAYERING)
                    .target(RenderPhase.ITEM_ENTITY_TARGET)
                    .build(false));

    public static final RenderPipeline DEBUG_QUADS =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
                    .withLocation(Identifier.tryParse("slimefunhelper:pipeline/debug_quads"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .build());

    public static final RenderLayer QUADS = RenderLayer.of(
            "slimefunhelper:debug_quads",
            1536,
            false,
            true,
            DEBUG_QUADS,
            RenderLayer.MultiPhaseParameters.builder().build(false));

    private static final RenderPipeline DEBUG_QUADS_NO_CULL =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
                    .withLocation(Identifier.tryParse("slimefunhelper:pipeline/debug_quads_no_cull"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withCull(false)
                    .build());

    private static final RenderLayer QUADS_NO_CULL = RenderLayer.of(
            "slimefunhelper:debug_quads_no_cull",
            1536,
            false,
            true,
            DEBUG_QUADS_NO_CULL,
            RenderLayer.MultiPhaseParameters.builder().build(false));

    private static final RenderPipeline DEBUG_RECTS =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
                    .withLocation(Identifier.tryParse("slimefunhelper:pipeline/debug_rects"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withVertexFormat(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.TRIANGLES)
                    .build());

    private static final RenderLayer RECTS = RenderLayer.of(
            "slimefunhelper:debug_rects",
            1536,
            false,
            true,
            DEBUG_RECTS,
            RenderLayer.MultiPhaseParameters.builder().build(false));

    private static final RenderPipeline DEBUG_RECTS_STRIP =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
                    .withLocation(Identifier.tryParse("slimefunhelper:pipeline/debug_rects_strip"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withVertexFormat(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.TRIANGLE_STRIP)
                    .build());

    private static final RenderLayer RECTS_STRIP = RenderLayer.of(
            "slimefunhelper:debug_rects_strip",
            1536,
            false,
            true,
            DEBUG_RECTS_STRIP,
            RenderLayer.MultiPhaseParameters.builder().build(false));

    private void createLayer(RenderLayer layer, RenderCallback callback) {
        VertexConsumerProvider.Immediate consumers = getEntityVertexConsumers();
        callback.draw(this, consumers.getBuffer(layer));
        consumers.draw(layer);
    }

    @Override
    public VertexConsumer getSpriteVertexConsumer(VertexConsumer vertexConsumer, Sprite sprite) {
        return new SpriteTexturedVertexConsumer(vertexConsumer, sprite);
    }

    @Override
    public VertexConsumerProvider.Immediate getEntityVertexConsumers() {
        return getVCP();
    }

    @Override
    public OutlineVertexConsumerProvider getOutlineVertexConsumers() {
        return mc.getBufferBuilders().getOutlineVertexConsumers();
    }

    @Override
    public RenderPipeline getDebugLinePipeline() {
        return DEBUG_LINES;
    }

    @Override
    public void createLinesLayer(RenderCallback callback) {
        createLayer(LINES, callback);
    }

    @Override
    public void createLineStripLayer(RenderCallback callback) {
        createLayer(LINES_STRIP, callback);
    }

    @Override
    public void createQuadsLayer(RenderCallback callback, boolean hasCulling) {
        createLayer(hasCulling ? QUADS : QUADS_NO_CULL, callback);
    }

    @Override
    public void createTrianglesLayer(RenderCallback callback, boolean hasCulling) {
        createLayer(RECTS, callback);
    }

    @Override
    public void createTriangleStripLayer(RenderCallback callback, boolean hasCulling) {
        createLayer(RECTS_STRIP, callback);
    }

    @Override
    public void createGuiTexturedLayer(Identifier path, RenderCallback callback) {
        createLayer(RenderLayer.getEntityTranslucent(path), callback);
    }

    @Override
    public void createSpriteTexturedLayer(Sprite sprite, RenderCallback callback) {
        VertexConsumerProvider.Immediate consumers = getEntityVertexConsumers();
        VertexConsumer consumer = getSpriteVertexConsumer(
                consumers.getBuffer(RenderLayer.getEntityTranslucent(sprite.getAtlasId())), sprite);
        callback.draw(this, consumer);
        consumers.draw();
    }

    @Override
    public void createEntityHighlightLayer(Identifier path, RenderCallback callback) {
        createLayer(RenderLayer.getEntityTranslucent(path), callback);
    }

    @Override
    public void createGuiLayer(RenderCallback callback) {
        createLayer(QUADS, callback);
    }

    @Override
    public void drawLines(MatrixStack matrixStack, VertexConsumer consumer, List<Vec3d> points, int color) {
        for (int i = 1; i < points.size(); i++) {
            drawLine(matrixStack, consumer, points.get(i - 1), points.get(i), color);
        }
    }

    @Override
    public void drawLine(MatrixStack matrixStack, VertexConsumer consumer, Vec3d prev, Vec3d next, int color) {
        Vector3f from = prev.toVector3f();
        Vector3f to = next.toVector3f();
        Vector3f normal = new Vector3f(to).sub(from).normalize();
        MatrixStack.Entry entry = matrixStack.peek();
        consumer.vertex(entry, from).color(color).normal(entry, normal);
        consumer.vertex(entry, to).color(color).normal(entry, normal);
    }

    @Override
    public void drawOutlinedBox(MatrixStack matrixStack, VertexConsumer consumer, Vec3d from, Vec3d to, int color) {
        Vec3d[] corners = new Vec3d[] {
            new Vec3d(from.x, from.y, from.z), new Vec3d(to.x, from.y, from.z),
            new Vec3d(to.x, from.y, to.z), new Vec3d(from.x, from.y, to.z),
            new Vec3d(from.x, to.y, from.z), new Vec3d(to.x, to.y, from.z),
            new Vec3d(to.x, to.y, to.z), new Vec3d(from.x, to.y, to.z)
        };
        int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}
        };
        for (int[] edge : edges) drawLine(matrixStack, consumer, corners[edge[0]], corners[edge[1]], color);
    }

    @Override
    public void drawSolidBoxQuad(MatrixStack matrixStack, VertexConsumer consumer, Vec3d from, Vec3d to, int color) {
        Vec3d[] corners = new Vec3d[] {
            new Vec3d(from.x, from.y, from.z), new Vec3d(to.x, from.y, from.z),
            new Vec3d(to.x, from.y, to.z), new Vec3d(from.x, from.y, to.z),
            new Vec3d(from.x, to.y, from.z), new Vec3d(to.x, to.y, from.z),
            new Vec3d(to.x, to.y, to.z), new Vec3d(from.x, to.y, to.z)
        };
        int[][] faces = {{0, 1, 2, 3}, {4, 7, 6, 5}, {0, 4, 5, 1}, {1, 5, 6, 2}, {2, 6, 7, 3}, {3, 7, 4, 0}};
        MatrixStack.Entry entry = matrixStack.peek();
        for (int[] face : faces) {
            for (int index : face) {
                Vec3d vertex = corners[index];
                consumer.vertex(entry, (float) vertex.x, (float) vertex.y, (float) vertex.z)
                        .color(color);
            }
        }
    }

    @Override
    public void drawQuad(MatrixStack matrixStack, VertexConsumer consumer, Quad quad, ColorQuad colors) {
        MatrixStack.Entry entry = matrixStack.peek();
        for (int i = 0; i < 4; i++) {
            Vec3d vertex = quad.get(i);
            consumer.vertex(entry, (float) vertex.x, (float) vertex.y, (float) vertex.z)
                    .color(colors.get(i));
        }
    }

    @Override
    public void drawTexturedQuad(MatrixStack matrixStack, VertexConsumer consumer, Quad quad, UV uv, ColorQuad colors) {
        MatrixStack.Entry entry = matrixStack.peek();
        for (int i = 0; i < 4; i++) {
            Vec3d vertex = quad.get(i);
            consumer.vertex(entry, (float) vertex.x, (float) vertex.y, (float) vertex.z)
                    .texture(uv.getU(i), uv.getV(i))
                    .color(colors.get(i));
        }
    }

    @Override
    public void drawTextCameraCoord(
            OrderedText orderedText,
            MatrixStack stack,
            Vec3d center,
            int displayPositionFlag,
            Color color,
            TextDisplay displayInfo) {
        int xAlign = displayPositionFlag % 3;
        int yAlign = displayPositionFlag / 3;
        var textRenderer = TextRenderers.get();
        float xStart = -(textRenderer.getWidth(orderedText) * xAlign / 2.0F);
        float yStart = -(textRenderer.getTextHeight() * yAlign / 2.0F);
        stack.push();
        stack.translate(center.x, center.y, center.z);
        stack.scale(1.0F, -1.0F, 1.0F);
        stack.translate(xStart, yStart, 0.0F);
        textRenderer.draw(
                orderedText,
                0.0F,
                0.0F,
                color.getRGB(),
                displayInfo.shadow(),
                stack.peek().getPositionMatrix(),
                getEntityVertexConsumers(),
                displayInfo.layerType(),
                displayInfo.backgroundColor(),
                displayInfo.light());
        getEntityVertexConsumers().draw();
        stack.pop();
    }

    @Override
    public void drawItemCameraCoord(
            ItemStack itemStack, MatrixStack stack, Vec3d offset, ItemDisplayContext context, ItemDisplay displayInfo) {
        stack.push();
        stack.translate(offset.x, offset.y, offset.z);
        VertexConsumerProvider consumers = getEntityVertexConsumers();
        OutlineVertexConsumerProvider outlineConsumers = null;
        if (displayInfo.outlineColor() != 0) {
            outlineConsumers = getOutlineVertexConsumers();
            int color = displayInfo.outlineColor();
            outlineConsumers.setColor(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24 & 255);
            consumers = outlineConsumers;
        }
        mc.getItemRenderer()
                .renderItem(
                        itemStack,
                        context,
                        displayInfo.light(),
                        displayInfo.overlay(),
                        stack,
                        consumers,
                        mc.world,
                        -999);
        if (outlineConsumers != null) outlineConsumers.draw();
        else getEntityVertexConsumers().draw();
        stack.pop();
    }

    public void drawStripLineVirtual(MatrixStack matrixStack, List<Vec3d> path, Color color) {
        if (path.size() < 2) return;
        VertexConsumerProvider.Immediate vcp = getVCP();
        VertexConsumer consumer = vcp.getBuffer(LINES);
        Vec3d offset = RenderUtils.getCameraPos();
        List<Vec3d> points = path.stream().map(v -> v.subtract(offset)).toList();
        MatrixStack.Entry entry = matrixStack.peek();
        for (var i = 1; i < points.size(); i++) {
            Vector3f prev = points.get(i - 1).toVector3f();
            Vector3f next = points.get(i).toVector3f();
            Vector3f normal = new Vector3f(next).sub(prev).normalize();
            consumer.vertex(entry, prev)
                    .color(color.getRed(), color.getGreen(), color.getBlue(), 255)
                    .normal(entry, normal);
            consumer.vertex(entry, next)
                    .color(color.getRed(), color.getGreen(), color.getBlue(), 255)
                    .normal(entry, normal);
        }
        vcp.draw(LINES);
    }

    public void drawLineVirtual(MatrixStack matrixStack, List<Vec3d> path, Color color) {
        if (path.size() < 2) return;
        VertexConsumerProvider.Immediate vcp = getVCP();
        VertexConsumer consumer = vcp.getBuffer(LINES);
        Vec3d offset = RenderUtils.getCameraPos();
        List<Vec3d> points = path.stream().map(v -> v.subtract(offset)).toList();
        MatrixStack.Entry entry = matrixStack.peek();
        for (var i = 1; i < points.size(); i += 2) {
            Vector3f prev = points.get(i - 1).toVector3f();
            Vector3f next = points.get(i).toVector3f();
            Vector3f normal = new Vector3f(next).sub(prev).normalize();
            consumer.vertex(entry, prev)
                    .color(color.getRed(), color.getGreen(), color.getBlue(), 255)
                    .normal(entry, normal);
            consumer.vertex(entry, next)
                    .color(color.getRed(), color.getGreen(), color.getBlue(), 255)
                    .normal(entry, normal);
        }
        vcp.draw(LINES);
    }

    @Override
    public void drawLineVirtualCameraCoord(MatrixStack matrixStack, List<Vec3d> points, Color color) {
        if (points.size() < 2) return;
        VertexConsumerProvider.Immediate vcp = getVCP();
        VertexConsumer consumer = vcp.getBuffer(LINES);
        MatrixStack.Entry entry = matrixStack.peek();
        for (var i = 1; i < points.size(); i += 2) {
            Vector3f prev = points.get(i - 1).toVector3f();
            Vector3f next = points.get(i).toVector3f();
            Vector3f normal = new Vector3f(next).sub(prev).normalize();
            consumer.vertex(entry, prev)
                    .color(color.getRed(), color.getGreen(), color.getBlue(), 255)
                    .normal(entry, normal);
            consumer.vertex(entry, next)
                    .color(color.getRed(), color.getGreen(), color.getBlue(), 255)
                    .normal(entry, normal);
        }
        vcp.draw(LINES);
    }

    public void drawOutlinedBoxCameraCoord(Matrix4f matrix, Vec3d from, Vec3d to) {
        VertexConsumerProvider.Immediate vcp = getVCP();
        VertexConsumer consumer = vcp.getBuffer(LINES);
        drawOutlinedBox(matrix, consumer, from, to);
        vcp.draw(LINES);
    }

    public void drawOutlinedBox(Matrix4f matrix4f, VertexConsumer bufferBuilder, Vec3d from, Vec3d to) {
        float minX = (float) from.getX();
        float minY = (float) from.getY();
        float minZ = (float) from.getZ();
        float maxX = (float) to.getX();
        float maxY = (float) to.getY();
        float maxZ = (float) to.getZ();

        bufferBuilder
                .vertex(matrix4f, minX, minY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(1, 0, 0);
        bufferBuilder
                .vertex(matrix4f, maxX, minY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(1, 0, 0);

        bufferBuilder
                .vertex(matrix4f, maxX, minY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(0, 0, 1);
        bufferBuilder
                .vertex(matrix4f, maxX, minY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(0, 0, 1);

        bufferBuilder
                .vertex(matrix4f, minX, minY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(1, 0, 0);
        bufferBuilder
                .vertex(matrix4f, maxX, minY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(1, 0, 0);

        bufferBuilder
                .vertex(matrix4f, minX, minY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(0, 0, 1);
        bufferBuilder
                .vertex(matrix4f, minX, minY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(0, 0, 1);

        bufferBuilder
                .vertex(matrix4f, minX, minY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(0, 1, 0);
        bufferBuilder
                .vertex(matrix4f, minX, maxY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(0, 1, 0);

        bufferBuilder
                .vertex(matrix4f, maxX, minY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(0, 1, 0);
        bufferBuilder
                .vertex(matrix4f, maxX, maxY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(0, 1, 0);

        bufferBuilder
                .vertex(matrix4f, maxX, minY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(0, 1, 0);
        bufferBuilder
                .vertex(matrix4f, maxX, maxY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(0, 1, 0);

        bufferBuilder
                .vertex(matrix4f, minX, minY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(0, 1, 0);
        bufferBuilder
                .vertex(matrix4f, minX, maxY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(0, 1, 0);

        bufferBuilder
                .vertex(matrix4f, minX, maxY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(1, 0, 0);
        bufferBuilder
                .vertex(matrix4f, maxX, maxY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(1, 0, 0);

        bufferBuilder
                .vertex(matrix4f, maxX, maxY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(0, 0, 1);
        bufferBuilder
                .vertex(matrix4f, maxX, maxY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(0, 0, 1);

        bufferBuilder
                .vertex(matrix4f, minX, maxY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(1, 0, 0);
        bufferBuilder
                .vertex(matrix4f, maxX, maxY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(1, 0, 0);

        bufferBuilder
                .vertex(matrix4f, minX, maxY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(0, 0, 1);
        bufferBuilder
                .vertex(matrix4f, minX, maxY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .normal(0, 0, 1);
    }

    public void drawSolidBoxCameraCoord(Matrix4f matrix, Vec3d from, Vec3d to) {
        VertexConsumerProvider.Immediate vcp = getVCP();
        VertexConsumer consumer = vcp.getBuffer(QUADS);
        drawSolidBox(matrix, consumer, from, to);
        vcp.draw(QUADS);
    }

    public void drawSolidBox(Matrix4f matrix, VertexConsumer bufferBuilder, Vec3d from, Vec3d to) {
        float minX = (float) from.x;
        float minY = (float) from.y;
        float minZ = (float) from.z;
        float maxX = (float) to.x;
        float maxY = (float) to.y;
        float maxZ = (float) to.z;

        bufferBuilder
                .vertex(matrix, minX, minY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, maxX, minY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, maxX, minY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, minX, minY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);

        bufferBuilder
                .vertex(matrix, minX, maxY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, minX, maxY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, maxX, maxY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, maxX, maxY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);

        bufferBuilder
                .vertex(matrix, minX, minY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, minX, maxY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, maxX, maxY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, maxX, minY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);

        bufferBuilder
                .vertex(matrix, maxX, minY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, maxX, maxY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, maxX, maxY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, maxX, minY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);

        bufferBuilder
                .vertex(matrix, minX, minY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, maxX, minY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, maxX, maxY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, minX, maxY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);

        bufferBuilder
                .vertex(matrix, minX, minY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, minX, minY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, minX, maxY, maxZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix, minX, maxY, minZ)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
    }

    public void drawQuadCameraCoord(Matrix4f matrix4f, Vec3d a, Vec3d b, Vec3d c, Vec3d d) {
        VertexConsumerProvider.Immediate vcp = getVCP();
        VertexConsumer bufferBuilder = vcp.getBuffer(QUADS);
        bufferBuilder
                .vertex(matrix4f, (float) a.x, (float) a.y, (float) a.z)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix4f, (float) b.x, (float) b.y, (float) b.z)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix4f, (float) c.x, (float) c.y, (float) c.z)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .vertex(matrix4f, (float) d.x, (float) d.y, (float) d.z)
                .color(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        vcp.draw(QUADS);
    }

    public void setAsShaderColor(Color color, float opacity) {
        cacheRenderColor[0] = color.getRed();
        cacheRenderColor[1] = color.getGreen();
        cacheRenderColor[2] = color.getBlue();
        cacheRenderColor[3] = (int) (opacity * 255.0F);
    }
}
