package me.matl114.mixins.events;

import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import me.matl114.events.RenderListener;
import me.matl114.versioned.impl.DrawContext3d_v26_1;
import me.matl114.versioned.impl.Render_v26_1;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class WorldRendererEvents {
    @Shadow
    @Final
    private SubmitNodeStorage submitNodeStorage;

    @Inject(
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher;prepareFrame(Lnet/minecraft/client/renderer/SubmitNodeStorage;)Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;",
                            shift = At.Shift.BEFORE),
            method = "render")
    public void renderMore(
            GraphicsResourceAllocator allocator,
            boolean renderOutline,
            CameraRenderState cameraState,
            GpuBufferSlice fogBuffer,
            Vector4f fogColor,
            boolean renderSky,
            boolean consistentDepthRequired,
            CallbackInfo ci) {
        Matrix4f modelViewMatrix = new Matrix4f(cameraState.viewRotationMatrix);
        Matrix4f projectionMatrix = new Matrix4f(cameraState.projectionMatrix);
        RenderListener.setWorldModelViewMatrix(modelViewMatrix);
        RenderListener.setWorldBasicProjectionMatrix(projectionMatrix);
        RenderListener.setWorldProjectionMatrix(new Matrix4f(projectionMatrix));
        DrawContext3d_v26_1.discardPending();
        Render_v26_1.setCollector(submitNodeStorage);
        try {
            RenderListener.renderWorldTasks(
                    new PoseStack(), Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
        } finally {
            Render_v26_1.setCollector(null);
        }
    }

    // the feature dispatcher is free again and the level projection is still active here
    @Inject(
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;close()V",
                            shift = At.Shift.AFTER),
            method = "render")
    public void renderPlanes(CallbackInfo ci) {
        DrawContext3d_v26_1.flush();
    }

    // this mixin clash with sodium mixin

    //    @WrapOperation(method = "fillBlockEntityRenderStates", at = @At(value = "INVOKE", target =
    // "Lnet/minecraft/client/render/block/entity/BlockEntityRenderManager;getRenderState(Lnet/minecraft/block/entity/BlockEntity;FLnet/minecraft/client/render/command/ModelCommandRenderer$CrumblingOverlayCommand;)Lnet/minecraft/client/render/block/entity/state/BlockEntityRenderState;", ordinal = 0))
    //    public BlockEntityRenderState onBlockEntityRenderState(BlockEntityRenderManager instance, BlockEntity
    // blockEntity, float tickProgress, ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlay,
    // Operation<BlockEntityRenderState> original){
    //        Event<BlockEntity> event = new Event<>(blockEntity, true, false);
    //        RenderListener.getBlockEntityRenderListener().handleValue(event);
    //        if(event.isCancelled()){
    //            return null;
    //        }else {
    //            return original.call(instance, blockEntity, tickProgress, crumblingOverlay);
    //        }
    //    }
}
