package me.matl114.versioned.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import me.matl114.utils.render.ColorQuad;
import me.matl114.utils.render.Quad;
import me.matl114.utils.render.UV;
import me.matl114.versioned.api.VDrawContext3d;
import me.matl114.versioned.api.VRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.ColoredRectangleRenderState;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3x2fc;
import org.joml.Matrix4f;

/** Replays the GUI element states used by NameTag on its world-facing plane. */
public final class DrawContext3d_v26_1 extends GuiGraphicsExtractor implements VDrawContext3d {
    private static final int FULL_BRIGHT = 15728880;
    private final PoseStack worldMatrices;

    public DrawContext3d_v26_1(PoseStack matrices) {
        super(Minecraft.getInstance(), new GuiRenderState(), 0, 0);
        this.worldMatrices = matrices;
        Minecraft client = Minecraft.getInstance();
        pose().translate(
                        client.getWindow().getGuiScaledWidth() / 2.0F,
                        client.getWindow().getGuiScaledHeight() / 2.0F);
    }

    public void render() {
        Minecraft client = Minecraft.getInstance();
        PoseStack matrices = worldMatrices;
        matrices.pushPose();
        try {
            matrices.translate(
                    -client.getWindow().getGuiScaledWidth() / 2.0F,
                    -client.getWindow().getGuiScaledHeight() / 2.0F,
                    0);
            // Items are behind their durability bars and count text. NameTag's sprites do not overlap items.
            GuiRenderState state = this.guiRenderState;
            state.forEachItem(item -> renderItem(item, matrices));
            Render_v26_1.getVCP().endBatch();
            state.forEachElement(simple -> renderSimple(simple, matrices), GuiRenderState.TraverseRange.ALL);
            state.forEachText(text -> renderText(text, matrices));
        } finally {
            matrices.popPose();
        }
    }

    @Override
    public GuiGraphicsExtractor cast() {
        return this;
    }

    private static void renderItem(GuiItemRenderState item, PoseStack matrices) {
        matrices.pushPose();
        try {
            matrices.mulPose(toMatrix4f(item.pose()));
            matrices.translate(item.x() + 8, item.y() + 8, 0);
            // Keep vanilla GUI display transforms while flattening the item onto the name tag.
            matrices.scale(16, -16, 0.016F);
            item.itemStackRenderState().submit(matrices, Render_v26_1.QUEUE, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
            var vertices = Render_v26_1.getVCP();
            var outlineVertices = Render_v26_1.getOutlineVCP();
            for (var entry : Render_v26_1.QUEUE.getSubmitsPerOrder().values()) {
                Render_v26_1.ITEM_RENDERER.renderSolid(entry, vertices, outlineVertices);
                Render_v26_1.ITEM_RENDERER.renderTranslucent(entry, vertices, outlineVertices);
                entry.clear();
            }
        } finally {
            matrices.popPose();
        }
    }

    private static void renderSimple(GuiElementRenderState simple, PoseStack matrices) {
        if (simple instanceof BlitRenderState texture) {
            matrices.pushPose();
            try {
                matrices.translate(0, 0, 0.05F);
                matrices.mulPose(toMatrix4f(texture.pose()));
                VRender.getInstance()
                        .drawTexturedQuadCameraCoord(
                                Sheets.GUI_SHEET,
                                matrices,
                                quad(texture.x0(), texture.y0(), texture.x1(), texture.y1()),
                                new UV(texture.u0(), texture.v0(), texture.u1(), texture.v1()),
                                ColorQuad.of(texture.color()));
            } finally {
                matrices.popPose();
            }
        } else if (simple instanceof ColoredRectangleRenderState color) {
            matrices.pushPose();
            try {
                matrices.translate(0, 0, 0.05F);
                matrices.mulPose(toMatrix4f(color.pose()));
                VRender.getInstance()
                        .drawGuiQuadCameraCoord(
                                matrices,
                                quad(color.x0(), color.y0(), color.x1(), color.y1()),
                                ColorQuad.ofYGradient(color.col1(), color.col2()));
            } finally {
                matrices.popPose();
            }
        }
    }

    private static void renderText(GuiTextRenderState text, PoseStack matrices) {
        matrices.pushPose();
        try {
            matrices.translate(0, 0, 0.06F);
            matrices.mulPose(toMatrix4f(text.pose));
            text.font.drawInBatch(
                    text.text,
                    text.x,
                    text.y,
                    text.color,
                    text.dropShadow,
                    matrices.last().pose(),
                    Render_v26_1.getVCP(),
                    DisplayMode.SEE_THROUGH,
                    text.backgroundColor,
                    FULL_BRIGHT);
            Render_v26_1.getVCP().endBatch();
        } finally {
            matrices.popPose();
        }
    }

    private static Quad quad(int x1, int y1, int x2, int y2) {
        return new Quad(new Vec3(x1, y1, 0), new Vec3(x1, y2, 0), new Vec3(x2, y2, 0), new Vec3(x2, y1, 0));
    }

    private static Matrix4f toMatrix4f(Matrix3x2fc matrix) {
        return new Matrix4f()
                .m00(matrix.m00())
                .m01(matrix.m01())
                .m10(matrix.m10())
                .m11(matrix.m11())
                .m30(matrix.m20())
                .m31(matrix.m21());
    }
}
