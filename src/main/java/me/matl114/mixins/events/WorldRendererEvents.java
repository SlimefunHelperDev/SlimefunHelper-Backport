package me.matl114.mixins.events;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.vertex.PoseStack;
import me.matl114.events.Event;
import me.matl114.events.RenderListener;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class WorldRendererEvents {
    @Inject(at = @At("RETURN"), method = "renderLevel")
    public void renderMore(
            GraphicsResourceAllocator allocator,
            DeltaTracker tickCounter,
            boolean renderBlockOutline,
            CameraRenderState cameraState,
            Matrix4fc positionMatrix,
            GpuBufferSlice fogBuffer,
            Vector4f fogColor,
            boolean renderSky,
            ChunkSectionsToRender chunkSections,
            CallbackInfo ci) {
        Matrix4f modelViewMatrix = new Matrix4f(positionMatrix);
        Matrix4f projectionMatrix = new Matrix4f(cameraState.projectionMatrix);
        RenderListener.setWorldModelViewMatrix(modelViewMatrix);
        RenderListener.setWorldBasicProjectionMatrix(projectionMatrix);
        RenderListener.setWorldProjectionMatrix(new Matrix4f(projectionMatrix));
        PoseStack matrixStack = new PoseStack();
        matrixStack.mulPose(modelViewMatrix);
        RenderListener.renderWorldTasks(matrixStack, tickCounter.getGameTimeDeltaPartialTick(false));
    }

    @WrapOperation(
            method = "extractVisibleEntities",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z"))
    public boolean onEntityRenderEvent(
            EntityRenderDispatcher instance,
            Entity entity,
            Frustum frustum,
            double x,
            double y,
            double z,
            Operation<Boolean> original) {
        Event<Entity> event = new Event<>(entity, true, false);
        RenderListener.getEntityRenderListener().handleValue(event);
        if (event.isCancelled()) {
            return false;
        }
        return original.call(instance, entity, frustum, x, y, z);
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
