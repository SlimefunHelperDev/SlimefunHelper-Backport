package me.matl114.hacks.utils.render;

import com.mojang.blaze3d.vertex.PoseStack;
import me.matl114.hacks.utils.RenderUtils;
import me.matl114.versioned.api.VDrawContext;
import me.matl114.versioned.impl.Render_v26_1;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class EntityOutlineRenderer extends EntityModelCollector {
    public EntityOutlineRenderer() {
        super();
    }

    @Override
    protected void configureRenderState(EntityRenderState state, int color) {
        state.outlineColor = color;
    }

    @Override
    protected void collectQuad(CapturedQuad quad, int color) {}

    @Override
    protected void renderCollected(PoseStack matrices) {}

    @Override
    protected void clearCollected() {}

    @Override
    public void render3D(PoseStack matrices, float partialTick) {
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        if (dispatcher == null) return;
        for (var entry : entities) {
            Entity entity = entry.val();
            EntityRenderState state = dispatcher.extractEntity(entity, partialTick);
            state.nameTag = null;
            state.leashStates = null;
            state.displayFireAnimation = false;
            state.shadowPieces.clear();
            state.outlineColor = entry.index();
            var renderer = dispatcher.getRenderer(state);
            Vec3 camera = RenderUtils.getCameraPos();
            Vec3 position = entity.getPosition(partialTick);
            Vec3 offset = renderer.getRenderOffset(state);
            PoseStack entityMatrices = new PoseStack();
            entityMatrices.translate(
                    position.x - camera.x + offset.x,
                    position.y - camera.y + offset.y,
                    position.z - camera.z + offset.z);
            renderer.submit(
                    state,
                    entityMatrices,
                    Render_v26_1.getCollector(),
                    Minecraft.getInstance().gameRenderer.gameRenderState().levelRenderState.cameraRenderState);
        }
    }

    @Override
    public void render2D(VDrawContext context, float partialTick) {}
}
