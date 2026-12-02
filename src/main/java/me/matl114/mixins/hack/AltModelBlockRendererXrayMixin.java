package me.matl114.mixins.hack;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.matl114.hacks.modules.render.Xray;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.impl.client.indigo.renderer.mesh.MutableQuadViewImpl;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SuppressWarnings("UnstableApiUsage")
@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.AltModelBlockRendererImpl", remap = false)
public abstract class AltModelBlockRendererXrayMixin {
    @Shadow
    private BlockAndTintGetter level;

    @Shadow
    private BlockPos pos;

    @Shadow
    private BlockState blockState;

    @Inject(method = "transform", at = @At("RETURN"), cancellable = true)
    private void slimefunhelper$applyXrayAlpha(MutableQuadView quad, CallbackInfoReturnable<Boolean> cir) {
        int alpha = Xray.getAlpha(blockState, pos);

        if (alpha == 0) {
            cir.setReturnValue(false);
        } else if (alpha != -1) {
            if (alpha > 0 && alpha < 255) {
                ((MutableQuadViewImpl) quad).chunkLayer(ChunkSectionLayer.TRANSLUCENT);
            }

            for (int vertex = 0; vertex < 4; vertex++) {
                int color = quad.color(vertex);
                quad.color(vertex, ((alpha & 0xFF) << 24) | (color & 0x00FFFFFF));
            }
        }
    }

    @ModifyReturnValue(method = "shouldCullFace", at = @At("RETURN"))
    private boolean slimefunhelper$showWhitelistedBlockFaces(boolean original, Direction side) {
        Xray xray = Xray.INSTANCE;
        if (side == null || xray == null || !xray.isActive()) return original;

        return !xray.modifyDrawSide(blockState, level, pos, side, !original);
    }
}
