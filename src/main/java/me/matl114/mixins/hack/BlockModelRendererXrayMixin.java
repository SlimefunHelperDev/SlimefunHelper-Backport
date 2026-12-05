package me.matl114.mixins.hack;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import me.matl114.hacks.modules.render.Xray;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBlockRenderer.class)
public abstract class BlockModelRendererXrayMixin {
    @Unique
    private static final ThreadLocal<Integer> slimefunhelper$xrayAlpha = ThreadLocal.withInitial(() -> -1);

    // TODO(Ravel): target method render is ambiguous
    @Inject(method = "tesselateBlock", at = @At("HEAD"), cancellable = true)
    private void slimefunhelper$applyXray(
            BlockAndTintGetter world,
            List<BlockModelPart> parts,
            BlockState state,
            BlockPos pos,
            PoseStack matrices,
            VertexConsumer vertexConsumer,
            boolean cull,
            int overlay,
            CallbackInfo ci) {
        int alpha = Xray.getAlpha(state, pos);
        slimefunhelper$xrayAlpha.set(alpha);
        if (alpha == 0) {
            slimefunhelper$xrayAlpha.remove();
            ci.cancel();
        }
    }

    // TODO(Ravel): target method render is ambiguous
    @Inject(method = "tesselateBlock", at = @At("RETURN"))
    private void slimefunhelper$clearXrayAlpha(CallbackInfo ci) {
        slimefunhelper$xrayAlpha.remove();
    }

    @ModifyArg(
            method = "putQuadData",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/mojang/blaze3d/vertex/VertexConsumer;putBulkData(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/renderer/block/model/BakedQuad;[FFFFF[IIZ)V"),
            index = 6)
    private float slimefunhelper$modifyAlpha(float original) {
        int alpha = slimefunhelper$xrayAlpha.get();
        return alpha == -1 ? original : alpha / 255.0F;
    }

    @ModifyReturnValue(method = "shouldRenderFace", at = @At("RETURN"))
    private static boolean slimefunhelper$modifyDrawSide(
            boolean original,
            BlockAndTintGetter world,
            BlockState state,
            boolean cull,
            Direction facing,
            BlockPos neighborPos) {
        Xray xray = Xray.INSTANCE;
        if (xray == null || !xray.isActive()) return original;

        return xray.modifyDrawSide(state, world, neighborPos.relative(facing.getOpposite()), facing, original);
    }
}
