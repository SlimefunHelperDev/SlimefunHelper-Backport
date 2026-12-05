package me.matl114.mixins.events;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.matl114.events.RenderListener;
import me.matl114.events.impl.RenderSlot;
import me.matl114.utils.ScreenUtils;
import me.matl114.versioned.api.VDrawContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
@Environment(EnvType.CLIENT)
public abstract class HandledScreenEvents extends Screen {

    protected HandledScreenEvents(Component title) {
        super(title);
    }

    @Inject(
            method = "renderContents",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lorg/joml/Matrix3x2fStack;translate(FF)Lorg/joml/Matrix3x2f;",
                            shift = At.Shift.AFTER))
    public void onRenderBegin(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        // RenderListener.renderHandledScreen(context, (HandledScreen<?>) (Object) this, mouseX, mouseY, delta);
    }

    @WrapOperation(
            method = "renderSlots",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderSlot(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;)V"))
    public void onRenderSlot(
            AbstractContainerScreen instance, GuiGraphics context, Slot slot, Operation<Void> original) {
        var mouse = ScreenUtils.getMouseCoord(Minecraft.getInstance());
        if (!RenderListener.getRenderSlot()
                .fireEvent(new RenderSlot(VDrawContext.of(context), instance, slot, mouse.x, mouse.y))) {
            return;
        }
        original.call(instance, context, slot);
    }

    // fix mouse scroll dispatch
    @Inject(method = "mouseScrolled", at = @At("RETURN"), cancellable = true)
    public void onMouseScrolled(
            double mouseX,
            double mouseY,
            double horizontalAmount,
            double verticalAmount,
            CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            return;
        }
        cir.setReturnValue(super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount));
    }
}
