package me.matl114.mixins.hack;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import me.matl114.hacks.modules.render.NoRender;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(value = Hud.class, priority = 10)
public abstract class InGameHudMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @WrapWithCondition(
            method = "extractCameraOverlays",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/Hud;extractSpyglassOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;F)V"))
    private boolean onRenderSpyGlass(Hud instance, GuiGraphicsExtractor context, float scale) {
        if (NoRender.INSTANCE.noItemOverlay()) {
            return false;
        }
        return true;
    }

    @WrapWithCondition(
            method = "extractCameraOverlays",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/Hud;extractTextureOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;F)V",
                            ordinal = 0))
    private boolean onRenderHeadItem(Hud instance, GuiGraphicsExtractor context, Identifier texture, float opacity) {
        if (NoRender.INSTANCE.noItemOverlay()) {
            return false;
        }
        return true;
    }

    @WrapWithCondition(
            method = "extractCameraOverlays",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/Hud;extractTextureOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;F)V",
                            ordinal = 1))
    private boolean onRenderFreeze(Hud instance, GuiGraphicsExtractor context, Identifier texture, float opacity) {
        if (NoRender.INSTANCE.noFreezeOverlay()) {
            return false;
        }
        return true;
    }

    @WrapWithCondition(
            method = "extractCameraOverlays",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/Hud;extractPortalOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;F)V"))
    private boolean onRenderPortal(Hud instance, GuiGraphicsExtractor context, float scale) {
        if (NoRender.INSTANCE.noPortalOverlay()) {
            return false;
        }
        return true;
    }

    @WrapWithCondition(
            method = "extractCameraOverlays",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/Hud;extractVignette(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/Entity;)V"))
    private boolean onRenderVignette(Hud instance, GuiGraphicsExtractor context, Entity entity) {
        if (NoRender.INSTANCE.noVignetteOverlay()) {
            return false;
        }
        return true;
    }
}
