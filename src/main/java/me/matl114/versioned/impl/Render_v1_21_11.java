package me.matl114.versioned.impl;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.awt.*;
import java.util.List;
import java.util.function.Function;
import me.matl114.plugins.MainPlugin;
import me.matl114.renderer.TextRenderers;
import me.matl114.utils.render.ColorQuad;
import me.matl114.utils.render.Quad;
import me.matl114.utils.render.UV;
import me.matl114.versioned.api.VRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Vector3f;

public class Render_v1_21_11 implements VRender, VRender.WrapRenderOperation {

    private static Minecraft client() {
        return Minecraft.getInstance();
    }
    // mapping MultiBufferSource - VertexConsumerProvider
    // BufferSource - Immediate
    // PoseStack - MatrixStack
    public static MultiBufferSource.BufferSource getVCP() {
        return client().renderBuffers().bufferSource();
    }

    public static OutlineBufferSource getOutlineVCP() {
        return client().renderBuffers().outlineBufferSource();
    }

    public static final RenderPipeline DEBUG_LINES =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
                    .withLocation(MainPlugin.identifier("pipeline/debug_lines"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .build());

    public static final RenderType LINES = RenderType.create(
            MainPlugin.ID + ":debug_lines",
            RenderSetup.builder(DEBUG_LINES)
                    .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                    .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
                    .sortOnUpload()
                    .createRenderSetup());

    public static final RenderPipeline DEBUG_LINES_STRIP = RenderPipelines.register(RenderPipeline.builder(
                    RenderPipelines.LINES_SNIPPET)
            .withLocation(MainPlugin.identifier("pipeline/debug_lines_strip"))
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH, VertexFormat.Mode.DEBUG_LINE_STRIP)
            .withCull(false)
            .build());

    @ApiStatus.Experimental
    public static final RenderType LINES_STRIP = RenderType.create(
            MainPlugin.ID + ":debug_lines_strip",
            RenderSetup.builder(DEBUG_LINES_STRIP)
                    .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                    .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
                    .sortOnUpload()
                    .createRenderSetup());

    public static final RenderPipeline DEBUG_QUADS =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(MainPlugin.identifier("pipeline/debug_quads"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .build());

    //    public static final RenderPipeline.Snippet POSITION_COLOR_RECT_SNIPPET = RenderPipeline.builder(new
    // RenderPipeline.Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET}).withVertexShader("core/position_color").withFragmentShader("core/position_color").withBlend(BlendFunction.TRANSLUCENT).withDepthWrite(false).withVertexFormat(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.TRIANGLES).buildSnippet();

    public static final RenderPipeline DEBUG_RECTS =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(MainPlugin.identifier("pipeline/debug_rects"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLES)
                    .build());

    public static final RenderType RECTS = RenderType.create(
            MainPlugin.ID + ":debug_rects",
            RenderSetup.builder(DEBUG_RECTS).sortOnUpload().createRenderSetup());

    public static final RenderPipeline DEBUG_RECTS_STRIP =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(MainPlugin.identifier("pipeline/debug_rects"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLE_STRIP)
                    .build());

    public static final RenderType RECTS_STRIP = RenderType.create(
            MainPlugin.ID + ":debug_rects",
            RenderSetup.builder(DEBUG_RECTS_STRIP).sortOnUpload().createRenderSetup());

    public static final RenderType QUADS = RenderType.create(
            MainPlugin.ID + ":debug_quads",
            RenderSetup.builder(DEBUG_QUADS).sortOnUpload().createRenderSetup());

    public static final RenderPipeline DEBUG_QUADS_NO_CULL =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(MainPlugin.identifier("pipeline/debug_quads"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withCull(false)
                    .build());

    public static final RenderPipeline ENTITY_HIGHLIGHT =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.OUTLINE_SNIPPET)
                    .withLocation(MainPlugin.identifier("pipeline/entity_highlight"))
                    .withFragmentShader(MainPlugin.identifier("core/entity_highlight"))
                    .withBlend(BlendFunction.TRANSLUCENT)
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withDepthWrite(false)
                    .withCull(false)
                    .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
                    .build());

