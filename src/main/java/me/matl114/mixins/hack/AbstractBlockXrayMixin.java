package me.matl114.mixins.hack;

import me.matl114.hacks.modules.render.Xray;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.class)
public abstract class AbstractBlockXrayMixin {
    @Inject(method = "getShadeBrightness", at = @At("HEAD"), cancellable = true)
    private void slimefunhelper$disableAmbientOcclusion(
            BlockState state, BlockGetter world, BlockPos pos, CallbackInfoReturnable<Float> cir) {
        if (Xray.isXrayActive()) cir.setReturnValue(1.0F);
    }
}
