package me.matl114.mixins.events;

import com.mojang.blaze3d.vertex.PoseStack;
import me.matl114.events.Event;
import me.matl114.events.RenderListener;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderManagerEvents {
    // TODO(Ravel): target method render is ambiguous
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    public void onRenderBlockEntity(
            BlockEntity blockEntity,
            float tickProgress,
            PoseStack matrices,
            MultiBufferSource vertexConsumers,
            CallbackInfo ci) {
        Event<BlockEntity> event = new Event<>(blockEntity, true, false);
        RenderListener.getBlockEntityRenderListener().handleValue(event);
        if (event.isCancelled()) {
            ci.cancel();
        }
    }
}
