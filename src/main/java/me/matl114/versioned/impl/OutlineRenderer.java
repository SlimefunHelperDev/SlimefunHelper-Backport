package me.matl114.versioned.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.Vec3;

public final class OutlineRenderer {
    public void render(Iterable<? extends Quad> quads, int color) {
        draw(quads, color, true);
    }

    public void renderDeferred(Iterable<? extends Quad> quads, SubmitNodeCollector queue, int color) {
        Map<RenderType, List<Quad>> quadsByLayer = new LinkedHashMap<>();
        for (Quad quad : quads) {
            quadsByLayer
                    .computeIfAbsent(quad.layer(), ignored -> new ArrayList<>())
                    .add(quad);
        }
        for (Map.Entry<RenderType, List<Quad>> group : quadsByLayer.entrySet()) {
            List<Quad> layerQuads = List.copyOf(group.getValue());
            queue.submitCustomGeometry(new PoseStack(), group.getKey(), (entry, vertexConsumer) -> {
                draw(layerQuads, color, false);
            });
        }
    }

    private void draw(Iterable<? extends Quad> quads, int color, boolean flush) {
        OutlineBufferSource vertexConsumers = Render_v1_21_11.getOutlineVCP();
        vertexConsumers.setColor(color);
        PoseStack matrices = new PoseStack();
        PoseStack.Pose matrix = matrices.last();
        for (Quad quad : quads) {
            VertexConsumer consumer = vertexConsumers.getBuffer(quad.layer());
            Vec3[] vertices = quad.vertices();
            for (int index = 0; index < vertices.length; index++) {
                Vec3 vertex = vertices[index];
                consumer.addVertex(matrix, (float) vertex.x, (float) vertex.y, (float) vertex.z)
                        .setUv(quad.u(index), quad.v(index))
                        .setColor(color);
            }
        }
        if (flush) {
            vertexConsumers.endOutlineBatch();
        }
    }

    public interface Quad {
        RenderType layer();

        Vec3[] vertices();

        float u(int index);

        float v(int index);
    }
}
