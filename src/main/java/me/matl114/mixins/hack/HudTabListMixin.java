package me.matl114.mixins.hack;

import me.matl114.hacks.modules.render.RenderExtra;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudTabListMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Unique
    private boolean restoreTabListHud;

    @Unique
    private boolean restoreHudHidden;

    @Unique
    private boolean restoreDebugOverlay;

    @Inject(method = "extractTabList", at = @At("HEAD"))
    private void rejectWurstHud(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (RenderExtra.INSTANCE.noWurstHud.get()) {
            this.restoreTabListHud = true;
            this.restoreHudHidden = this.minecraft.gameRenderer.gameRenderState().guiRenderState.isHudHidden;
            this.minecraft.gameRenderer.gameRenderState().guiRenderState.isHudHidden = false;
            this.restoreDebugOverlay = !this.minecraft.debugEntries.isOverlayVisible();
            if (this.restoreDebugOverlay) {
                this.minecraft.debugEntries.isOverlayVisible = true;
            }
        }
    }

    @Inject(
            method = "extractTabList",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/multiplayer/ClientLevel;getScoreboard()Lnet/minecraft/world/scores/Scoreboard;",
                            shift = At.Shift.AFTER))
    private void restoreTabListHud(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (this.restoreTabListHud) {
            this.restoreTabListHud = false;
            this.minecraft.gameRenderer.gameRenderState().guiRenderState.isHudHidden = this.restoreHudHidden;
            if (this.restoreDebugOverlay) {
                this.minecraft.debugEntries.isOverlayVisible = false;
                this.restoreDebugOverlay = false;
            }
        }
    }
}
