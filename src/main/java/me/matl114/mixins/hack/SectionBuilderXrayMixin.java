package me.matl114.mixins.hack;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.matl114.hacks.modules.render.Xray;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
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
                                    "Lnet/minecraft/client/renderer/block/ModelBlockRenderer;forceOpaque(ZLnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean slimefunhelper$allowTranslucentXrayLayer(
            boolean cutoutLeaves, BlockState state, Operation<Boolean> original, @Local(ordinal = 2) BlockPos pos) {
        int alpha = Xray.getAlpha(state, pos);
        return alpha > 0 && alpha < 255 ? false : original.call(cutoutLeaves, state);
    }

    @WrapOperation(
            method = "compile",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/block/ModelBlockRenderer;tesselateBlock(Lnet/minecraft/client/renderer/block/BlockQuadOutput;FFFLnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;J)V"))
    private void slimefunhelper$makeBlockLayerTranslucent(
            ModelBlockRenderer instance,
            BlockQuadOutput output,
            float x,
            float y,
            float z,
            BlockAndTintGetter world,
            BlockPos pos,
            BlockState state,
            BlockStateModel model,
            long randomSeed,
            Operation<Void> original) {
        int alpha = Xray.getAlpha(state, pos);
        if (alpha <= 0 || alpha >= 255) {
            original.call(instance, output, x, y, z, world, pos, state, model, randomSeed);
            return;
        }

        BlockQuadOutput translucentOutput = (quadX, quadY, quadZ, quad, quadInstance) -> output.put(
                quadX, quadY, quadZ, slimefunhelper$withLayer(quad, ChunkSectionLayer.TRANSLUCENT), quadInstance);
        original.call(instance, translucentOutput, x, y, z, world, pos, state, model, randomSeed);
    }

    @WrapOperation(
            method = "compile",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/block/FluidRenderer;tesselate(Lnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/client/renderer/block/FluidRenderer$Output;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)V"))
    private void slimefunhelper$makeFluidLayerTranslucent(
            FluidRenderer instance,
            BlockAndTintGetter world,
            BlockPos pos,
            FluidRenderer.Output output,
            BlockState blockState,
            FluidState fluidState,
            Operation<Void> original) {
        int alpha = Xray.getFluidAlpha(fluidState, pos);
        if (alpha <= 0 || alpha >= 255) {
            original.call(instance, world, pos, output, blockState, fluidState);
            return;
        }

        FluidRenderer.Output translucentOutput = layer -> output.getBuilder(ChunkSectionLayer.TRANSLUCENT);
        original.call(instance, world, pos, translucentOutput, blockState, fluidState);
    }

    @Unique
    private static BakedQuad slimefunhelper$withLayer(BakedQuad quad, ChunkSectionLayer layer) {
        BakedQuad.MaterialInfo material = quad.materialInfo();
        BakedQuad.MaterialInfo layeredMaterial = new BakedQuad.MaterialInfo(
                material.sprite(),
                layer,
                material.itemRenderType(),
                material.itemGlintRenderType(),
                material.itemGlintSpecialRenderType(),
                material.tintIndex(),
                material.shadeDirectionOverride(),
                material.lightEmission());
        return new BakedQuad(
                quad.position0(),
                quad.position1(),
                quad.position2(),
                quad.position3(),
                quad.packedUV0(),
                quad.packedUV1(),
                quad.packedUV2(),
                quad.packedUV3(),
                quad.direction(),
                layeredMaterial);
    }
}
