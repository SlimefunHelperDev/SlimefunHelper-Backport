package me.matl114.versioned.impl;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SpriteCoordinateExpander;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class Render_v1_21_8 implements VRender, VRender.WrapRenderOperation {
    // RGBA
    public int[] cacheRenderColor = new int[4];

    {
        Arrays.fill(cacheRenderColor, 255);
    }

    private static final Minecraft mc = Minecraft.getInstance();
    // mapping MultiBufferSource - VertexConsumerProvider
    // BufferSource - Immediate
    // PoseStack - MatrixStack
    public static MultiBufferSource.BufferSource getVCP() {
        return mc.renderBuffers().bufferSource();
    }

    public static final RenderPipeline DEBUG_LINES =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
                    .withLocation(ResourceLocation.tryParse("slimefunhelper:pipeline/debug_lines"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .build());

    public static final RenderType LINES = RenderType.create(
            "slimefunhelper:debug_lines",
            1536,
            DEBUG_LINES,
            RenderType.CompositeState.builder()
                    .setLayeringState(RenderStateShard.VIEW_OFFSET_Z_LAYERING)
                    .setOutputState(RenderStateShard.ITEM_ENTITY_TARGET)
                    .createCompositeState(false));

    public static final RenderPipeline.Snippet DEBUG_LINES_STRIP_SNIPPET = RenderPipeline.builder(
                    new RenderPipeline.Snippet[] {RenderPipelines.MATRICES_FOG_SNIPPET, RenderPipelines.GLOBALS_SNIPPET
                    })
            .withVertexShader("core/rendertype_lines")
            .withFragmentShader("core/rendertype_lines")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withCull(false)
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES)
            .buildSnippet();

    public static final RenderPipeline DEBUG_LINES_STRIP =
            RenderPipelines.register(RenderPipeline.builder(DEBUG_LINES_STRIP_SNIPPET)
                    .withLocation(ResourceLocation.tryParse("slimefunhelper:pipeline/debug_lines_strip"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .build());

    @ApiStatus.Experimental
    public static final RenderType LINES_STRIP = RenderType.create(
            "slimefunhelper:debug_lines_strip",
            1536,
            DEBUG_LINES_STRIP,
            RenderType.CompositeState.builder()
                    .setLayeringState(RenderStateShard.VIEW_OFFSET_Z_LAYERING)
                    .setOutputState(RenderStateShard.ITEM_ENTITY_TARGET)
                    .createCompositeState(false));

    public static final RenderPipeline DEBUG_QUADS =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(ResourceLocation.tryParse("slimefunhelper:pipeline/debug_quads"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .build());

    public static final RenderType QUADS = RenderType.create(
            "slimefunhelper:debug_quads",
            1536,
            false,
            true,
            DEBUG_QUADS,
            RenderType.CompositeState.builder().createCompositeState(false));

    private static final RenderPipeline DEBUG_QUADS_NO_CULL =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(ResourceLocation.tryParse("slimefunhelper:pipeline/debug_quads_no_cull"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withCull(false)
                    .build());

    private static final RenderType QUADS_NO_CULL = RenderType.create(
            "slimefunhelper:debug_quads_no_cull",
            1536,
            false,
            true,
            DEBUG_QUADS_NO_CULL,
            RenderType.CompositeState.builder().createCompositeState(false));

    private static final RenderPipeline DEBUG_RECTS =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(ResourceLocation.tryParse("slimefunhelper:pipeline/debug_rects"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLES)
                    .build());

    private static final RenderType RECTS = RenderType.create(
            "slimefunhelper:debug_rects",
            1536,
            false,
            true,
            DEBUG_RECTS,
            RenderType.CompositeState.builder().createCompositeState(false));

    private static final RenderPipeline DEBUG_RECTS_STRIP =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(ResourceLocation.tryParse("slimefunhelper:pipeline/debug_rects_strip"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLE_STRIP)
                    .build());

    private static final RenderType RECTS_STRIP = RenderType.create(
            "slimefunhelper:debug_rects_strip",
            1536,
            false,
            true,
            DEBUG_RECTS_STRIP,
            RenderType.CompositeState.builder().createCompositeState(false));

    private void createLayer(RenderType layer, RenderCallback callback) {
        MultiBufferSource.BufferSource consumers = getEntityVertexConsumers();
        callback.draw(this, consumers.getBuffer(layer));
        consumers.endBatch(layer);
    }

    @Override
    public VertexConsumer getSpriteVertexConsumer(VertexConsumer vertexConsumer, TextureAtlasSprite sprite) {
        return new SpriteCoordinateExpander(vertexConsumer, sprite);
    }

    @Override
    public MultiBufferSource.BufferSource getEntityVertexConsumers() {
        return getVCP();
    }

    @Override
    public OutlineBufferSource getOutlineVertexConsumers() {
        return mc.renderBuffers().outlineBufferSource();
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
    public void createGuiTexturedLayer(ResourceLocation path, RenderCallback callback) {
        createLayer(RenderType.entityTranslucent(path), callback);
    }

    @Override
    public void createSpriteTexturedLayer(TextureAtlasSprite sprite, RenderCallback callback) {
        MultiBufferSource.BufferSource consumers = getEntityVertexConsumers();
        VertexConsumer consumer = getSpriteVertexConsumer(
                consumers.getBuffer(RenderType.entityTranslucent(sprite.atlasLocation())), sprite);
        callback.draw(this, consumer);
        consumers.endBatch();
    }

    @Override
    public void createEntityHighlightLayer(ResourceLocation path, RenderCallback callback) {
        createLayer(RenderType.entityTranslucent(path), callback);
    }

    @Override
    public void createGuiLayer(RenderCallback callback) {
        createLayer(QUADS, callback);
    }

    @Override
    public void drawLines(PoseStack matrixStack, VertexConsumer consumer, List<Vec3> points, int color) {
        for (int i = 1; i < points.size(); i++) {
            drawLine(matrixStack, consumer, points.get(i - 1), points.get(i), color);
        }
    }

    @Override
    public void drawLine(PoseStack matrixStack, VertexConsumer consumer, Vec3 prev, Vec3 next, int color) {
        Vector3f from = prev.toVector3f();
        Vector3f to = next.toVector3f();
        Vector3f normal = new Vector3f(to).sub(from).normalize();
        PoseStack.Pose entry = matrixStack.last();
        consumer.addVertex(entry, from).setColor(color).setNormal(entry, normal);
        consumer.addVertex(entry, to).setColor(color).setNormal(entry, normal);
    }

    @Override
    public void drawOutlinedBox(PoseStack matrixStack, VertexConsumer consumer, Vec3 from, Vec3 to, int color) {
        Vec3[] corners = new Vec3[] {
            new Vec3(from.x, from.y, from.z), new Vec3(to.x, from.y, from.z),
            new Vec3(to.x, from.y, to.z), new Vec3(from.x, from.y, to.z),
            new Vec3(from.x, to.y, from.z), new Vec3(to.x, to.y, from.z),
            new Vec3(to.x, to.y, to.z), new Vec3(from.x, to.y, to.z)
        };
        int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}
        };
        for (int[] edge : edges) drawLine(matrixStack, consumer, corners[edge[0]], corners[edge[1]], color);
    }

    @Override
    public void drawSolidBoxQuad(PoseStack matrixStack, VertexConsumer consumer, Vec3 from, Vec3 to, int color) {
        Vec3[] corners = new Vec3[] {
            new Vec3(from.x, from.y, from.z), new Vec3(to.x, from.y, from.z),
            new Vec3(to.x, from.y, to.z), new Vec3(from.x, from.y, to.z),
            new Vec3(from.x, to.y, from.z), new Vec3(to.x, to.y, from.z),
            new Vec3(to.x, to.y, to.z), new Vec3(from.x, to.y, to.z)
        };
        int[][] faces = {{0, 1, 2, 3}, {4, 7, 6, 5}, {0, 4, 5, 1}, {1, 5, 6, 2}, {2, 6, 7, 3}, {3, 7, 4, 0}};
        PoseStack.Pose entry = matrixStack.last();
        for (int[] face : faces) {
            for (int index : face) {
                Vec3 vertex = corners[index];
                consumer.addVertex(entry, (float) vertex.x, (float) vertex.y, (float) vertex.z)
                        .setColor(color);
            }
        }
    }

    @Override
    public void drawQuad(PoseStack matrixStack, VertexConsumer consumer, Quad quad, ColorQuad colors) {
        PoseStack.Pose entry = matrixStack.last();
        for (int i = 0; i < 4; i++) {
            Vec3 vertex = quad.get(i);
            consumer.addVertex(entry, (float) vertex.x, (float) vertex.y, (float) vertex.z)
                    .setColor(colors.get(i));
        }
    }

    @Override
    public void drawTexturedQuad(PoseStack matrixStack, VertexConsumer consumer, Quad quad, UV uv, ColorQuad colors) {
        PoseStack.Pose entry = matrixStack.last();
        for (int i = 0; i < 4; i++) {
            Vec3 vertex = quad.get(i);
            consumer.addVertex(entry, (float) vertex.x, (float) vertex.y, (float) vertex.z)
                    .setUv(uv.getU(i), uv.getV(i))
                    .setColor(colors.get(i));
        }
    }

    @Override
    public void drawTextCameraCoord(
            FormattedCharSequence orderedText,
            PoseStack stack,
            Vec3 center,
            int displayPositionFlag,
            Color color,
            TextDisplay displayInfo) {
        int xAlign = displayPositionFlag % 3;
        int yAlign = displayPositionFlag / 3;
        var textRenderer = TextRenderers.get();
        float xStart = -(textRenderer.getWidth(orderedText) * xAlign / 2.0F);
        float yStart = -(textRenderer.getTextHeight() * yAlign / 2.0F);
        stack.pushPose();
        stack.translate(center.x, center.y, center.z);
        stack.scale(1.0F, -1.0F, 1.0F);
        stack.translate(xStart, yStart, 0.0F);
        textRenderer.draw(
                orderedText,
                0.0F,
                0.0F,
                color.getRGB(),
                displayInfo.shadow(),
                stack.last().pose(),
                getEntityVertexConsumers(),
                displayInfo.layerType(),
                displayInfo.backgroundColor(),
                displayInfo.light());
        getEntityVertexConsumers().endBatch();
        stack.popPose();
    }

    @Override
    public void drawItemCameraCoord(
            ItemStack itemStack, PoseStack stack, Vec3 offset, ItemDisplayContext context, ItemDisplay displayInfo) {
        stack.pushPose();
        stack.translate(offset.x, offset.y, offset.z);
        MultiBufferSource consumers = getEntityVertexConsumers();
        OutlineBufferSource outlineConsumers = null;
        if (displayInfo.outlineColor() != 0) {
            outlineConsumers = getOutlineVertexConsumers();
            int color = displayInfo.outlineColor();
            outlineConsumers.setColor(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24 & 255);
            consumers = outlineConsumers;
        }
        mc.getItemRenderer()
                .renderStatic(
                        itemStack,
                        context,
                        displayInfo.light(),
                        displayInfo.overlay(),
                        stack,
                        consumers,
                        mc.level,
                        -999);
        if (outlineConsumers != null) outlineConsumers.endOutlineBatch();
        else getEntityVertexConsumers().endBatch();
        stack.popPose();
    }

    public void drawStripLineVirtual(PoseStack matrixStack, List<Vec3> path, Color color) {
        if (path.size() < 2) return;
        MultiBufferSource.BufferSource vcp = getVCP();
        VertexConsumer consumer = vcp.getBuffer(LINES);
        Vec3 offset = RenderUtils.getCameraPos();
        List<Vec3> points = path.stream().map(v -> v.subtract(offset)).toList();
        PoseStack.Pose entry = matrixStack.last();
        for (var i = 1; i < points.size(); i++) {
            Vector3f prev = points.get(i - 1).toVector3f();
            Vector3f next = points.get(i).toVector3f();
            Vector3f normal = new Vector3f(next).sub(prev).normalize();
            consumer.addVertex(entry, prev)
                    .setColor(color.getRed(), color.getGreen(), color.getBlue(), 255)
                    .setNormal(entry, normal);
            consumer.addVertex(entry, next)
                    .setColor(color.getRed(), color.getGreen(), color.getBlue(), 255)
                    .setNormal(entry, normal);
        }
        vcp.endBatch(LINES);
    }

    public void drawLineVirtual(PoseStack matrixStack, List<Vec3> path, Color color) {
        if (path.size() < 2) return;
        MultiBufferSource.BufferSource vcp = getVCP();
        VertexConsumer consumer = vcp.getBuffer(LINES);
        Vec3 offset = RenderUtils.getCameraPos();
        List<Vec3> points = path.stream().map(v -> v.subtract(offset)).toList();
        PoseStack.Pose entry = matrixStack.last();
        for (var i = 1; i < points.size(); i += 2) {
            Vector3f prev = points.get(i - 1).toVector3f();
            Vector3f next = points.get(i).toVector3f();
            Vector3f normal = new Vector3f(next).sub(prev).normalize();
            consumer.addVertex(entry, prev)
                    .setColor(color.getRed(), color.getGreen(), color.getBlue(), 255)
                    .setNormal(entry, normal);
            consumer.addVertex(entry, next)
                    .setColor(color.getRed(), color.getGreen(), color.getBlue(), 255)
                    .setNormal(entry, normal);
        }
        vcp.endBatch(LINES);
    }

    @Override
    public void drawLineVirtualCameraCoord(PoseStack matrixStack, List<Vec3> points, Color color) {
        if (points.size() < 2) return;
        MultiBufferSource.BufferSource vcp = getVCP();
        VertexConsumer consumer = vcp.getBuffer(LINES);
        PoseStack.Pose entry = matrixStack.last();
        for (var i = 1; i < points.size(); i += 2) {
            Vector3f prev = points.get(i - 1).toVector3f();
            Vector3f next = points.get(i).toVector3f();
            Vector3f normal = new Vector3f(next).sub(prev).normalize();
            consumer.addVertex(entry, prev)
                    .setColor(color.getRed(), color.getGreen(), color.getBlue(), 255)
                    .setNormal(entry, normal);
            consumer.addVertex(entry, next)
                    .setColor(color.getRed(), color.getGreen(), color.getBlue(), 255)
                    .setNormal(entry, normal);
        }
        vcp.endBatch(LINES);
    }

    public void drawOutlinedBoxCameraCoord(Matrix4f matrix, Vec3 from, Vec3 to) {
        MultiBufferSource.BufferSource vcp = getVCP();
        VertexConsumer consumer = vcp.getBuffer(LINES);
        drawOutlinedBox(matrix, consumer, from, to);
        vcp.endBatch(LINES);
    }

    public void drawOutlinedBox(Matrix4f matrix4f, VertexConsumer bufferBuilder, Vec3 from, Vec3 to) {
        float minX = (float) from.x();
        float minY = (float) from.y();
        float minZ = (float) from.z();
        float maxX = (float) to.x();
        float maxY = (float) to.y();
        float maxZ = (float) to.z();

        bufferBuilder
                .addVertex(matrix4f, minX, minY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(1, 0, 0);
        bufferBuilder
                .addVertex(matrix4f, maxX, minY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(1, 0, 0);

        bufferBuilder
                .addVertex(matrix4f, maxX, minY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(0, 0, 1);
        bufferBuilder
                .addVertex(matrix4f, maxX, minY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(0, 0, 1);

        bufferBuilder
                .addVertex(matrix4f, minX, minY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(1, 0, 0);
        bufferBuilder
                .addVertex(matrix4f, maxX, minY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(1, 0, 0);

        bufferBuilder
                .addVertex(matrix4f, minX, minY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(0, 0, 1);
        bufferBuilder
                .addVertex(matrix4f, minX, minY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(0, 0, 1);

        bufferBuilder
                .addVertex(matrix4f, minX, minY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(0, 1, 0);
        bufferBuilder
                .addVertex(matrix4f, minX, maxY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(0, 1, 0);

        bufferBuilder
                .addVertex(matrix4f, maxX, minY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(0, 1, 0);
        bufferBuilder
                .addVertex(matrix4f, maxX, maxY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(0, 1, 0);

        bufferBuilder
                .addVertex(matrix4f, maxX, minY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(0, 1, 0);
        bufferBuilder
                .addVertex(matrix4f, maxX, maxY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(0, 1, 0);

        bufferBuilder
                .addVertex(matrix4f, minX, minY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(0, 1, 0);
        bufferBuilder
                .addVertex(matrix4f, minX, maxY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(0, 1, 0);

        bufferBuilder
                .addVertex(matrix4f, minX, maxY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(1, 0, 0);
        bufferBuilder
                .addVertex(matrix4f, maxX, maxY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(1, 0, 0);

        bufferBuilder
                .addVertex(matrix4f, maxX, maxY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(0, 0, 1);
        bufferBuilder
                .addVertex(matrix4f, maxX, maxY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(0, 0, 1);

        bufferBuilder
                .addVertex(matrix4f, minX, maxY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(1, 0, 0);
        bufferBuilder
                .addVertex(matrix4f, maxX, maxY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(1, 0, 0);

        bufferBuilder
                .addVertex(matrix4f, minX, maxY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(0, 0, 1);
        bufferBuilder
                .addVertex(matrix4f, minX, maxY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3])
                .setNormal(0, 0, 1);
    }

    public void drawSolidBoxCameraCoord(Matrix4f matrix, Vec3 from, Vec3 to) {
        MultiBufferSource.BufferSource vcp = getVCP();
        VertexConsumer consumer = vcp.getBuffer(QUADS);
        drawSolidBox(matrix, consumer, from, to);
        vcp.endBatch(QUADS);
    }

    public void drawSolidBox(Matrix4f matrix, VertexConsumer bufferBuilder, Vec3 from, Vec3 to) {
        float minX = (float) from.x;
        float minY = (float) from.y;
        float minZ = (float) from.z;
        float maxX = (float) to.x;
        float maxY = (float) to.y;
        float maxZ = (float) to.z;

        bufferBuilder
                .addVertex(matrix, minX, minY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, maxX, minY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, maxX, minY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, minX, minY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);

        bufferBuilder
                .addVertex(matrix, minX, maxY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, minX, maxY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, maxX, maxY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, maxX, maxY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);

        bufferBuilder
                .addVertex(matrix, minX, minY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, minX, maxY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, maxX, maxY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, maxX, minY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);

        bufferBuilder
                .addVertex(matrix, maxX, minY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, maxX, maxY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, maxX, maxY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, maxX, minY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);

        bufferBuilder
                .addVertex(matrix, minX, minY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, maxX, minY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, maxX, maxY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, minX, maxY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);

        bufferBuilder
                .addVertex(matrix, minX, minY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, minX, minY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, minX, maxY, maxZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix, minX, maxY, minZ)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
    }

    public void drawQuadCameraCoord(Matrix4f matrix4f, Vec3 a, Vec3 b, Vec3 c, Vec3 d) {
        MultiBufferSource.BufferSource vcp = getVCP();
        VertexConsumer bufferBuilder = vcp.getBuffer(QUADS);
        bufferBuilder
                .addVertex(matrix4f, (float) a.x, (float) a.y, (float) a.z)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix4f, (float) b.x, (float) b.y, (float) b.z)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix4f, (float) c.x, (float) c.y, (float) c.z)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        bufferBuilder
                .addVertex(matrix4f, (float) d.x, (float) d.y, (float) d.z)
                .setColor(cacheRenderColor[0], cacheRenderColor[1], cacheRenderColor[2], cacheRenderColor[3]);
        vcp.endBatch(QUADS);
    }

    public void setAsShaderColor(Color color, float opacity) {
        cacheRenderColor[0] = color.getRed();
        cacheRenderColor[1] = color.getGreen();
        cacheRenderColor[2] = color.getBlue();
        cacheRenderColor[3] = (int) (opacity * 255.0F);
    }
}
