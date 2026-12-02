package me.matl114.mixins.hack;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.matl114.hacks.modules.render.NoRender;
import me.matl114.hacks.modules.render.RenderExtra;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {

    @ModifyExpressionValue(
            method = "computeFogColor",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/core/Holder;)Z",
                            ordinal = 0))
    private boolean applyNightVision(boolean original) {
        if (RenderExtra.INSTANCE.nightVision.get()) {
            return true;
        }
        return original;
    }

    @ModifyExpressionValue(
            method = "computeFogColor",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/core/Holder;)Z",
                            ordinal = 1))
    private boolean applyNoEffect(boolean original) {
        if (RenderExtra.INSTANCE != null && RenderExtra.INSTANCE.nightVision.get()) {
            return false;
        }
        return original;
    }

    @Inject(method = "updateBuffer", at = @At("HEAD"))
    private void applyFog(FogData fogData, CallbackInfo ci) {
        if (NoRender.INSTANCE.noDistanceFogVanilla()) {
            int d = (int) (4 * fogData.renderDistanceEnd);
            fogData.environmentalStart = d;
            fogData.environmentalEnd = d;
            fogData.renderDistanceStart = d;
            fogData.renderDistanceEnd = d;
        }
    }
}
