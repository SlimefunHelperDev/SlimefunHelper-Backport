package me.matl114.hacks.utils.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import it.unimi.dsi.fastutil.objects.Object2ObjectSortedMaps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import me.matl114.accessors.access.RenderLayerAccess;
import me.matl114.events.RenderListener;
import me.matl114.hacks.utils.RenderUtils;
import me.matl114.utils.collections.IndexEntry;
import me.matl114.utils.render.RenderCollector;
import me.matl114.utils.render.UV;
import me.matl114.versioned.api.VDrawContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public abstract class EntityModelCollector implements RenderCollector<Entity> {

    protected final List<IndexEntry<Entity>> entities = new ArrayList<>();
    private final List<IndexEntry<CapturedQuad>> capturedQuads = new ArrayList<>();
    protected final MaskPostRenderer maskRenderer = new MaskPostRenderer();
    private final EntityVertexConsumerProvider vertexConsumers;
    private final Supplier<OutlineBufferSource> outlineVertexConsumers;

    protected EntityModelCollector() {
        this(() -> NoopOutlineVertexConsumerProvider.INSTANCE);
    }

    protected EntityModelCollector(Supplier<OutlineBufferSource> outlineVertexConsumers) {
        this.outlineVertexConsumers = outlineVertexConsumers;
        this.vertexConsumers = new EntityVertexConsumerProvider(this::captureQuad, outlineVertexConsumers);
    }

    @Override
    public void submit(Entity entity, int color) {
        entities.add(new IndexEntry<>(color, entity));
    }

    @Override
    public void clear() {
        entities.clear();
        clearCaptured();
    }

    public static void captureItemQuads(
            MultiBufferSource provider, PoseStack matrices, List<BakedQuad> quads, RenderType layer) {
        if (provider instanceof EntityVertexConsumerProvider collector) {
            collector.captureItem(matrices, quads, layer);
        }
    }

    public static void finishItemQuads(MultiBufferSource provider) {
        if (provider instanceof EntityVertexConsumerProvider collector) {
            collector.finishItem();
        }
    }

    @Override
    public final void render3D(PoseStack matrices, float partialTick) {
        if (entities.isEmpty()) return;
        EntityRenderDispatcher entityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        for (IndexEntry<Entity> entry : entities) {
            clearCaptured();
            try {
                OutlineBufferSource outlineConsumers = outlineVertexConsumers.get();
                if (outlineConsumers != NoopOutlineVertexConsumerProvider.INSTANCE) {
                    int color = entry.index();
                    outlineConsumers.setColor(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24 & 255);
                }
                vertexConsumers.setColor(entry.index());
                submitEntity(entityRenderDispatcher, entry.val(), partialTick, entry.index());
                vertexConsumers.finishCapture();
                if (outlineConsumers != NoopOutlineVertexConsumerProvider.INSTANCE) outlineConsumers.endOutlineBatch();
                renderCollected(matrices);
            } finally {
                clearCaptured();
            }
        }
    }

    @Override
    public void render2D(VDrawContext vDrawContext, float partialTick) {
        renderQuads2D(
                partialTick,
                (quads, camera, projection, color) -> maskRenderer.draw(quads, camera, projection, color, 0));
    }

    protected final void renderQuads2D(float partialTick, MaskConsumer consumer) {
        if (entities.isEmpty()) return;

        EntityRenderDispatcher entityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        Matrix4f camera = RenderListener.getWorldModelViewMatrix();
        Matrix4f projection = RenderListener.getWorldBasicProjectionMatrix();
        for (IndexEntry<Entity> entry : entities) {
            clearCaptured();
            try {
                vertexConsumers.setColor(entry.index());
                submitEntity(entityRenderDispatcher, entry.val(), partialTick, entry.index());
                vertexConsumers.finishCapture();

                List<MaskPostRenderer.Quad> quads = new ArrayList<>();
                for (IndexEntry<CapturedQuad> captured : capturedQuads) {
                    Vec3[] vertices = captured.val().vertices();
                    if (vertices.length == 4) {
                        ResourceLocation texture = captured.val().texture();
                        if (texture == null && captured.val().sprite() != null) {
                            texture = captured.val().sprite().atlasLocation();
                        }
                        quads.add(new MaskPostRenderer.Quad(
                                vertices, captured.val().us(), captured.val().vs(), texture));
                    }
                }
                consumer.accept(quads, camera, projection, entry.index());
            } finally {
                clearCaptured();
            }
        }
    }

    @FunctionalInterface
    protected interface MaskConsumer {
        void accept(List<MaskPostRenderer.Quad> quads, Matrix4f camera, Matrix4f projection, int color);
    }

    private void captureQuad(CapturedQuad quad, int color) {
        capturedQuads.add(new IndexEntry<>(color, quad));
        collectQuad(quad, color);
    }

    private void clearCaptured() {
        capturedQuads.clear();
        clearCollected();
    }

    private void submitEntity(
            EntityRenderDispatcher entityRenderDispatcher, Entity entity, float partialTick, int color) {
        EntityRenderer renderer = entityRenderDispatcher.getRenderer(entity);
        EntityRenderState state = renderer.createRenderState(entity, partialTick);
        state.nameTag = null;
        state.leashStates = null;
        state.displayFireAnimation = false;
        configureRenderState(state, color);

        Vec3 cameraPos = RenderUtils.getCameraPos();
        Vec3 positionOffset = renderer.getRenderOffset(state);
        PoseStack entityMatrices = new PoseStack();
        entityMatrices.pushPose();
        Vec3 lerpedPos = entity.getPosition(partialTick);
        entityMatrices.translate(
                lerpedPos.x - cameraPos.x + positionOffset.x,
                lerpedPos.y - cameraPos.y + positionOffset.y,
                lerpedPos.z - cameraPos.z + positionOffset.z);
        try {
            renderer.render(
                    state,
                    entityMatrices,
                    vertexConsumers,
                    entityRenderDispatcher.getPackedLightCoords(entity, partialTick));
        } finally {
            entityMatrices.popPose();
        }
    }

    protected abstract void collectQuad(CapturedQuad quad, int color);

    protected abstract void renderCollected(PoseStack matrices);

    protected abstract void clearCollected();

    protected void configureRenderState(EntityRenderState state, int color) {}

    protected record CapturedQuad(
            Vec3[] vertices, UV uv, ResourceLocation texture, TextureAtlasSprite sprite, float[] us, float[] vs) {}

    @FunctionalInterface
    private interface QuadConsumer {
        void accept(CapturedQuad quad, int color);
    }

    private static final class EntityVertexConsumerProvider extends MultiBufferSource.BufferSource {
        private final Map<RenderType, VertexConsumer> buffers = new HashMap<>();
        private final QuadConsumer quadConsumer;
        private final Supplier<OutlineBufferSource> outlineVertexConsumers;
        private int color;
        private int itemCaptureDepth;

        private EntityVertexConsumerProvider(
                QuadConsumer quadConsumer, Supplier<OutlineBufferSource> outlineVertexConsumers) {
            super(null, Object2ObjectSortedMaps.emptyMap());
            this.quadConsumer = quadConsumer;
            this.outlineVertexConsumers = outlineVertexConsumers;
        }

        private void setColor(int color) {
            this.color = color;
        }

        private void finishCapture() {
            for (VertexConsumer buffer : buffers.values()) {
                ((EntityVertexConsumer) buffer).finishCapture();
            }
        }

        private void captureItem(PoseStack matrices, List<BakedQuad> quads, RenderType layer) {
            itemCaptureDepth++;
            ResourceLocation texture =
                    RenderLayerAccess.of(layer).getRenderTexture().orElse(null);
            Matrix4f transform = matrices.last().pose();
            for (BakedQuad baked : quads) {
                Vec3[] vertices = new Vec3[4];
                float[] us = new float[4];
                float[] vs = new float[4];
                int[] vertexData = baked.vertices();
                for (int i = 0; i < 4; i++) {
                    int offset = i * 8;
                    Vector3f position = transform.transformPosition(
                            new Vector3f(
                                    Float.intBitsToFloat(vertexData[offset]),
                                    Float.intBitsToFloat(vertexData[offset + 1]),
                                    Float.intBitsToFloat(vertexData[offset + 2])),
                            new Vector3f());
                    vertices[i] = new Vec3(position.x, position.y, position.z);
                    us[i] = Float.intBitsToFloat(vertexData[offset + 4]);
                    vs[i] = Float.intBitsToFloat(vertexData[offset + 5]);
                }
                quadConsumer.accept(
                        new CapturedQuad(vertices, new UV(us[0], vs[0], us[2], vs[2]), texture, baked.sprite(), us, vs),
                        color);
            }
        }

        private void finishItem() {
            itemCaptureDepth--;
        }

        @Override
        public VertexConsumer getBuffer(RenderType layer) {
            if (layer.isOutline() || layer.outline().isPresent()) {
                return outlineVertexConsumers.get().getBuffer(layer);
            }
            if (itemCaptureDepth > 0 || layer.mode() != VertexFormat.Mode.QUADS) {
                return new NoopVertexConsumer();
            }
            return buffers.computeIfAbsent(
                    layer,
                    ignored -> new EntityVertexConsumer(
                            quadConsumer,
                            () -> color,
                            RenderLayerAccess.of(layer).getRenderTexture().orElse(null)));
        }

        @Override
        public void endBatch() {}

        @Override
        public void endLastBatch() {}

        @Override
        public void endBatch(RenderType layer) {}
    }

    private static final class EntityVertexConsumer implements VertexConsumer {
        private final QuadConsumer quadConsumer;
        private final java.util.function.IntSupplier colorSupplier;
        private final Vec3[] vertices = new Vec3[4];
        private final float[] us = new float[4];
        private final float[] vs = new float[4];
        private int count;
        private int currentVertex;
        private ResourceLocation texture;

        private EntityVertexConsumer(
                QuadConsumer quadConsumer, java.util.function.IntSupplier colorSupplier, ResourceLocation identifier) {
            this.quadConsumer = quadConsumer;
            this.colorSupplier = colorSupplier;
            this.texture = identifier;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            if (count == 4) finishCapture();
            currentVertex = count;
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
            us[currentVertex] = u;
            vs[currentVertex] = v;
            if (count == 4) finishCapture();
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
            if (count == 4) finishCapture();
            return this;
        }

        private void finishCapture() {
            if (count == 4) {
                quadConsumer.accept(
                        new CapturedQuad(
                                vertices.clone(),
                                new UV(us[0], vs[0], us[2], vs[2]),
                                texture,
                                null,
                                us.clone(),
                                vs.clone()),
                        colorSupplier.getAsInt());
            }
            count = 0;
            currentVertex = 0;
        }

        public VertexConsumer lineWidth(float width) {
            return this;
        }
    }

    private static final class NoopVertexConsumer implements VertexConsumer {

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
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
            return this;
        }

        public VertexConsumer lineWidth(float width) {
            return this;
        }
    }

    private static final class NoopImmediateVertexConsumerProvider extends MultiBufferSource.BufferSource {
        private static final NoopImmediateVertexConsumerProvider INSTANCE = new NoopImmediateVertexConsumerProvider();

        private NoopImmediateVertexConsumerProvider() {
            super(null, Object2ObjectSortedMaps.emptyMap());
        }

        @Override
        public VertexConsumer getBuffer(RenderType layer) {
            return new NoopVertexConsumer();
        }

        @Override
        public void endBatch() {}

        @Override
        public void endLastBatch() {}

        @Override
        public void endBatch(RenderType layer) {}
    }

    private static final class GuardedOutlineVertexConsumerProvider extends OutlineBufferSource {
        private final OutlineBufferSource delegate;

        private GuardedOutlineVertexConsumerProvider(OutlineBufferSource delegate) {
            super(Minecraft.getInstance().renderBuffers().bufferSource());
            this.delegate = delegate;
        }

        @Override
        public VertexConsumer getBuffer(RenderType layer) {
            if (!layer.isOutline() && layer.outline().isEmpty()) {
                return new NoopVertexConsumer();
            }
            return delegate.getBuffer(layer);
        }

        @Override
        public void setColor(int red, int green, int blue, int alpha) {
            delegate.setColor(red, green, blue, alpha);
        }

        @Override
        public void endOutlineBatch() {
            delegate.endOutlineBatch();
        }
    }

    private static final class NoopOutlineVertexConsumerProvider extends OutlineBufferSource {
        private static final NoopOutlineVertexConsumerProvider INSTANCE = new NoopOutlineVertexConsumerProvider();

        private NoopOutlineVertexConsumerProvider() {
            super(NoopImmediateVertexConsumerProvider.INSTANCE);
        }

        @Override
        public VertexConsumer getBuffer(RenderType layer) {
            return new NoopVertexConsumer();
        }

        @Override
        public void endOutlineBatch() {}
    }
}
