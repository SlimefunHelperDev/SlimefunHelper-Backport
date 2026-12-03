package me.matl114.mixins.events;

import com.llamalad7.mixinextras.sugar.Local;
import me.matl114.events.RenderListener;
import me.matl114.events.impl.Render2D;
import me.matl114.versioned.api.VDrawContext;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class InGameHudEvents {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(
            method = "extractRenderState",
            at =
                    @At(
                            value = "FIELD",
                            target = "Lnet/minecraft/client/gui/Gui;overlay:Lnet/minecraft/client/gui/screens/Overlay;",
                            ordinal = 0))
    private void renderPlayerList(
            DeltaTracker tickCounter,
            boolean shouldRenderLevel,
            boolean resourcesLoaded,
            CallbackInfo ci,
            @Local GuiGraphicsExtractor context) {
        VDrawContext vdraw = VDrawContext.of(context);
        context.nextStratum();
        vdraw.pushMatrix();
        try {
            RenderListener.getRender2DEvent()
                    .broadcast(new Render2D(
                            vdraw,
                            tickCounter.getGameTimeDeltaPartialTick(false),
                            minecraft.gameRenderer.gameRenderState().guiRenderState.isHudHidden));
        } finally {
            vdraw.popMatrix();
        }
    }
}
