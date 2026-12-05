package me.matl114.mixins.hack;

import java.util.List;
import me.matl114.hacks.ChatTasks;
import me.matl114.hacks.modules.chat.ChatExtra;
import me.matl114.hacks.modules.render.SleepMode;
import me.matl114.hacks.modules.survival.XaeroHelper;
import me.matl114.hooks.XaeroHooks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(ChatComponent.class)
public abstract class ChatHudMixin {
    @Shadow
    @Final
    private List<GuiMessage.Line> trimmedMessages;

    @Shadow
    @Final
    private Minecraft minecraft;

    // mixin for chatHistoryLength override
    @Inject(
            method = "addMessageToDisplayQueue",
            at = @At(value = "INVOKE", target = "Ljava/util/List;remove(I)Ljava/lang/Object;", shift = At.Shift.BEFORE),
            cancellable = true)
    private void resizeChatHistoryMaxLength(GuiMessage message, CallbackInfo ci) {
        if (ChatExtra.INSTANCE.overrideChatHistoryLength.get()) {
            int chat = ChatTasks.getChatExtra().chatHistoryLength.get();
            if (chat > 0) {
                // 提前结束
                if (this.trimmedMessages.size() <= chat) {
                    ci.cancel();
                }
            }
        }
    }

    // mixin for chatHud usage

    @Inject(method = "isChatFocused", at = @At("HEAD"), cancellable = true)
    private void onSleepingChatScreenUseChatHud(CallbackInfoReturnable<Boolean> cir) {
        if (SleepMode.INSTANCE.isScreenSleeping()
                && SleepMode.INSTANCE.getCurrentRenderingSleeping() instanceof ChatScreen) {
            cir.setReturnValue(true);
            return;
        }
    }

    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private boolean onRenderChatScreen(boolean focused) {
        if (XaeroHelper.INSTANCE.transparentGuiMapFix.get()
                && XaeroHooks.getInstance().isXaeroWorldMapEnable()
                && XaeroHooks.getInstance().isGuiMap(minecraft.screen)) {
            return true;
        }
        return focused;
    }
}
