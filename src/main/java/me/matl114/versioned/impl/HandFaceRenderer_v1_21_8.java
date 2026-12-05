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
import me.matl114.versioned.api.VHandFaceRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class HandFaceRenderer_v1_21_8 implements VHandFaceRenderer {
    private final List<TexturedQuad> quads = new ArrayList<>();
    private final List<ColoredQuad> pending = new ArrayList<>();
    private final MaskPostRenderer maskRenderer = new MaskPostRenderer();
    private boolean collecting;

    @Override
    public void begin() {
        quads.clear();
        collecting = true;
    }

    @Override
    public void submitArm(ModelPart part, PoseStack matrices, ResourceLocation texture, int light) {
        if (collecting && texture != null) part.render(matrices, new QuadCapture(texture), light, 0, -1);
    }

    @Override
    public void submitItem(PoseStack matrices, List<BakedQuad> bakedQuads, RenderType layer, int color) {
        if (!collecting || bakedQuads.isEmpty()) return;
        ResourceLocation texture =
                RenderLayerAccess.of(layer).getRenderTexture().orElse(null);
        Matrix4f transform = new Matrix4f(matrices.last().pose());
        for (BakedQuad baked : bakedQuads) {
            Vec3[] vertices = new Vec3[4];
            float[] us = new float[4];
            float[] vs = new float[4];
            int[] vertexData = baked.vertices();
            for (int i = 0; i < 4; i++) {
                int offset = i * 8;
                Vector3f pos = transform.transformPosition(
                        new Vector3f(
                                Float.intBitsToFloat(vertexData[offset]),
                                Float.intBitsToFloat(vertexData[offset + 1]),
                                Float.intBitsToFloat(vertexData[offset + 2])),
                        new Vector3f());
                vertices[i] = new Vec3(pos.x, pos.y, pos.z);
                us[i] = Float.intBitsToFloat(vertexData[offset + 4]);
                vs[i] = Float.intBitsToFloat(vertexData[offset + 5]);
            }
            quads.add(new TexturedQuad(texture, baked.sprite(), vertices, us, vs));
        }
    }

    @Override
    public void render(int color) {
        collecting = false;
        for (TexturedQuad quad : quads) pending.add(new ColoredQuad(quad, color));
        quads.clear();
    }

    @Override
    public void clear() {
        collecting = false;
        quads.clear();
        pending.clear();
    }

    @Override
    public void render2D(int boundaryColor) {
        if (pending.isEmpty()) return;
        try {
            Minecraft client = Minecraft.getInstance();
            if (client == null || client.getWindow() == null) return;
            int width = client.getWindow().getWidth();
            int height = client.getWindow().getHeight();
            float fov = RenderListener.getHandFov();
            if (width <= 0 || height <= 0 || !Float.isFinite(fov) || fov <= 0.0F) return;

            Matrix4f projection =
                    new Matrix4f().perspective((float) Math.toRadians(fov), (float) width / height, 0.05F, 100.0F);
            Matrix4f modelView = RenderListener.getWorldModelViewMatrix();
            Map<Integer, List<MaskPostRenderer.Quad>> masks = new LinkedHashMap<>();
            for (ColoredQuad colored : pending) {
                TexturedQuad quad = colored.quad();
                ResourceLocation texture = quad.texture() != null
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

    private record TexturedQuad(
            ResourceLocation texture, TextureAtlasSprite sprite, Vec3[] vertices, float[] us, float[] vs) {}

    private record ColoredQuad(TexturedQuad quad, int color) {}

    private final class QuadCapture implements VertexConsumer {
        private final ResourceLocation texture;
        private final Vec3[] vertices = new Vec3[4];
        private final float[] us = new float[4];
        private final float[] vs = new float[4];
        private int count;
        private int current;

        private QuadCapture(ResourceLocation texture) {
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
        public VertexConsumer setUv(float u, float v) {
            us[current] = u;
            vs[current] = v;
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
    }
}
