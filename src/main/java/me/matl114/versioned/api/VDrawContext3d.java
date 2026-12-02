package me.matl114.versioned.api;

import com.mojang.blaze3d.vertex.PoseStack;
import me.matl114.versioned.impl.DrawContext3d_v26_1;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Collects GUI elements in a DrawContext and renders them on a world-facing plane. */
public interface VDrawContext3d {
    static DrawContext3d_v26_1 createDrawContext(PoseStack matrices) {
        return new DrawContext3d_v26_1(matrices);
    }

    public void render();

    public GuiGraphicsExtractor cast();
}
