package me.matl114.mixins.hack;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import me.matl114.hacks.modules.render.RenderExtra;
import me.matl114.hacks.modules.render.Xray;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.util.profiling.Profiler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Lightmap.class)
public abstract class LightmapOverrideMixin {
    @Shadow
    @Final
    private GpuTexture texture;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void slimefunhelper$overrideLightmap(LightmapRenderState renderState, CallbackInfo ci) {
        RenderExtra renderExtra = RenderExtra.INSTANCE;
        Xray xray = Xray.INSTANCE;
        if ((renderExtra == null || !renderExtra.nightVision.get()) && (xray == null || !xray.isActive())) {
            return;
        }

        var profiler = Profiler.get();
        profiler.push("lightmap");
        RenderSystem.getDevice().createCommandEncoder().clearColorTexture(texture, ARGB.color(255, 255, 255, 255));
        profiler.pop();
        ci.cancel();
    }
}
