package me.matl114.hacks.utils.render;

import com.mojang.blaze3d.vertex.PoseStack;
import me.matl114.versioned.api.VDrawContext;
import me.matl114.versioned.impl.Render_v1_21_11;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public final class EntityOutlineRenderer extends EntityModelCollector {
    public EntityOutlineRenderer() {
        super(Render_v1_21_11::getOutlineVCP);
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
    public void render2D(VDrawContext context, float partialTick) {}
}
