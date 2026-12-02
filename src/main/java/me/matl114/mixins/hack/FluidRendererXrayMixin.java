package me.matl114.mixins.hack;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.matl114.hacks.modules.render.Xray;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FluidRenderer.class)
public abstract class FluidRendererXrayMixin {
    @Unique
    private static final ThreadLocal<Integer> slimefunhelper$xrayAlpha = ThreadLocal.withInitial(() -> -1);

    @Unique
    private static final ThreadLocal<Boolean> slimefunhelper$forceXrayFluidSides = ThreadLocal.withInitial(() -> false);

    @Inject(method = "tesselate", at = @At("HEAD"), cancellable = true)
    private void slimefunhelper$applyXray(
            BlockAndTintGetter world,
            BlockPos pos,
            FluidRenderer.Output output,
            BlockState blockState,
            FluidState fluidState,
            CallbackInfo ci) {
        int alpha = Xray.getFluidAlpha(fluidState, pos);
        slimefunhelper$xrayAlpha.set(alpha);
        slimefunhelper$forceXrayFluidSides.set(Xray.isXrayActive());
        if (alpha == 0) {
            slimefunhelper$xrayAlpha.remove();
            slimefunhelper$forceXrayFluidSides.remove();
            ci.cancel();
        }
    }

    @Inject(method = "tesselate", at = @At("RETURN"))
    private void slimefunhelper$clearXray(CallbackInfo ci) {
        slimefunhelper$xrayAlpha.remove();
        slimefunhelper$forceXrayFluidSides.remove();
    }

    @Inject(method = "vertex", at = @At("HEAD"), cancellable = true)
    private void slimefunhelper$applyXrayVertexAlpha(
            VertexConsumer builder,
            float x,
            float y,
            float z,
            int color,
            float u,
            float v,
            int lightCoords,
            CallbackInfo ci) {
        int alpha = slimefunhelper$xrayAlpha.get();
        if (alpha == -1) return;

        builder.addVertex(x, y, z)
                .setColor(ARGB.red(color), ARGB.green(color), ARGB.blue(color), alpha)
                .setUv(u, v)
                .setLight(lightCoords)
                .setNormal(0.0F, 1.0F, 0.0F);
        ci.cancel();
    }

    @ModifyReturnValue(method = "isFaceOccludedByNeighbor", at = @At("RETURN"))
    private static boolean slimefunhelper$showFluidSides(
            boolean original, Direction side, float height, BlockState neighborState) {
        if (!original
                || !slimefunhelper$forceXrayFluidSides.get()
                || side.getAxis().isVertical()) {
            return original;
        }

        Xray xray = Xray.INSTANCE;
        return xray == null || !xray.isBlocked(neighborState.getBlock(), null);
    }
}
