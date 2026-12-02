package me.matl114.mixins.events;

import me.matl114.events.Event;
import me.matl114.events.RenderListener;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(Camera.class)
public abstract class CameraFovEvents {
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void onCalculateFov(float tickProgress, CallbackInfoReturnable<Float> cir) {
        float fov = cir.getReturnValueF();
        Event<Float> fovEvent = new Event<>(fov, false, true);
        RenderListener.getFovGetListener().handleValue(fovEvent);
        float adjustedFov = fovEvent.context;
        if (adjustedFov != fov) {
            cir.setReturnValue(adjustedFov);
        }
        RenderListener.setHandFov(cir.getReturnValueF());
    }
}
