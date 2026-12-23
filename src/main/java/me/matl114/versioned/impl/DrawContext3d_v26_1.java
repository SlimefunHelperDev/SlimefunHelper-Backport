package me.matl114.versioned.impl;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import me.matl114.versioned.accessors.GuiRendererAccess;
import me.matl114.versioned.api.VDrawContext3d;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/**
 * Draws GUI elements on a world-facing plane.
 *
 * <p>GUI drawing is element driven: a DrawContext only records states, and GuiRenderer turns them into quads. This class
 * lets a separate GuiRenderer prepare the recorded states, so layering, item lighting and glyphs are the same as on the
 * screen while the renderer and item atlas of the screen stay untouched, and only replaces the final draw: the model view matrix is the world matrix instead of the screen one.
 *
 * <p>Limitations: SpecialGuiElementRenderState is ignored, and scissor areas only discard elements that are completely
 * outside, since a screen space scissor can not describe a rectangle on a rotated plane.
 */
public final class DrawContext3d_v26_1 extends GuiGraphicsExtractor implements VDrawContext3d {
    private static @Nullable GuiRenderer planeRenderer;

    private final Matrix4f planeMatrix;

    private @Nullable RenderPipeline batchPipeline;
    private @Nullable TextureSetup batchTextures;
    private @Nullable BufferBuilder batchBuffer;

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
        Minecraft client = Minecraft.getInstance();
        extractDeferredElements(0, 0, 0.0F);
        // Item preparation shares the queue and the buffers of the world, so submit pending world draws first
        client.gameRenderer.featureRenderDispatcher().renderAllFeatures();
        Render_v26_1.getVCP().endBatch();

        GpuBufferSlice fog = RenderSystem.getShaderFog();
        RenderSystem.setShaderFog(client.gameRenderer.fogRenderer.getBuffer(FogRenderer.FogMode.NONE));
        try {
            prepareElements(client);
            drawElements(client);
        } finally {
            RenderSystem.setShaderFog(fog);
            this.guiRenderState.reset();
        }
    }

    /** Items are rendered to the GUI item atlas here, which needs a screen-like RenderSystem state. */
    private void prepareElements(Minecraft client) {
        GpuBufferSlice projection = RenderSystem.getProjectionMatrixBuffer();
        ProjectionType projectionType = RenderSystem.getProjectionType();
        GpuBufferSlice lights = RenderSystem.getShaderLights();
        GpuTextureView colorOverride = RenderSystem.outputColorTextureOverride;
        GpuTextureView depthOverride = RenderSystem.outputDepthTextureOverride;
        RenderSystem.getModelViewStack().pushMatrix().identity();
        try {
            int frame = GuiRendererAccess.of(client.gameRenderer.guiRenderer).getFrame();
            GuiRendererAccess.of(getPlaneRenderer(client)).prepareDetachedState(this.guiRenderState, frame);
        } finally {
            RenderSystem.getModelViewStack().popMatrix();
            RenderSystem.outputColorTextureOverride = colorOverride;
            RenderSystem.outputDepthTextureOverride = depthOverride;
            RenderSystem.setShaderLights(lights);
            RenderSystem.setProjectionMatrix(projection, projectionType);
        }
    }

    private static GuiRenderer getPlaneRenderer(Minecraft client) {
        if (planeRenderer == null) {
            var dispatcher = client.gameRenderer.featureRenderDispatcher();
            planeRenderer = new GuiRenderer(
                    new GuiRenderState(),
                    Render_v26_1.getVCP(),
                    dispatcher.getSubmitNodeStorage(),
                    dispatcher,
                    List.of());
        }
        return planeRenderer;
    }

    private void drawElements(Minecraft client) {
        GpuBufferSlice transforms = RenderSystem.getDynamicUniforms()
                .writeTransform(
                        new Matrix4f(RenderSystem.getModelViewMatrix()).mul(planeMatrix),
                        new Vector4f(1.0F, 1.0F, 1.0F, 1.0F),
                        new Vector3f(),
                        new Matrix4f());
        RenderTarget framebuffer = client.gameRenderer.mainRenderTarget();
        this.guiRenderState.forEachElement(
                element -> addToBatch(element, framebuffer, transforms), GuiRenderState.TraverseRange.ALL);
        drawBatch(framebuffer, transforms);
    }

    private void addToBatch(GuiElementRenderState element, RenderTarget framebuffer, GpuBufferSlice transforms) {
        RenderPipeline pipeline = element.pipeline();
        TextureSetup textures = element.textureSetup();
        if (batchBuffer == null || pipeline != batchPipeline || !textures.equals(batchTextures)) {
            drawBatch(framebuffer, transforms);
            batchPipeline = pipeline;
            batchTextures = textures;
            batchBuffer = Tesselator.getInstance().begin(pipeline.getVertexFormatMode(), pipeline.getVertexFormat());
        }
        element.buildVertices(batchBuffer);
    }

    private void drawBatch(RenderTarget framebuffer, GpuBufferSlice transforms) {
        if (batchBuffer == null) {
            return;
        }
        MeshData built = batchBuffer.build();
        batchBuffer = null;
        if (built == null) {
            return;
        }
        try (built) {
            MeshData.DrawState parameters = built.drawState();
            GpuBuffer vertices = parameters.format().uploadImmediateVertexBuffer(built.vertexBuffer());
            RenderSystem.AutoStorageIndexBuffer sequential = RenderSystem.getSequentialBuffer(parameters.mode());
            GpuBuffer indices = sequential.getBuffer(parameters.indexCount());

            GpuTextureView color = RenderSystem.outputColorTextureOverride != null
                    ? RenderSystem.outputColorTextureOverride
                    : framebuffer.getColorTextureView();
            GpuTextureView depth = null;
            if (framebuffer.useDepth) {
                depth = RenderSystem.outputDepthTextureOverride != null
                        ? RenderSystem.outputDepthTextureOverride
                        : framebuffer.getDepthTextureView();
            }
            try (RenderPass pass = RenderSystem.getDevice()
                    .createCommandEncoder()
                    .createRenderPass(
                            () -> "GUI plane in world", color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
                // the GUI pipelines cull back faces, so the plane is only visible from the front
                pass.setPipeline(batchPipeline);
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms", transforms);
                bindTextures(pass, batchPipeline, batchTextures);
                pass.setVertexBuffer(0, vertices);
                pass.setIndexBuffer(indices, sequential.type());
                pass.drawIndexed(0, 0, parameters.indexCount(), 1);
            }
        }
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
            pass.bindTexture("Sampler0", textures.texure0(), sampler);
        }
        if (textures.texure1() != null) {
            pass.bindTexture("Sampler1", textures.texure1(), textures.sampler1());
        }
        if (textures.texure2() != null) {
            pass.bindTexture("Sampler2", textures.texure2(), textures.sampler2());
        }
    }
}
