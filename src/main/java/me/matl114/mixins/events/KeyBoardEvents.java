package me.matl114.mixins.events;

import me.matl114.managers.input.SimpleInputManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(value = KeyboardHandler.class, priority = 1)
public abstract class KeyBoardEvents {
    @Inject(
            method = "keyPress",
            cancellable = true,
            at =
                    @At(
                            value = "FIELD",
                            target = "Lnet/minecraft/client/KeyboardHandler;debugCrashKeyTime:J",
                            ordinal = 0))
    private void onKeyboardInput(long window, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
        if (SimpleInputManager.getInstance().onKeyInput(key, scanCode, modifiers, action)) {
            ci.cancel();
        }
    }

    @Inject(
            method = "charTyped",
            cancellable = true,
            at =
                    @At(
                            value = "FIELD",
                            target = "Lnet/minecraft/client/KeyboardHandler;minecraft:Lnet/minecraft/client/Minecraft;",
                            ordinal = 0))
    private void onChar(long window, int codePoint, int modifiers, CallbackInfo ci) {
        if (SimpleInputManager.getInstance().onCharTyped(codePoint, modifiers)) {
            ci.cancel();
        }
    }
}
