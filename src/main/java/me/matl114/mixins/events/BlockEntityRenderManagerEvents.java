package me.matl114.mixins.events;

import me.matl114.events.Event;
import me.matl114.events.RenderListener;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderManagerEvents {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    public void onRenderBlockEntity(
            BlockEntity blockEntity,
            float tickProgress,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            CallbackInfo ci) {
        Event<BlockEntity> event = new Event<>(blockEntity, true, false);
        RenderListener.getBlockEntityRenderListener().handleValue(event);
        if (event.isCancelled()) {
            ci.cancel();
        }
    }
}
