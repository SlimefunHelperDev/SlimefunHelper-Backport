package me.matl114.versioned.impl;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import me.matl114.versioned.accessors.GuiRendererAccess;
import me.matl114.versioned.api.VDrawContext3d;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * Draws GUI elements on a world-facing plane.
 *
 * <p>GUI drawing is element driven: a DrawContext only records states, and GuiRenderer turns them into quads. This class
 * lets a separate GuiRenderer prepare the recorded states, so layering, item lighting and glyphs are the same as on the
 * screen while the renderer and item atlas of the screen stay untouched, and only replaces the final draw: the model view matrix is the world matrix instead of the screen one.
 *
 * <p>In this version world render tasks run while the frame is still being collected, before the main target is cleared.
 * {@link #render()} therefore only queues the plane, and {@link #flush()} draws all planes once the level is finished.
 *
 * <p>Limitations: PictureInPictureRenderState is ignored, and scissor areas only discard elements that are completely
 * outside, since a screen space scissor can not describe a rectangle on a rotated plane.
 */
public final class DrawContext3d_v26_1 extends GuiGraphicsExtractor implements VDrawContext3d {
    private static final List<Plane> PENDING = new ArrayList<>();

    private static @Nullable GuiRenderer planeRenderer;
    private static @Nullable StagedVertexBuffer vertexBuffer;

    private final Matrix4f planeMatrix;

    public DrawContext3d_v26_1(PoseStack matrices) {
        super(Minecraft.getInstance(), new GuiRenderState(), 0, 0);
        // Tooltips are positioned against the window size, so the plane origin is recorded at the window center
        float centerX = Minecraft.getInstance().getWindow().getGuiScaledWidth() / 2.0F;
        float centerY = Minecraft.getInstance().getWindow().getGuiScaledHeight() / 2.0F;
        pose().translate(centerX, centerY);
        this.planeMatrix = new Matrix4f(matrices.last().pose()).translate(-centerX, -centerY, 0.0F);
    }

    @Override
    public GuiGraphicsExtractor cast() {
        return this;
    }

    @Override
    public void render() {
        extractDeferredElements(0, 0, 0.0F);
        PENDING.add(new Plane(
                this.guiRenderState, RenderSystem.getModelViewMatrixCopy().mul(planeMatrix)));
    }

    /** Drops planes that were not drawn, for example because the last frame failed. */
    public static void discardPending() {
        PENDING.clear();
    }

    /** Draws the queued planes to the main target. The projection of the level must still be active. */
    public static void flush() {
        if (PENDING.isEmpty()) {
            return;
        }
        List<Plane> planes = List.copyOf(PENDING);
        PENDING.clear();

        Minecraft client = Minecraft.getInstance();
        GpuBufferSlice fog = RenderSystem.getShaderFog();
        RenderSystem.setShaderFog(client.gameRenderer.fogRenderer.getBuffer(FogRenderer.FogMode.NONE));
        try {
            prepareElements(client, planes);
            drawElements(client, planes);
        } finally {
            RenderSystem.setShaderFog(fog);
        }
    }

    /** Items are rendered to the GUI item atlas here, which needs a screen-like RenderSystem state. */
    private static void prepareElements(Minecraft client, List<Plane> planes) {
        // All planes are drawn together, so the atlas must have space for all their items: growing it later would close
        // the texture used by the planes prepared before
        Set<Object> items = new HashSet<>();
        for (Plane plane : planes) {
            items.addAll(plane.state().getItemModelIdentities());
        }

        GpuBufferSlice projection = RenderSystem.getProjectionMatrixBuffer();
        ProjectionType projectionType = RenderSystem.getProjectionType();
        GpuBufferSlice lights = RenderSystem.getShaderLights();
        RenderSystem.getModelViewStack().pushMatrix().identity();
        try {
            int frame = GuiRendererAccess.of(client.gameRenderer.guiRenderer).getFrame();
            GuiRendererAccess renderer = GuiRendererAccess.of(getPlaneRenderer(client));
            for (Plane plane : planes) {
                plane.state().getItemModelIdentities().addAll(items);
                renderer.prepareDetachedState(plane.state(), frame);
            }
        } finally {
            RenderSystem.getModelViewStack().popMatrix();
            RenderSystem.setShaderLights(lights);
            RenderSystem.setProjectionMatrix(projection, projectionType);
        }
    }

    private static GuiRenderer getPlaneRenderer(Minecraft client) {
        if (planeRenderer == null) {
            planeRenderer =
                    new GuiRenderer(new GuiRenderState(), client.gameRenderer.featureRenderDispatcher(), List.of());
        }
        return planeRenderer;
    }

    private static void drawElements(Minecraft client, List<Plane> planes) {
        if (vertexBuffer == null) {
            vertexBuffer = new StagedVertexBuffer(() -> "GUI plane in world", 262144);
        }
        StagedVertexBuffer buffer = vertexBuffer;
        try {
            // Buffers can not be written inside a render pass, so everything is uploaded first
            List<Batch> batches = new ArrayList<>();
            for (Plane plane : planes) {
                GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(plane.modelView());
                BatchBuilder builder = new BatchBuilder(buffer, transforms, batches);
                plane.state().forEachElement(builder::add, GuiRenderState.TraverseRange.ALL);
            }
            if (batches.isEmpty()) {
                return;
            }
            for (Batch batch : batches) {
                buffer.requestIndexCount(batch.draw());
            }
            buffer.upload();
            RenderSystem.resizeAllAutoStorageIndexBuffers();

            RenderTarget target = client.gameRenderer.mainRenderTarget();
            try (RenderPass pass = RenderSystem.getDevice()
                    .createCommandEncoder()
                    .createRenderPass(
                            () -> "GUI plane in world",
                            target.getColorTextureView(),
                            Optional.empty(),
                            target.hasDepth() ? target.getDepthTextureView() : null,
                            OptionalDouble.empty())) {
                RenderSystem.bindDefaultUniforms(pass);
                for (Batch batch : batches) {
                    drawBatch(pass, buffer, batch);
                }
            }
        } finally {
            buffer.endFrame();
        }
    }

    private static void drawBatch(RenderPass pass, StagedVertexBuffer buffer, Batch batch) {
        StagedVertexBuffer.ExecuteInfo info = buffer.getExecuteInfo(batch.draw());
        if (info == null) {
            return;
        }
        // the GUI pipelines cull back faces, so the plane is only visible from the front
        pass.setPipeline(RenderSystem.getCompiledPipeline(batch.pipeline()));
        pass.setUniform("DynamicTransforms", batch.transforms());
        bindTextures(pass, batch.pipeline(), batch.textures());
        pass.setVertexBuffer(0, info.vertexBuffer().slice());
        pass.setIndexBuffer(info.indexBuffer(), info.indexType());
        pass.drawIndexed(info.indexCount(), 1, info.firstIndex(), info.baseVertex(), 0);
    }

    private static void bindTextures(RenderPass pass, RenderPipeline pipeline, TextureSetup textures) {
        if (textures.texure0() != null) {
            // Only prepared items use this pipeline. Their atlas matches the GUI scale, not the size on the plane, so
            // nearest sampling would flicker when the plane is far away
            GpuSampler sampler = pipeline == RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA
                    ? RenderSystem.getSamplerCache()
                            .getSampler(
                                    AddressMode.CLAMP_TO_EDGE,
                                    AddressMode.CLAMP_TO_EDGE,
                                    FilterMode.LINEAR,
                                    FilterMode.NEAREST,
                                    false)
                    : textures.sampler0();
            pass.setUniform("Sampler0", textures.texure0(), sampler);
        }
        if (textures.texure1() != null) {
            pass.setUniform("Sampler1", textures.texure1(), textures.sampler1());
        }
        if (textures.texure2() != null) {
            pass.setUniform("Sampler2", textures.texure2(), textures.sampler2());
        }
    }

    private record Plane(GuiRenderState state, Matrix4f modelView) {}

    private record Batch(
            StagedVertexBuffer.Draw draw, RenderPipeline pipeline, TextureSetup textures, GpuBufferSlice transforms) {}

    /** Merges consecutive elements of one plane that share pipeline and textures. */
    private static final class BatchBuilder {
        private final StagedVertexBuffer buffer;
        private final GpuBufferSlice transforms;
        private final List<Batch> output;
        private @Nullable Batch current;

        private BatchBuilder(StagedVertexBuffer buffer, GpuBufferSlice transforms, List<Batch> output) {
            this.buffer = buffer;
            this.transforms = transforms;
            this.output = output;
        }

        private void add(GuiElementRenderState element) {
            RenderPipeline pipeline = element.pipeline();
            TextureSetup textures = element.textureSetup();
            if (current == null || current.pipeline() != pipeline || !textures.equals(current.textures())) {
                current = new Batch(
                        buffer.appendDraw(pipeline.getVertexFormatBinding(0), pipeline.getPrimitiveTopology()),
                        pipeline,
                        textures,
                        transforms);
                output.add(current);
            }
            element.buildVertices(buffer.getVertexBuilder(current.draw()));
        }
    }
}
