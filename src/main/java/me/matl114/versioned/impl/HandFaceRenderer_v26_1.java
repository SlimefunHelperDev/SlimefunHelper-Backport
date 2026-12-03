package me.matl114.versioned.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import me.matl114.accessors.access.RenderLayerAccess;
import me.matl114.events.RenderListener;
import me.matl114.hacks.utils.render.MaskPostRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public final class HandFaceRenderer_v26_1 {
    private final List<TexturedQuad> quads = new ArrayList<>();
    private final List<ColoredQuad> pending = new ArrayList<>();
    private final MaskPostRenderer maskRenderer = new MaskPostRenderer();
    private boolean collecting;

    public HandFaceRenderer_v26_1() {}

    public void begin() {
        quads.clear();
        collecting = true;
    }

    public void submitArm(ModelPart part, PoseStack matrices, Identifier texture, int light) {
        if (!collecting || texture == null) return;
        part.render(matrices, new QuadCapture(texture), light, 0, -1);
    }

    public void submitItem(PoseStack matrices, List<BakedQuad> bakedQuads, RenderType layer, int color) {
        if (!collecting || bakedQuads.isEmpty()) return;
        Identifier texture = RenderLayerAccess.of(layer).getRenderTexture().orElse(null);
        Matrix4f transform = new Matrix4f(matrices.last().pose());
        for (BakedQuad baked : bakedQuads) {
            Vec3[] vertices = new Vec3[4];
            float[] us = new float[4];
            float[] vs = new float[4];
            for (int i = 0; i < 4; i++) {
                Vector3f pos = transform.transformPosition(baked.position(i), new Vector3f());
                vertices[i] = new Vec3(pos.x, pos.y, pos.z);
                long uv = baked.packedUV(i);
                us[i] = UVPair.unpackU(uv);
                vs[i] = UVPair.unpackV(uv);
            }
            quads.add(new TexturedQuad(texture, baked.materialInfo().sprite(), vertices, us, vs));
        }
    }

    public void render(int color) {
        finish(color);
    }

    public void renderDeferred(SubmitNodeCollector queue, int color) {
        collecting = false;
        for (TexturedQuad quad : quads) {
            RenderType layer = quad.texture() == null
                    ? Render_v26_1.QUADS
                    : Render_v26_1.ENTITY_HIGHLIGHT_FACTORY.apply(quad.texture());
            queue.submitCustomGeometry(new PoseStack(), layer, (pose, vertices) -> {
                for (int i = 0; i < quad.vertices().length; i++) {
                    Vec3 point = quad.vertices()[i];
                    vertices.addVertex((float) point.x, (float) point.y, (float) point.z)
                            .setColor(color);
                    if (quad.texture() != null) vertices.setUv(quad.us()[i], quad.vs()[i]);
                }
            });
            queue.submitCustomGeometry(new PoseStack(), Render_v26_1.LINES, (pose, vertices) -> {
                for (int i = 0; i < quad.vertices().length; i++) {
                    Vec3 from = quad.vertices()[i];
                    Vec3 to = quad.vertices()[(i + 1) % quad.vertices().length];
                    vertices.addVertex((float) from.x, (float) from.y, (float) from.z)
                            .setColor(color)
                            .setNormal(0, 0, 1)
                            .setLineWidth(2);
                    vertices.addVertex((float) to.x, (float) to.y, (float) to.z)
                            .setColor(color)
                            .setNormal(0, 0, 1)
                            .setLineWidth(2);
                }
            });
        }
        quads.clear();
    }

    private void finish(int color) {
        collecting = false;
        for (TexturedQuad quad : quads) {
            pending.add(new ColoredQuad(quad, color));
        }
        quads.clear();
    }

    public void clear() {
        collecting = false;
        quads.clear();
        pending.clear();
    }

    private record TexturedQuad(
            Identifier texture, TextureAtlasSprite sprite, Vec3[] vertices, float[] us, float[] vs) {}

    private record ColoredQuad(TexturedQuad quad, int color) {}

    public void render2D(int boundaryColor) {
        if (pending.isEmpty()) return;
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.getWindow() == null) return;
            int framebufferWidth = mc.getWindow().getWidth();
            int framebufferHeight = mc.getWindow().getHeight();
            if (framebufferWidth <= 0 || framebufferHeight <= 0) return;

            float fov = RenderListener.getHandFov();
            if (!Float.isFinite(fov) || fov <= 0.0F) return;
            Matrix4f projection = new Matrix4f()
                    .perspective(
                            (float) Math.toRadians(fov), (float) framebufferWidth / framebufferHeight, 0.05F, 100.0F);
            Matrix4f modelView = RenderListener.getWorldModelViewMatrix();
            Map<Integer, List<MaskPostRenderer.Quad>> masks = new LinkedHashMap<>();
            for (ColoredQuad colored : pending) {
                TexturedQuad quad = colored.quad();
                Identifier texture = quad.texture() != null
                        ? quad.texture()
                        : quad.sprite() != null ? quad.sprite().atlasLocation() : null;
                masks.computeIfAbsent(colored.color(), ignored -> new ArrayList<>())
                        .add(new MaskPostRenderer.Quad(quad.vertices(), quad.us(), quad.vs(), texture));
            }
            for (Map.Entry<Integer, List<MaskPostRenderer.Quad>> entry : masks.entrySet()) {
                maskRenderer.draw(entry.getValue(), modelView, projection, entry.getKey(), boundaryColor);
            }
        } finally {
            pending.clear();
        }
    }

    private final class QuadCapture implements VertexConsumer {
        private final Identifier texture;
        private final Vec3[] vertices = new Vec3[4];
        private final float[] us = new float[4];
        private final float[] vs = new float[4];
        private int count;
        private int current;

        private QuadCapture(Identifier texture) {
            this.texture = texture;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            current = count;
            vertices[count++] = new Vec3(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer setColor(int argb) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            us[current] = u;
            vs[current] = v;
            return this;
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            if (count == 4 && current == 3) {
                quads.add(new TexturedQuad(texture, null, vertices.clone(), us.clone(), vs.clone()));
                count = 0;
                current = 0;
            }
            return this;
        }

        @Override
        public VertexConsumer addVertex(PoseStack.Pose matrix, float x, float y, float z) {
            return addVertex(matrix.pose(), x, y, z);
        }

        @Override
        public VertexConsumer addVertex(Matrix4fc matrix, float x, float y, float z) {
            Vector3f pos = matrix.transformPosition(x, y, z, new Vector3f());
            return addVertex(pos.x, pos.y, pos.z);
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            return this;
        }
    }
}
