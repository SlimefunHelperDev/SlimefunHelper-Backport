package me.matl114.mixins.hack;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.matl114.hacks.modules.render.Xray;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.BlockRenderInfo", remap = false)
public abstract class IndigoBlockRenderInfoXrayMixin {
    @Shadow
    public BlockAndTintGetter blockView;

    @Shadow
    public BlockPos blockPos;

    @Shadow
    public BlockState blockState;

    @ModifyReturnValue(method = "shouldCullSide", at = @At("RETURN"))
    private boolean slimefunhelper$modifyDrawSide(boolean original, Direction side) {
        Xray xray = Xray.INSTANCE;
        if (side == null || xray == null || !xray.isActive()) return original;

        return !xray.modifyDrawSide(blockState, blockView, blockPos, side, !original);
    }
}
