package me.matl114.hacks.utils.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import me.matl114.versioned.impl.Render_v26_1;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Submits captured model faces to Minecraft's 26.3 render collector. */
public final class MaskPostRenderer {
    public record Quad(Vec3[] vertices, float[] u, float[] v, Identifier texture) {}

    public void draw(
            List<Quad> quads, Matrix4f modelViewMatrix, Matrix4f projectionMatrix, int faceColor, int outlineColor) {
        if (quads.isEmpty() || !Render_v26_1.hasCollector()) return;
        SubmitNodeCollector collector = Render_v26_1.getCollector();
        if (ARGB.alpha(faceColor) > 0) submitFaces(collector, quads, faceColor);
        if (ARGB.alpha(outlineColor) > 0) submitOutlines(collector, quads, outlineColor);
    }

    private static void submitFaces(SubmitNodeCollector collector, List<Quad> quads, int color) {
        for (Quad quad : quads) {
            RenderType layer = quad.texture() == null
                    ? Render_v26_1.QUADS
                    : Render_v26_1.ENTITY_HIGHLIGHT_FACTORY.apply(quad.texture());
            collector.submitCustomGeometry(new PoseStack(), layer, (pose, vertices) -> {
                for (int i = 0; i < quad.vertices().length; i++) {
                    Vec3 point = quad.vertices()[i];
                    vertices.addVertex((float) point.x, (float) point.y, (float) point.z)
                            .setColor(color);
                    if (quad.texture() != null) vertices.setUv(quad.u()[i], quad.v()[i]);
                }
            });
        }
    }

    private static void submitOutlines(SubmitNodeCollector collector, List<Quad> quads, int color) {
        collector.submitCustomGeometry(new PoseStack(), Render_v26_1.LINES, (pose, vertices) -> {
            for (Quad quad : quads) {
                Vec3[] points = quad.vertices();
                for (int i = 0; i < points.length; i++) {
                    Vec3 from = points[i];
                    Vec3 to = points[(i + 1) % points.length];
                    vertices.addVertex((float) from.x, (float) from.y, (float) from.z)
                            .setColor(color)
                            .setNormal(0, 0, 1)
                            .setLineWidth(2);
                    vertices.addVertex((float) to.x, (float) to.y, (float) to.z)
                            .setColor(color)
                            .setNormal(0, 0, 1)
                            .setLineWidth(2);
                }
            }
        });
    }
}
