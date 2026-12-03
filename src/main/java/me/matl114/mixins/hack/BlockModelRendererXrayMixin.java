package me.matl114.mixins.hack;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.vertex.QuadInstance;
import java.util.List;
import me.matl114.hacks.modules.render.Xray;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBlockRenderer.class)
public abstract class BlockModelRendererXrayMixin {
    @Shadow
    @Final
    private QuadInstance quadInstance;

    @Unique
    private static final ThreadLocal<Integer> slimefunhelper$xrayAlpha = ThreadLocal.withInitial(() -> -1);

    @Inject(
            method = {"tesselateFlat", "tesselateAmbientOcclusion"},
            at = @At("HEAD"),
            cancellable = true)
    private void slimefunhelper$prepareXrayQuads(
            BlockQuadOutput output,
            float x,
            float y,
            float z,
            List<BlockStateModelPart> parts,
            BlockAndTintGetter world,
            BlockState state,
            BlockPos pos,
            CallbackInfo ci) {
        int alpha = Xray.getAlpha(state, pos);
        slimefunhelper$xrayAlpha.set(alpha);
        if (alpha == 0) ci.cancel();
    }

    @Inject(method = "putQuadWithTint", at = @At("HEAD"))
    private void slimefunhelper$applyXrayAlpha(
            BlockQuadOutput output,
            float x,
            float y,
            float z,
            BlockAndTintGetter world,
            BlockState state,
            BlockPos pos,
            BakedQuad quad,
            CallbackInfo ci) {
        int alpha = slimefunhelper$xrayAlpha.get();
        if (alpha != -1) quadInstance.multiplyColor(ARGB.color(alpha, 255, 255, 255));
    }

    @ModifyArg(
            method = "putQuadWithTint",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/block/BlockQuadOutput;put(FFFLnet/minecraft/client/resources/model/geometry/BakedQuad;Lcom/mojang/blaze3d/vertex/QuadInstance;)V"),
            index = 3)
    private BakedQuad slimefunhelper$makeXrayQuadTranslucent(BakedQuad quad) {
        int alpha = slimefunhelper$xrayAlpha.get();
        if (alpha <= 0 || alpha >= 255) return quad;

        BakedQuad.MaterialInfo material = quad.materialInfo();
        if (material.layer() == ChunkSectionLayer.TRANSLUCENT) return quad;

        BakedQuad.MaterialInfo translucentMaterial = new BakedQuad.MaterialInfo(
                material.sprite(),
                ChunkSectionLayer.TRANSLUCENT,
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
                translucentMaterial);
    }

    @Inject(method = "tesselateBlock", at = @At("RETURN"))
    private void slimefunhelper$clearXrayAlpha(CallbackInfo ci) {
        slimefunhelper$xrayAlpha.remove();
    }

    @ModifyReturnValue(method = "shouldRenderFace", at = @At("RETURN"))
    private static boolean slimefunhelper$modifyDrawSide(
            boolean original, BlockAndTintGetter world, BlockState state, Direction facing, BlockPos neighborPos) {
        Xray xray = Xray.INSTANCE;
        if (xray == null || !xray.isActive()) return original;

        return xray.modifyDrawSide(state, world, neighborPos.relative(facing.getOpposite()), facing, original);
    }
}
