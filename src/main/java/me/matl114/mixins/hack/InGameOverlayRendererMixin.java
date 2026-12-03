package me.matl114.mixins.hack;

import com.mojang.blaze3d.vertex.PoseStack;
import me.matl114.hacks.modules.render.NoRender;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ScreenEffectRenderer.class)
public abstract class InGameOverlayRendererMixin {
    @Inject(method = "submitBlockSprite", at = @At("HEAD"), cancellable = true)
    private static void onNoWallOverlay(
            Identifier atlasLocation,
            float u0,
            float v0,
            float u1,
            float v1,
            PoseStack matrices,
            SubmitNodeCollector collector,
            int color,
            CallbackInfo ci) {
        if (NoRender.INSTANCE.noWallOverlay()) ci.cancel();
    }

    @Inject(method = "submitWater", at = @At("HEAD"), cancellable = true)
    private static void onNoWaterOverlay(
            PlayerRenderState.WaterOverlay waterOverlay,
            PoseStack matrices,
            SubmitNodeCollector collector,
            CallbackInfo ci) {
        if (NoRender.INSTANCE.noLiquidOverlay()) ci.cancel();
    }

    @Inject(method = "submitFire", at = @At("HEAD"), cancellable = true)
    private static void onNoFireOverlay(
            PoseStack matrices, SubmitNodeCollector collector, TextureAtlasSprite sprite, CallbackInfo ci) {
        if (NoRender.INSTANCE.noFireOverlay()) ci.cancel();
    }

    @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
    private void onNoTotemOverlay(
            PlayerRenderState playerState,
            PoseStack matrices,
            float tickProgress,
            SubmitNodeCollector collector,
            CallbackInfo ci) {
        PlayerRenderState.ItemActivationRenderState activation = playerState.itemActivation;
        ItemStack item = activation == null ? ItemStack.EMPTY : activation.item;
        if (NoRender.INSTANCE.noTotemOverlay() && item.get(DataComponents.DEATH_PROTECTION) != null) {
            ci.cancel();
        }
    }
}
