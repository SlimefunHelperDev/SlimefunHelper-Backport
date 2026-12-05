package me.matl114.mixins.hack;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.matl114.hacks.modules.render.Xray;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SectionCompiler.class)
public abstract class SectionBuilderXrayMixin {
    @WrapOperation(
            method = "compile",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/chunk/VisGraph;setOpaque(Lnet/minecraft/core/BlockPos;)V"))
    private void slimefunhelper$disableChunkOcclusion(VisGraph instance, BlockPos pos, Operation<Void> original) {
        if (!Xray.isXrayActive()) original.call(instance, pos);
    }

    @WrapOperation(
            method = "compile",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/ItemBlockRenderTypes;getChunkRenderType(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/renderer/chunk/ChunkSectionLayer;"))
    private ChunkSectionLayer slimefunhelper$makeBlockLayerTranslucent(
            BlockState state, Operation<ChunkSectionLayer> original, @Local(ordinal = 2) BlockPos pos) {
        int alpha = Xray.getAlpha(state, pos);
        ChunkSectionLayer layer = original.call(state);
        return alpha > 0 && alpha < 255 ? ChunkSectionLayer.TRANSLUCENT : layer;
    }

    @WrapOperation(
            method = "compile",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/ItemBlockRenderTypes;getRenderLayer(Lnet/minecraft/world/level/material/FluidState;)Lnet/minecraft/client/renderer/chunk/ChunkSectionLayer;"))
    private ChunkSectionLayer slimefunhelper$makeFluidLayerTranslucent(
            FluidState state, Operation<ChunkSectionLayer> original, @Local(ordinal = 2) BlockPos pos) {
        int alpha = Xray.getFluidAlpha(state, pos);
        ChunkSectionLayer layer = original.call(state);
        return alpha > 0 && alpha < 255 ? ChunkSectionLayer.TRANSLUCENT : layer;
    }
}