    public static Function<Identifier, RenderType> ENTITY_HIGHLIGHT_FACTORY =
            Util.memoize(identifier -> RenderType.create(
                    MainPlugin.ID + ":entity_highlight/" + identifier,
                    RenderSetup.builder(ENTITY_HIGHLIGHT)
                            .withTexture("Sampler0", identifier)
                            .createRenderSetup()));

    public static final RenderType QUADS_NO_CULL = RenderType.create(
            MainPlugin.ID + ":debug_quads",
            RenderSetup.builder(DEBUG_QUADS_NO_CULL).sortOnUpload().createRenderSetup());

    public static final RenderPipeline DEBUG_GUI_3D =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
                    .withLocation(MainPlugin.identifier("pipeline/gui_3d"))
                    .withCull(false)
                    .build());

    public static final RenderType GUI_3D = RenderType.create(
            MainPlugin.ID + ":gui_3d",
            RenderSetup.builder(DEBUG_GUI_3D).sortOnUpload().createRenderSetup());

    public static RenderPipeline DEBUG_GUI_TEXTURE_3D =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
                    .withLocation(Identifier.tryParse("slimefun:pipeline/gui_textured_3d"))
                    .withCull(false)
                    .build());

    public static Function<Identifier, RenderType> GUI_TEXTURE_3D_FACTORY = Util.memoize((identifier -> {
        return RenderType.create(
                MainPlugin.ID + ":gui_textured_3d/" + identifier.toString(),
                RenderSetup.builder(DEBUG_GUI_TEXTURE_3D)
                        .withTexture("Sampler0", identifier)
                        .createRenderSetup());
    }));

    public static Function<Identifier, RenderType> GUI_SPRITE_TEXTURE_3D_FACTORY = Util.memoize((identifier -> {
        return RenderType.create(
                MainPlugin.ID + ":gui_textured_3d/" + identifier.toString(),
                RenderSetup.builder(DEBUG_GUI_TEXTURE_3D)
                        .withTexture("Sampler0", identifier, RenderTypes.MOVING_BLOCK_SAMPLER)
                        .createRenderSetup());
    }));

    public static final SubmitNodeStorage QUEUE = new SubmitNodeStorage();
    public static final ItemFeatureRenderer ITEM_RENDERER = new ItemFeatureRenderer();

    private void createLayer(RenderType layer, RenderCallback callback) {
        MultiBufferSource.BufferSource vcp = getVCP();
        VertexConsumer consumer = vcp.getBuffer(layer);
        callback.draw(this, consumer);
        vcp.endBatch(layer);
    }

    public void createLinesLayer(RenderCallback callback) {
        createLayer(LINES, callback);
    }

    @Override
    public void createLineStripLayer(RenderCallback callback) {
        createLayer(LINES_STRIP, callback);
    }

    public void createQuadsLayer(RenderCallback callback, boolean hasCulling) {
        createLayer(hasCulling ? QUADS : QUADS_NO_CULL, callback);
    }

    public void createTrianglesLayer(RenderCallback callback, boolean hasCulling) {
        createLayer(RECTS, callback);
    }

    @Override
    public void createTriangleStripLayer(RenderCallback callback, boolean hasCulling) {
        createLayer(RECTS_STRIP, callback);
    }

    public void createGuiTexturedLayer(Identifier path, RenderCallback callback) {
        createLayer(GUI_TEXTURE_3D_FACTORY.apply(path), callback);
    }

    public void createSpriteTexturedLayer(TextureAtlasSprite sprite, RenderCallback callback) {
        createLayer(GUI_SPRITE_TEXTURE_3D_FACTORY.apply(sprite.atlasLocation()), callback);
    }

    @Override
    public void createEntityHighlightLayer(Identifier path, RenderCallback callback) {
        createLayer(ENTITY_HIGHLIGHT_FACTORY.apply(path), callback);
    }

    public void createGuiLayer(RenderCallback callback) {
        createLayer(GUI_3D, callback);
    }

    public void drawLines(PoseStack matrixStack, VertexConsumer consumer, List<Vec3> points, int color) {
        PoseStack.Pose entry = matrixStack.last();
        for (var i = 1; i < points.size(); i++) {
            Vector3f prev = points.get(i - 1).toVector3f();
            Vector3f next = points.get(i).toVector3f();
            Vector3f normal = new Vector3f(next).sub(prev).normalize();
            consumer.addVertex(entry, prev)
                    .setColor(color)
                    .setNormal(entry, normal)
                    .setLineWidth(2);
            consumer.addVertex(entry, next)
                    .setColor(color)
                    .setNormal(entry, normal)
                    .setLineWidth(2);
        }
    }

    public void drawLine(PoseStack matrixStack, VertexConsumer consumer, Vec3 prevV, Vec3 nextV, int color) {
        Vector3f prev = prevV.toVector3f();
        Vector3f next = nextV.toVector3f();
        PoseStack.Pose entry = matrixStack.last();
        Vector3f normal = new Vector3f(next).sub(prev).normalize();
        consumer.addVertex(entry, prev).setColor(color).setNormal(entry, normal).setLineWidth(1);
        consumer.addVertex(entry, next).setColor(color).setNormal(entry, normal).setLineWidth(1);
    }

    public void drawOutlinedBox(
            PoseStack matrix4fStack, VertexConsumer bufferBuilder, Vec3 from, Vec3 to, int cachedRenderColor) {
        PoseStack.Pose matrix4f = matrix4fStack.last();
        float minX = (float) from.x();
        float minY = (float) from.y();
        float minZ = (float) from.z();
        float maxX = (float) to.x();
        float maxY = (float) to.y();
        float maxZ = (float) to.z();

        bufferBuilder
                .addVertex(matrix4f, minX, minY, minZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 1, 0, 0)
                .setLineWidth(2);
        bufferBuilder
                .addVertex(matrix4f, maxX, minY, minZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 1, 0, 0)
                .setLineWidth(2);

        bufferBuilder
                .addVertex(matrix4f, maxX, minY, minZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 0, 0, 1)
                .setLineWidth(2);
        bufferBuilder
                .addVertex(matrix4f, maxX, minY, maxZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 0, 0, 1)
                .setLineWidth(2);

        bufferBuilder
                .addVertex(matrix4f, minX, minY, maxZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 1, 0, 0)
                .setLineWidth(2);
        bufferBuilder
                .addVertex(matrix4f, maxX, minY, maxZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 1, 0, 0)
                .setLineWidth(2);

        bufferBuilder
                .addVertex(matrix4f, minX, minY, minZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 0, 0, 1)
                .setLineWidth(2);
        bufferBuilder
                .addVertex(matrix4f, minX, minY, maxZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 0, 0, 1)
                .setLineWidth(2);

        bufferBuilder
                .addVertex(matrix4f, minX, minY, minZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 0, 1, 0)
                .setLineWidth(2);
        bufferBuilder
                .addVertex(matrix4f, minX, maxY, minZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 0, 1, 0)
                .setLineWidth(2);

        bufferBuilder
                .addVertex(matrix4f, maxX, minY, minZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 0, 1, 0)
                .setLineWidth(2);
        bufferBuilder
                .addVertex(matrix4f, maxX, maxY, minZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 0, 1, 0)
                .setLineWidth(2);

        bufferBuilder
                .addVertex(matrix4f, maxX, minY, maxZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 0, 1, 0)
                .setLineWidth(2);
        bufferBuilder
                .addVertex(matrix4f, maxX, maxY, maxZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 0, 1, 0)
                .setLineWidth(2);

        bufferBuilder
                .addVertex(matrix4f, minX, minY, maxZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 0, 1, 0)
                .setLineWidth(2);
        bufferBuilder
                .addVertex(matrix4f, minX, maxY, maxZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 0, 1, 0)
                .setLineWidth(2);

        bufferBuilder
                .addVertex(matrix4f, minX, maxY, minZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 1, 0, 0)
                .setLineWidth(2);
        bufferBuilder
                .addVertex(matrix4f, maxX, maxY, minZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 1, 0, 0)
                .setLineWidth(2);

        bufferBuilder
                .addVertex(matrix4f, maxX, maxY, minZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 0, 0, 1)
                .setLineWidth(2);
        bufferBuilder
                .addVertex(matrix4f, maxX, maxY, maxZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 0, 0, 1)
                .setLineWidth(2);

        bufferBuilder
                .addVertex(matrix4f, minX, maxY, maxZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 1, 0, 0)
                .setLineWidth(2);
        bufferBuilder
                .addVertex(matrix4f, maxX, maxY, maxZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 1, 0, 0)
                .setLineWidth(2);

        bufferBuilder
                .addVertex(matrix4f, minX, maxY, minZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 0, 0, 1)
                .setLineWidth(2);
        bufferBuilder
                .addVertex(matrix4f, minX, maxY, maxZ)
                .setColor(cachedRenderColor)
                .setNormal(matrix4f, 0, 0, 1)
                .setLineWidth(2);
    }

    public void drawSolidBoxQuad(
            PoseStack matrixStack, VertexConsumer bufferBuilder, Vec3 from, Vec3 to, int cachedRenderColor) {
        PoseStack.Pose matrix = matrixStack.last();
        float minX = (float) from.x;
        float minY = (float) from.y;
        float minZ = (float) from.z;
        float maxX = (float) to.x;
        float maxY = (float) to.y;
        float maxZ = (float) to.z;

        bufferBuilder.addVertex(matrix, minX, minY, minZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, maxX, minY, minZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, maxX, minY, maxZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, minX, minY, maxZ).setColor(cachedRenderColor);

        bufferBuilder.addVertex(matrix, minX, maxY, minZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, minX, maxY, maxZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, maxX, maxY, maxZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, maxX, maxY, minZ).setColor(cachedRenderColor);

        bufferBuilder.addVertex(matrix, minX, minY, minZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, minX, maxY, minZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, maxX, maxY, minZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, maxX, minY, minZ).setColor(cachedRenderColor);

        bufferBuilder.addVertex(matrix, maxX, minY, minZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, maxX, maxY, minZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, maxX, maxY, maxZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, maxX, minY, maxZ).setColor(cachedRenderColor);

        bufferBuilder.addVertex(matrix, minX, minY, maxZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, maxX, minY, maxZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, maxX, maxY, maxZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, minX, maxY, maxZ).setColor(cachedRenderColor);

        bufferBuilder.addVertex(matrix, minX, minY, minZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, minX, minY, maxZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, minX, maxY, maxZ).setColor(cachedRenderColor);
        bufferBuilder.addVertex(matrix, minX, maxY, minZ).setColor(cachedRenderColor);
    }

    public void drawSolidBoxTriangle(
            PoseStack matrixStack, VertexConsumer bufferBuilder, Vec3 from, Vec3 to, int cachedRenderColor) {
        PoseStack.Pose matrix = matrixStack.last();

        // 计算最小/最大坐标（支持 from 和 to 任意顺序）
        float minX = (float) Math.min(from.x, to.x);
        float minY = (float) Math.min(from.y, to.y);
        float minZ = (float) Math.min(from.z, to.z);
        float maxX = (float) Math.max(from.x, to.x);
        float maxY = (float) Math.max(from.y, to.y);
        float maxZ = (float) Math.max(from.z, to.z);

        // 解析颜色 (ARGB)
        int a = (cachedRenderColor >> 24) & 0xFF;
        int r = (cachedRenderColor >> 16) & 0xFF;
        int g = (cachedRenderColor >> 8) & 0xFF;
        int b = cachedRenderColor & 0xFF;

        // 定义八个顶点
        Vec3 v000 = new Vec3(minX, minY, minZ);
        Vec3 v100 = new Vec3(maxX, minY, minZ);
        Vec3 v010 = new Vec3(minX, maxY, minZ);
        Vec3 v110 = new Vec3(maxX, maxY, minZ);
        Vec3 v001 = new Vec3(minX, minY, maxZ);
        Vec3 v101 = new Vec3(maxX, minY, maxZ);
        Vec3 v011 = new Vec3(minX, maxY, maxZ);
        Vec3 v111 = new Vec3(maxX, maxY, maxZ);

        // 辅助函数：添加一个三角形（三个顶点，共用颜色，法线可选）
        // 这里为每个面指定正确的法线（用于光照，可选）
        // 注意：顶点顺序从外部看为逆时针 (CCW)

        // 1. 底面 (-Y) —— 从下方看逆时针: v000 -> v100 -> v101 -> v001? 实际需要拆成两个三角形
        // 底面四顶点: v000, v100, v101, v001 (顺序: 从下向上看，逆时针)
        // 三角形1: v000, v100, v101
        // 三角形2: v000, v101, v001
        addTriangle(matrix, bufferBuilder, v000, v100, v101, cachedRenderColor, 0, -1, 0);
        addTriangle(matrix, bufferBuilder, v000, v101, v001, cachedRenderColor, 0, -1, 0);

        // 2. 顶面 (+Y) —— 从上方看逆时针: v010, v011, v111, v110
        // 三角形1: v010, v011, v111
        // 三角形2: v010, v111, v110
        addTriangle(matrix, bufferBuilder, v010, v011, v111, cachedRenderColor, 0, 1, 0);
        addTriangle(matrix, bufferBuilder, v010, v111, v110, cachedRenderColor, 0, 1, 0);

        // 3. 前面 (+Z) —— 从前方看逆时针: v001, v101, v111, v011
        // 三角形1: v001, v101, v111
        // 三角形2: v001, v111, v011
        addTriangle(matrix, bufferBuilder, v001, v101, v111, cachedRenderColor, 0, 0, 1);
        addTriangle(matrix, bufferBuilder, v001, v111, v011, cachedRenderColor, 0, 0, 1);

        // 4. 后面 (-Z) —— 从后方看逆时针: v000, v010, v110, v100
        // 三角形1: v000, v010, v110
        // 三角形2: v000, v110, v100
        addTriangle(matrix, bufferBuilder, v000, v010, v110, cachedRenderColor, 0, 0, -1);
        addTriangle(matrix, bufferBuilder, v000, v110, v100, cachedRenderColor, 0, 0, -1);

        // 5. 左面 (-X) —— 从左方看逆时针: v000, v001, v011, v010
        // 三角形1: v000, v001, v011
        // 三角形2: v000, v011, v010
        addTriangle(matrix, bufferBuilder, v000, v001, v011, cachedRenderColor, -1, 0, 0);
        addTriangle(matrix, bufferBuilder, v000, v011, v010, cachedRenderColor, -1, 0, 0);

        // 6. 右面 (+X) —— 从右方看逆时针: v100, v110, v111, v101
        // 三角形1: v100, v110, v111
        // 三角形2: v100, v111, v101
        addTriangle(matrix, bufferBuilder, v100, v110, v111, cachedRenderColor, 1, 0, 0);
        addTriangle(matrix, bufferBuilder, v100, v111, v101, cachedRenderColor, 1, 0, 0);
    }

    /**
     * 添加一个三角形到 VertexConsumer，指定法线（用于光照）。
     * 顶点顺序为逆时针（CCW）。
     */
    private void addTriangle(
            PoseStack.Pose matrix,
            VertexConsumer consumer,
            Vec3 v1,
            Vec3 v2,
            Vec3 v3,
            int color,
            float nx,
            float ny,
            float nz) {
        consumer.addVertex(matrix, (float) v1.x(), (float) v1.y(), (float) v1.z())
                .setColor(color);

        consumer.addVertex(matrix, (float) v2.x(), (float) v2.y(), (float) v2.z())
                .setColor(color);
        consumer.addVertex(matrix, (float) v3.x(), (float) v3.y(), (float) v3.z())
                .setColor(color);
    }

    //    public void drawSolidBoxTriangle(MatrixStack matrixStack, VertexConsumer consumer,
    //                                     Vec3d from, Vec3d to, int color) {
    //        double minX = from.x, minY = from.y, minZ = from.z;
    //        double maxX = to.x,   maxY = to.y,   maxZ = to.z;
    //        MatrixStack.Entry entry = matrixStack.peek();
    //
    //        // 8 个顶点，索引顺序（下底面四个逆时针，上底面四个逆时针且与下面对应）
    //        Vec3d[] corners = {
    //            new Vec3d(minX, minY, minZ), // 0
    //            new Vec3d(maxX, minY, minZ), // 1
    //            new Vec3d(maxX, minY, maxZ), // 2
    //            new Vec3d(minX, minY, maxZ), // 3
    //            new Vec3d(minX, maxY, minZ), // 4
    //            new Vec3d(maxX, maxY, minZ), // 5
    //            new Vec3d(maxX, maxY, maxZ), // 6
    //            new Vec3d(minX, maxY, maxZ)  // 7
    //        };
    //
    //        // 每个面四个顶点的索引（逆时针从外部看），然后拆成两个三角形 (v0,v1,v2) 和 (v0,v2,v3)
    //        int[][] faces = {
    //            // 底面 (y=minY) : 0,1,2,3
    //            {0,1,2, 0,2,3},
    //            // 顶面 (y=maxY) : 4,5,6,7
    //            {4,5,6, 4,6,7},
    //            // 前面 (z=minZ) : 0,4,5,1
    //            {0,4,5, 0,5,1},
    //            // 后面 (z=maxZ) : 3,7,6,2
    //            {3,7,6, 3,6,2},
    //            // 左面 (x=minX) : 0,3,7,4
    //            {0,3,7, 0,7,4},
    //            // 右面 (x=maxX) : 1,5,6,2
    //            {1,5,6, 1,6,2}
    //        };
    //
    //        for (int[] tri : faces) {
    //            for (int idx : tri) {
    //                Vec3d v = corners[idx];
    //                consumer.vertex(entry, (float)v.x, (float)v.y, (float)v.z).color(color);
    //            }
    //        }
    //    }

    public void drawQuad(PoseStack matrix4f, VertexConsumer bufferBuilder, Quad quad, ColorQuad colorQuad) {
        var matrix4 = matrix4f.last();
        for (int idx = 0; idx < 4; idx++) {
            var vec3d = quad.get(idx);
            int color = colorQuad.get(idx);
            bufferBuilder
                    .addVertex(matrix4, (float) vec3d.x, (float) vec3d.y, (float) vec3d.z)
                    .setColor(color);
        }
    }

    @Override
    public void drawTextCameraCoord(
            FormattedCharSequence orderedText,
            PoseStack stack,
            Vec3 vec3d,
            int displayPositionFlag,
            Color color,
            TextDisplay displayInfo) {
        int xAlign = displayPositionFlag % 3;
        int yAlign = displayPositionFlag / 3;
        var textDrawer = TextRenderers.get();
        int width = textDrawer.getWidth(orderedText);
        float xStart = -((width * xAlign) / 2.0F);
        float yStart = -((textDrawer.getTextHeight() * yAlign) / 2.0F);
        stack.pushPose();
        stack.translate(vec3d.x, vec3d.y, vec3d.z);
        stack.scale(1, -1, 1);
        stack.translate(xStart, yStart, 0);
        textDrawer.draw(
                orderedText,
                0,
                0,
                color.getRGB(),
                false,
                stack.last().pose(),
                getVCP(),
                displayInfo.layerType(),
                displayInfo.backgroundColor(),
                displayInfo.light());
        getVCP().endBatch();
        stack.popPose();
    }

    public void drawTexturedQuad(PoseStack stack, VertexConsumer vertex, Quad quad, UV uv, ColorQuad colorQuad) {
        var entry = stack.last();
        for (var i = 0; i < 4; ++i) {
            Vec3 vec3d = quad.get(i);
            float u = uv.getU(i);
            float v = uv.getV(i);
            int color = colorQuad.get(i);
            vertex.addVertex(entry, (float) vec3d.x, (float) vec3d.y, (float) vec3d.z)
                    .setUv(u, v)
                    .setColor(color);
        }
    }

    @Override
    public void drawItemCameraCoord(
            ItemStack itemStack, PoseStack stack, Vec3 vec3d, ItemDisplayContext context, ItemDisplay displayInfo) {
        boolean bl = Vec3.ZERO.equals(vec3d);
        if (!bl) {
            stack.translate(vec3d.x, vec3d.y, vec3d.z);
        }
        ItemStackRenderState state = new ItemStackRenderState();
        client().getItemModelResolver().updateForTopItem(state, itemStack, context, client().level, null, -999);
        state.submit(stack, QUEUE, displayInfo.light(), displayInfo.overlay(), displayInfo.outlineColor());
        var vcp = getVCP();
        var outlineVcp = getOutlineVCP();
        for (var entry : QUEUE.getSubmitsPerOrder().values()) {
            ITEM_RENDERER.render(entry, vcp, outlineVcp);
            // clear after render
            entry.clear();
        }
        if (!bl) {
            stack.translate(-vec3d.x, -vec3d.y, -vec3d.z);
        }
    }

    public VertexConsumer getSpriteVertexConsumer(VertexConsumer vertexConsumer, TextureAtlasSprite sprite) {
        return new SpriteTexturedVertexConsumer(vertexConsumer, sprite);
    }

    public static class SpriteTexturedVertexConsumer implements VertexConsumer {
        private final VertexConsumer delegate;
        private final TextureAtlasSprite sprite;

        public SpriteTexturedVertexConsumer(VertexConsumer delegate, TextureAtlasSprite sprite) {
            this.delegate = delegate;
            this.sprite = sprite;
        }

        public VertexConsumer addVertex(float x, float y, float z) {
            this.delegate.addVertex(x, y, z);
            return this;
        }

        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            this.delegate.setColor(red, green, blue, alpha);
            return this;
        }

        public VertexConsumer setColor(int argb) {
            this.delegate.setColor(argb);
            return this;
        }

        public VertexConsumer setUv(float u, float v) {
            this.delegate.setUv(this.sprite.getU(u), this.sprite.getV(v));
            return this;
        }

        public VertexConsumer setUv1(int u, int v) {
            this.delegate.setUv1(u, v);
            return this;
        }

        public VertexConsumer setUv2(int u, int v) {
            this.delegate.setUv2(u, v);
            return this;
        }

        public VertexConsumer setNormal(float x, float y, float z) {
            this.delegate.setNormal(x, y, z);
            return this;
        }

        public VertexConsumer setLineWidth(float width) {
            this.delegate.setLineWidth(width);
            return this;
        }

        public void addVertex(
                float x,
                float y,
                float z,
                int color,
                float u,
                float v,
                int overlay,
                int light,
                float normalX,
                float normalY,
                float normalZ) {
            this.delegate.addVertex(
                    x,
                    y,
                    z,
                    color,
                    this.sprite.getU(u),
                    this.sprite.getV(v),
                    overlay,
                    light,
                    normalX,
                    normalY,
                    normalZ);
        }
    }
}
