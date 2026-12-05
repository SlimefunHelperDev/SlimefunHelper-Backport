package me.matl114.hacks.utils.render;

import com.mojang.blaze3d.vertex.PoseStack;
import me.matl114.versioned.api.VDrawContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public final class EntityOutlineRenderer extends EntityModelCollector {
    public EntityOutlineRenderer() {
        super(() -> Minecraft.getInstance().renderBuffers().outlineBufferSource());
    }

    @Override
    protected void configureRenderState(EntityRenderState state, int color) {}

    @Override
    protected void collectQuad(CapturedQuad quad, int color) {}

    @Override
    protected void renderCollected(PoseStack matrices) {}

    @Override
    protected void clearCollected() {}

    @Override
    public void render2D(VDrawContext context, float partialTick) {}
}
