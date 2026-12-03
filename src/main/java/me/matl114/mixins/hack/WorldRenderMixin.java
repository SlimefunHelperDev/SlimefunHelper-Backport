package me.matl114.mixins.hack;

import me.matl114.hacks.modules.render.NoRender;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(WeatherEffectRenderer.class)
public abstract class WorldRenderMixin {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void buildPrecipitationPiecesNoWeather(
            ClientLevel world, float tickProgress, Vec3 cameraPos, WeatherRenderState state, CallbackInfo ci) {
        if (NoRender.INSTANCE.noWeather()) {
            state.intensity = 0;
        }
    }
}
