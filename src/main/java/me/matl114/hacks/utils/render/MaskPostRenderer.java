package me.matl114.hacks.utils.render;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import me.matl114.plugins.MainPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.PerspectiveProjectionMatrixBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class MaskPostRenderer {
    private static final RenderPipeline CAPTURE =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
                    .withLocation(MainPlugin.identifier("pipeline/mask_capture"))
                    .withFragmentShader(MainPlugin.identifier("core/mask_capture"))
                    .withCull(false)
                    .withDepthWrite(false)
                    .build());
    private static final RenderPipeline SOLID =
            RenderPipelines.register(RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
                    .withLocation(MainPlugin.identifier("pipeline/mask_solid"))
                    .withCull(false)
                    .withDepthWrite(false)
                    .build());
    private static final RenderPipeline FACE = postPipeline("pipeline/mask_face", "core/mask_face");
    private static final RenderPipeline OUTLINE = postPipeline("pipeline/mask_outline", "core/mask_outline");

    private final Map<ResourceLocation, RenderType> texturedLayers = new HashMap<>();
    private TextureTarget framebuffer;
    private final RenderStateShard.OutputStateShard target =
            new RenderStateShard.OutputStateShard("model_mask", () -> framebuffer);
    private RenderType solidLayer;
    private PerspectiveProjectionMatrixBuffer projection;

    public record Quad(Vec3[] vertices, float[] u, float[] v, ResourceLocation texture) {}

    private static RenderPipeline postPipeline(String location, String fragment) {
        return RenderPipelines.register(RenderPipeline.builder()
                .withLocation(MainPlugin.identifier(location))
                .withVertexShader(MainPlugin.identifier("core/mask_screenquad"))
                .withFragmentShader(MainPlugin.identifier(fragment))
                .withSampler("InSampler")
                .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
                .withBlend(BlendFunction.TRANSLUCENT)
                .withDepthWrite(false)
                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
                .build());
    }

    public void draw(
            List<Quad> quads, Matrix4f modelViewMatrix, Matrix4f projectionMatrix, int faceColor, int outlineColor) {
        if (quads.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        int width = mc.getWindow().getWidth();
        int height = mc.getWindow().getHeight();
        if (width <= 0 || height <= 0) return;
        ensureFramebuffer(width, height);

        RenderSystem.getDevice().createCommandEncoder().clearColorTexture(framebuffer.getColorTexture(), 0);
        RenderSystem.backupProjectionMatrix();
        var modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.set(modelViewMatrix);
        try {
            RenderSystem.setProjectionMatrix(projection.getBuffer(projectionMatrix), ProjectionType.PERSPECTIVE);
            try (ByteBufferBuilder allocator = new ByteBufferBuilder(4096)) {
                MultiBufferSource.BufferSource consumers = MultiBufferSource.immediate(allocator);
                for (Quad quad : quads) {
                    RenderType layer = quad.texture() == null ? solidLayer : layer(quad.texture());
                    VertexConsumer consumer = consumers.getBuffer(layer);
                    for (int i = 0; i < 4; i++) {
                        Vec3 vertex = quad.vertices()[i];
                        consumer.addVertex((float) vertex.x, (float) vertex.y, (float) vertex.z);
                        if (quad.texture() != null) consumer.setUv(quad.u()[i], quad.v()[i]);
                        consumer.setColor(-1);
                    }
                }
                consumers.endBatch();
            }
        } finally {
            modelView.popMatrix();
            RenderSystem.restoreProjectionMatrix();
        }

        if (ARGB.alpha(faceColor) > 0) composite(mc, FACE, faceColor);
        if (ARGB.alpha(outlineColor) > 0) composite(mc, OUTLINE, outlineColor);
    }

    private void ensureFramebuffer(int width, int height) {
        if (framebuffer == null) {
            framebuffer = new TextureTarget("Model mask", width, height, false);
            projection = new PerspectiveProjectionMatrixBuffer("model mask");
            solidLayer = RenderType.create(
                    "model_mask_solid",
                    256,
                    SOLID,
                    RenderType.CompositeState.builder().setOutputState(target).createCompositeState(false));
        } else if (framebuffer.width != width || framebuffer.height != height) {
            framebuffer.resize(width, height);
        }
    }

    private RenderType layer(ResourceLocation texture) {
        return texturedLayers.computeIfAbsent(
                texture,
                id -> RenderType.create(
                        "model_mask/" + id,
                        256,
                        CAPTURE,
                        RenderType.CompositeState.builder()
                                .setTextureState(new RenderStateShard.TextureStateShard(id, false))
                                .setOutputState(target)
                                .createCompositeState(false)));
    }

    private void composite(Minecraft mc, RenderPipeline pipeline, int color) {
        var slice = RenderSystem.getDynamicUniforms()
                .writeTransform(
                        new Matrix4f(),
                        new Vector4f(
                                ARGB.red(color) / 255.0F,
                                ARGB.green(color) / 255.0F,
                                ARGB.blue(color) / 255.0F,
                                ARGB.alpha(color) / 255.0F),
                        new Vector3f(),
                        new Matrix4f(),
                        0.0F);
        try (RenderPass pass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(
                        () -> "Model mask composite",
                        mc.getMainRenderTarget().getColorTextureView(),
                        OptionalInt.empty())) {
            pass.setPipeline(pipeline);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", slice);
            pass.bindSampler("InSampler", framebuffer.getColorTextureView());
            pass.draw(0, 3);
        }
    }
}
