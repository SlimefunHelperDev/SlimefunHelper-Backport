package me.matl114.hacks.utils.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import me.matl114.accessors.access.RenderLayerAccess;
import me.matl114.events.RenderListener;
import me.matl114.hacks.utils.RenderUtils;
import me.matl114.utils.collections.IndexEntry;
import me.matl114.utils.render.RenderCollector;
import me.matl114.utils.render.UV;
import me.matl114.versioned.api.VDrawContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public abstract class EntityModelCollector implements RenderCollector<Entity> {
    protected final List<IndexEntry<Entity>> entities = new ArrayList<>();
    private final List<IndexEntry<CapturedQuad>> capturedQuads = new ArrayList<>();
    protected final MaskPostRenderer maskRenderer = new MaskPostRenderer();
    private final CapturingSubmitNodeStorage commandQueue = new CapturingSubmitNodeStorage();

    @Override
    public void submit(Entity entity, int color) {
        entities.add(new IndexEntry<>(color, entity));
    }

    @Override
    public void clear() {
        entities.clear();
        clearCaptured();
    }

    @Override
    public void render3D(PoseStack matrices, float partialTick) {
        if (entities.isEmpty()) return;
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        if (dispatcher == null) return;
        for (IndexEntry<Entity> entry : entities) {
            clearCaptured();
            try {
                commandQueue.setColor(entry.index());
                submitEntity(dispatcher, entry.val(), partialTick, entry.index());
                commandQueue.finishCapture();
                renderCollected(matrices);
            } finally {
                commandQueue.clearCapture();
                clearCaptured();
            }
        }
    }

    @Override
    public void render2D(VDrawContext context, float partialTick) {
        renderQuads2D(
                partialTick,
                (quads, camera, projection, color) -> maskRenderer.draw(quads, camera, projection, color, 0));
    }

    protected final void renderQuads2D(float partialTick, MaskConsumer consumer) {
        if (entities.isEmpty()) return;
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        if (dispatcher == null) return;
        var camera = RenderListener.getWorldModelViewMatrix();
        var projection = RenderListener.getWorldBasicProjectionMatrix();
        for (IndexEntry<Entity> entry : entities) {
            clearCaptured();
            try {
                commandQueue.setColor(entry.index());
                submitEntity(dispatcher, entry.val(), partialTick, entry.index());
                commandQueue.finishCapture();
                List<MaskPostRenderer.Quad> quads = new ArrayList<>();
                for (IndexEntry<CapturedQuad> captured : capturedQuads) {
                    CapturedQuad value = captured.val();
                    if (value.vertices().length == 4) {
                        Identifier texture = value.texture();
                        if (texture == null && value.sprite() != null)
                            texture = value.sprite().atlasLocation();
                        quads.add(new MaskPostRenderer.Quad(value.vertices(), value.us(), value.vs(), texture));
                    }
                }
                consumer.accept(quads, camera, projection, entry.index());
            } finally {
                commandQueue.clearCapture();
                clearCaptured();
            }
        }
    }

    @FunctionalInterface
    protected interface MaskConsumer {
        void accept(
                List<MaskPostRenderer.Quad> quads, org.joml.Matrix4f camera, org.joml.Matrix4f projection, int color);
    }

    private void captureQuad(CapturedQuad quad, int color) {
        capturedQuads.add(new IndexEntry<>(color, quad));
        collectQuad(quad, color);
    }

    private void clearCaptured() {
        capturedQuads.clear();
        clearCollected();
    }

    private void submitEntity(EntityRenderDispatcher dispatcher, Entity entity, float partialTick, int color) {
        EntityRenderState state = dispatcher.extractEntity(entity, partialTick);
        state.nameTag = null;
        state.leashStates = null;
        state.displayFireAnimation = false;
        state.shadowPieces.clear();
        configureRenderState(state, color);

        EntityRenderer renderer = dispatcher.getRenderer(state);
        Vec3 cameraPos = RenderUtils.getCameraPos();
        Vec3 offset = renderer.getRenderOffset(state);
        Vec3 position = entity.getPosition(partialTick);
        PoseStack entityMatrices = new PoseStack();
        entityMatrices.translate(
                position.x - cameraPos.x + offset.x,
                position.y - cameraPos.y + offset.y,
                position.z - cameraPos.z + offset.z);
        CameraRenderState camera =
                Minecraft.getInstance().gameRenderer.gameRenderState().levelRenderState.cameraRenderState;
        renderer.submit(state, entityMatrices, commandQueue, camera);
    }

    protected abstract void collectQuad(CapturedQuad quad, int color);

    protected abstract void renderCollected(PoseStack matrices);

    protected abstract void clearCollected();

    protected void configureRenderState(EntityRenderState state, int color) {}

    protected record CapturedQuad(
            Vec3[] vertices, UV uv, Identifier texture, TextureAtlasSprite sprite, float[] us, float[] vs) {}

    private final class CapturingSubmitNodeStorage extends SubmitNodeStorage {
        private int color;

        private void setColor(int color) {
            this.color = color;
        }

        private void clearCapture() {
            getSubmitsPerOrder().clear();
        }

        private void finishCapture() {}

        @Override
        public <S> void submitModel(
                Model<? super S> model,
                S state,
                PoseStack poseStack,
                RenderType renderType,
                int lightCoords,
                int overlayCoords,
                int tintedColor,
                UvMapping uvMapping,
                int outlineColor) {
            model.setupAnim(state);
            model.renderToBuffer(poseStack, consumer(renderType), lightCoords, overlayCoords, tintedColor);
        }

        @Override
        public <S> void submitCrumblingOverlay(
                Model<? super S> model,
                S state,
                PoseStack poseStack,
                RenderType renderType,
                int lightCoords,
                int overlayCoords,
                int tintedColor,
                ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
            model.setupAnim(state);
            model.renderToBuffer(poseStack, consumer(renderType), lightCoords, overlayCoords, tintedColor);
        }

        @Override
        public void submitItem(
                PoseStack poseStack,
                ItemDisplayContext displayContext,
                int lightCoords,
                int overlayCoords,
                int outlineColor,
                int[] tintLayers,
                ItemQuads quads,
                ItemStackRenderState.FoilType foilType) {
            for (BakedQuad quad : quads.all()) captureBakedQuad(poseStack, quad, color);
        }

        @Override
        public void submitCustomGeometry(
                PoseStack poseStack, RenderType renderType, CustomGeometryRenderer geometryRenderer) {
            geometryRenderer.render(poseStack.last(), consumer(renderType));
        }

        @Override
        public void submitShadow(PoseStack poseStack, float radius, List<EntityRenderState.ShadowPiece> pieces) {}

        @Override
        public void submitNameTag(
                PoseStack poseStack,
                Vec3 attachment,
                int offset,
                Component name,
                boolean seeThrough,
                int light,
                CameraRenderState camera) {}

        @Override
        public void submitText(
                PoseStack poseStack,
                float x,
                float y,
                FormattedCharSequence text,
                boolean dropShadow,
                net.minecraft.client.gui.Font.DisplayMode displayMode,
                int light,
                int textColor,
                int backgroundColor,
                int outlineColor) {}

        @Override
        public void submitTextBackground(
                PoseStack poseStack,
                float x0,
                float y0,
                float x1,
                float y1,
                int color,
                net.minecraft.client.gui.Font.DisplayMode displayMode,
                int light) {}

        @Override
        public void submitFlame(PoseStack poseStack, EntityRenderState state, Quaternionf rotation) {}

        @Override
        public void submitLeash(PoseStack poseStack, EntityRenderState.LeashState leashState) {}

        @Override
        public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState state, int outlineColor) {}

        @Override
        public void submitBlockModel(
                PoseStack poseStack,
                RenderType renderType,
                List<BlockStateModelPart> parts,
                int[] tintLayers,
                int lightCoords,
                int overlayCoords,
                int outlineColor) {}

        @Override
        public void submitBreakingBlockModel(
                PoseStack poseStack, List<BlockStateModelPart> parts, int progress, boolean isBlockTranslucent) {}

        @Override
        public void submitShapeOutline(
                PoseStack poseStack,
                VoxelShape shape,
                RenderType renderType,
                int color,
                float width,
                boolean afterTerrain) {}

        @Override
        public void submitQuadParticleGroup(QuadParticleRenderState particles) {}

        @Override
        public void submitGizmoPrimitives(
                net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives.Group group,
                CameraRenderState camera,
                boolean onTop) {}

        private VertexConsumer consumer(RenderType renderType) {
            Identifier texture =
                    RenderLayerAccess.of(renderType).getRenderTexture().orElse(null);
            return new EntityVertexConsumer(quad -> captureQuad(quad, color), () -> color, texture);
        }

        private void captureBakedQuad(PoseStack poseStack, BakedQuad baked, int color) {
            Vec3[] vertices = new Vec3[4];
            float[] us = new float[4];
            float[] vs = new float[4];
            for (int i = 0; i < 4; i++) {
                Vector3f position = poseStack.last().pose().transformPosition(baked.position(i), new Vector3f());
                vertices[i] = new Vec3(position.x, position.y, position.z);
                long packedUV = baked.packedUV(i);
                us[i] = UVPair.unpackU(packedUV);
                vs[i] = UVPair.unpackV(packedUV);
            }
            captureQuad(
                    new CapturedQuad(
                            vertices,
                            new UV(us[0], vs[0], us[2], vs[2]),
                            baked.materialInfo().sprite().atlasLocation(),
                            baked.materialInfo().sprite(),
                            us,
                            vs),
                    color);
        }
    }

    private static final class EntityVertexConsumer implements VertexConsumer {
        private final java.util.function.Consumer<CapturedQuad> quadConsumer;
        private final IntSupplier colorSupplier;
        private final Vec3[] vertices = new Vec3[4];
        private final float[] us = new float[4];
        private final float[] vs = new float[4];
        private final Identifier texture;
        private int count;
        private int current;

        private EntityVertexConsumer(
                java.util.function.Consumer<CapturedQuad> quadConsumer, IntSupplier colorSupplier, Identifier texture) {
            this.quadConsumer = quadConsumer;
            this.colorSupplier = colorSupplier;
            this.texture = texture;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            if (count == 4) finishCapture();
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
            if (count == 4) finishCapture();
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
            if (count == 4) finishCapture();
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            return this;
        }

        private void finishCapture() {
            if (count == 4) {
                quadConsumer.accept(new CapturedQuad(
                        vertices.clone(), new UV(us[0], vs[0], us[2], vs[2]), texture, null, us.clone(), vs.clone()));
            }
            count = 0;
            current = 0;
        }
    }
}
