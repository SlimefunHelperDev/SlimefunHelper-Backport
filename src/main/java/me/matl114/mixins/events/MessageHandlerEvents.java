package me.matl114.mixins.events;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.authlib.GameProfile;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import me.matl114.events.Event;
import me.matl114.events.Listener;
import me.matl114.events.impl.ChatRecv;
import me.matl114.versioned.api.VRecord;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(ChatListener.class)
public abstract class MessageHandlerEvents {
    @Shadow
    private long previousMessageTime;

    @Shadow
    @Final
    private Minecraft minecraft;

    @WrapOperation(
            method = "method_45745",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/components/ChatComponent;addMessage(Lnet/minecraft/network/chat/Component;)V"))
    private void onProfilelessChatReceive(ChatComponent instance, Component message, Operation<Void> original) {
        Event<ChatRecv> recv = new Event<>(
                new ChatRecv(message, Optional.empty(), Optional.empty(), false, Optional.empty()), true, false);
        Listener.getChatMessageReceive().handleValue(recv);
        if (recv.isCancelled()) {
            return;
        }
        original.call(instance, recv.context.text());
    }

    @WrapOperation(
            method = "method_45749",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/multiplayer/chat/ChatListener;showMessageToPlayer(Lnet/minecraft/network/chat/ChatType$Bound;Lnet/minecraft/network/chat/PlayerChatMessage;Lnet/minecraft/network/chat/Component;Lcom/mojang/authlib/GameProfile;ZLjava/time/Instant;)Z"))
    private boolean onProcessInternalChatMessaage(
            ChatListener instance,
            ChatType.Bound params,
            PlayerChatMessage message,
            Component decorated,
            GameProfile sender,
            boolean onlyShowSecureChat,
            Instant receptionTimestamp,
            Operation<Boolean> original) {
        Event<ChatRecv> recv = new Event<>(
                new ChatRecv(
                        decorated,
                        Optional.ofNullable(sender),
                        Optional.ofNullable(sender).map(VRecord::getName),
                        false,
                        Optional.ofNullable(params.chatType())),
                true,
                false);
        Listener.getChatMessageReceive().handleValue(recv);
        if (recv.isCancelled()) {
            this.previousMessageTime = Util.getMillis();
            return true;
        }
        return original.call(
                instance, params, message, recv.context.text(), sender, onlyShowSecureChat, receptionTimestamp);
    }

    @WrapOperation(
            method = "method_53489",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/components/ChatComponent;addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V"))
    private void onUnverifiedMessageReceive(
            ChatComponent instance,
            Component message,
            MessageSignature signatureData,
            GuiMessageTag indicator,
            Operation<Void> original,
            @Local(argsOnly = true) UUID uuid,
            @Local(argsOnly = true) ChatType.Bound parameters) {
        Event<ChatRecv> recv = new Event<>(
                new ChatRecv(
                        message,
                        Optional.of(new GameProfile(uuid, "")),
                        Optional.empty(),
                        false,
                        Optional.ofNullable(parameters.chatType())),
                true,
                false);
        Listener.getChatMessageReceive().handleValue(recv);
        if (recv.isCancelled()) {
            return;
        }
        original.call(instance, recv.context.text(), signatureData, indicator);
    }
}
