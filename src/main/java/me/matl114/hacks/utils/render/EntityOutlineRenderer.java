package me.matl114.hacks.utils.render;

import me.matl114.versioned.api.VDrawContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

public final class EntityOutlineRenderer extends EntityModelCollector {
    public EntityOutlineRenderer() {
        super(() -> MinecraftClient.getInstance().getBufferBuilders().getOutlineVertexConsumers());
    }

    @Override
    protected void configureRenderState(EntityRenderState state, int color) {}

    @Override
    protected void collectQuad(CapturedQuad quad, int color) {}

    @Override
    protected void renderCollected(MatrixStack matrices) {}

    @Override
    protected void clearCollected() {}

    @Override
    public void render2D(VDrawContext context, float partialTick) {}
}
