package me.matl114.mixins.events;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import me.matl114.events.Event;
import me.matl114.events.Listener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiScreenEventsMixin {
    @Shadow
    @Nullable
    private Screen screen;

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void onPreSetScreen(
            @Nullable Screen screen, CallbackInfo ci, @Local(argsOnly = true) LocalRef<Screen> screenRef) {
        if (!Listener.getPreSetScreen().isEmpty()) {
            Event<Screen> screenEvent = new Event<>(screen, true, true);
            Listener.getPreSetScreen().handleValue(screenEvent);
            if (screenEvent.isCancelled()) {
                ci.cancel();
            } else if (screenEvent.context != screen) {
                screenRef.set(screenEvent.context);
            }
        }
    }

    @Inject(
            method = "setScreen",
            at =
                    @At(
                            value = "FIELD",
                            target = "Lnet/minecraft/client/gui/Gui;screen:Lnet/minecraft/client/gui/screens/Screen;",
                            shift = At.Shift.AFTER),
            cancellable = true)
    private void onMidSetScreen(@Nullable Screen ignored, CallbackInfo ci) {
        if (!Listener.getMidSetScreen().isEmpty()) {
            Event<Screen> screenEvent = new Event<>(this.screen, true, false);
            Listener.getMidSetScreen().handleValue(screenEvent);
            if (screenEvent.isCancelled()) {
                ci.cancel();
                if (this.screen != null) {
                    Minecraft client = Minecraft.getInstance();
                    this.screen.init(
                            client.getWindow().getGuiScaledWidth(),
                            client.getWindow().getGuiScaledHeight());
                }
                Listener.getPostSetScreen().broadcast(this.screen);
            }
        }
    }

    @Inject(method = "setScreen", at = @At("RETURN"))
    private void onPostSetScreen(@Nullable Screen ignored, CallbackInfo ci) {
        Listener.getPostSetScreen().broadcast(this.screen);
    }
}
