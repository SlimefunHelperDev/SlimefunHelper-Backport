package me.matl114.mixins.hack;

import java.lang.reflect.Field;
import me.matl114.hacks.modules.render.Xray;
import net.fabricmc.fabric.impl.client.indigo.renderer.mesh.MutableQuadViewImpl;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.AbstractTerrainRenderContext", remap = false)
public abstract class IndigoTerrainRenderContextXrayMixin {
    @Inject(method = "bufferQuad", at = @At("HEAD"), cancellable = true, remap = false)
    private void slimefunhelper$prepareXrayQuad(MutableQuadViewImpl quad, CallbackInfo ci) {
        Object blockInfo = getBlockInfo();
        BlockState state = (BlockState) readField(blockInfo, "blockState");
        BlockPos pos = (BlockPos) readField(blockInfo, "blockPos");
        int alpha = Xray.getAlpha(state, pos);
        if (alpha == 0) {
            ci.cancel();
            return;
        }

        if (alpha > 0 && alpha < 255) {
            quad.chunkLayer(ChunkSectionLayer.TRANSLUCENT);
        }
    }

    @Inject(
            method = "bufferQuad",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/fabricmc/fabric/impl/client/indigo/renderer/render/AbstractTerrainRenderContext;bufferQuad(Lnet/fabricmc/fabric/impl/client/indigo/renderer/mesh/MutableQuadViewImpl;Lcom/mojang/blaze3d/vertex/VertexConsumer;)V"))
    private void slimefunhelper$applyXrayAlpha(MutableQuadViewImpl quad, CallbackInfo ci) {
        Object blockInfo = getBlockInfo();
        BlockState state = (BlockState) readField(blockInfo, "blockState");
        BlockPos pos = (BlockPos) readField(blockInfo, "blockPos");
        int alpha = Xray.getAlpha(state, pos);
        if (alpha == -1) return;

        for (int vertex = 0; vertex < 4; vertex++) {
            int color = quad.color(vertex);
            quad.color(vertex, ((alpha & 0xFF) << 24) | (color & 0x00FFFFFF));
        }
    }

    private Object getBlockInfo() {
        return readField(this, "blockInfo");
    }

    private static Object readField(Object instance, String name) {
        try {
            Field field = instance.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(instance);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot access Indigo block render data", e);
        }
    }
}
