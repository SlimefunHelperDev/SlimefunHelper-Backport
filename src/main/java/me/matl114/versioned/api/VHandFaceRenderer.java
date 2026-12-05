package me.matl114.versioned.api;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.resources.ResourceLocation;

/** Version-independent entry points for first-person model highlighting. */
public interface VHandFaceRenderer {
    void begin();

    void submitArm(ModelPart part, PoseStack matrices, ResourceLocation texture, int light);

    void submitItem(PoseStack matrices, List<BakedQuad> quads, RenderType layer, int color);

    void render(int color);

    void clear();

    void render2D(int boundaryColor);
}
