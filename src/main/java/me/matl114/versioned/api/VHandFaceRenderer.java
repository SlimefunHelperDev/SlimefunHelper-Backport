package me.matl114.versioned.api;

import java.util.List;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Version-independent entry points for first-person model highlighting. */
public interface VHandFaceRenderer {
    void begin();

    void submitArm(ModelPart part, MatrixStack matrices, Identifier texture, int light);

    void submitItem(MatrixStack matrices, List<BakedQuad> quads, RenderLayer layer, int color);

    void render(int color);

    void clear();

    void render2D(int boundaryColor);
}
