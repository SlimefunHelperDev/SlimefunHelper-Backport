package me.matl114.versioned.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.phys.Vec3;

public final class OutlineRenderer {
    public void render(Iterable<? extends Quad> quads, int color) {
        renderDeferred(quads, Render_v26_1.getCollector(), color);
    }

    public void renderDeferred(Iterable<? extends Quad> quads, SubmitNodeCollector queue, int color) {
        Map<RenderType, List<Quad>> quadsByLayer = new LinkedHashMap<>();
        for (Quad quad : quads) {
            var texture = me.matl114.accessors.access.RenderLayerAccess.of(quad.layer())
                    .getRenderTexture()
                    .orElse(TextureAtlas.LOCATION_BLOCKS);
            RenderType outlineLayer = RenderTypes.outline(texture);
            quadsByLayer
                    .computeIfAbsent(outlineLayer, ignored -> new ArrayList<>())
                    .add(quad);
        }
        for (Map.Entry<RenderType, List<Quad>> group : quadsByLayer.entrySet()) {
            List<Quad> layerQuads = List.copyOf(group.getValue());
            queue.submitCustomGeometry(new PoseStack(), group.getKey(), (entry, vertexConsumer) -> {
                PoseStack matrices = new PoseStack();
                PoseStack.Pose matrix = matrices.last();
                for (Quad quad : layerQuads) {
                    Vec3[] vertices = quad.vertices();
                    for (int index = 0; index < vertices.length; index++) {
                        Vec3 vertex = vertices[index];
                        vertexConsumer
                                .addVertex(matrix, (float) vertex.x, (float) vertex.y, (float) vertex.z)
                                .setUv(quad.u(index), quad.v(index))
                                .setColor(color);
                    }
                }
            });
        }
    }

    public interface Quad {
        RenderType layer();

        Vec3[] vertices();

        float u(int index);

        float v(int index);
    }
}
