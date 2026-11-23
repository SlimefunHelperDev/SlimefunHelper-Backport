package me.matl114.mixins.hack;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import me.matl114.hacks.modules.render.HandView;
import me.matl114.hacks.utils.render.EntityModelCollector;
import me.matl114.versioned.api.ModelFaceFactory;
import me.matl114.versioned.impl.HandFaceRenderer_v1_21_11;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    private static final HandFaceRenderer_v1_21_11 MODEL_FACE = ModelFaceFactory.getInstance();

    @Inject(
            method =
                    "renderItem(Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II[ILjava/util/List;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/item/ItemStackRenderState$FoilType;)V",
            at = @At("HEAD"))
    private static void captureEntityItemStart(
            ItemDisplayContext displayContext,
            PoseStack matrices,
            MultiBufferSource vertexConsumers,
            int light,
            int overlay,
            int[] tintLayers,
            List<BakedQuad> quads,
            RenderType renderLayer,
            ItemStackRenderState.FoilType glintType,
            CallbackInfo ci) {
        EntityModelCollector.captureItemQuads(vertexConsumers, matrices, quads, renderLayer);
    }

    @Inject(
            method =
                    "renderItem(Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II[ILjava/util/List;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/item/ItemStackRenderState$FoilType;)V",
            at = @At("RETURN"))
    private static void captureEntityItemEnd(
            ItemDisplayContext displayContext,
            PoseStack matrices,
            MultiBufferSource vertexConsumers,
            int light,
            int overlay,
            int[] tintLayers,
            List<BakedQuad> quads,
            RenderType renderLayer,
            ItemStackRenderState.FoilType glintType,
            CallbackInfo ci) {
        EntityModelCollector.finishItemQuads(vertexConsumers);
    }

    @Inject(
            method =
                    "renderItem(Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II[ILjava/util/List;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/item/ItemStackRenderState$FoilType;)V",
            at = @At("RETURN"))
    private static void captureFirstPersonItem(
            ItemDisplayContext displayContext,
            PoseStack matrices,
            MultiBufferSource vertexConsumers,
            int light,
            int overlay,
            int[] tintLayers,
            List<BakedQuad> quads,
            RenderType renderLayer,
            ItemStackRenderState.FoilType glintType,
            CallbackInfo ci) {
        if (!displayContext.firstPerson()
                || HandView.INSTANCE == null
                || !HandView.INSTANCE.isActive()
                || !HandView.INSTANCE.glow.get()) return;
        MODEL_FACE.begin();
        MODEL_FACE.submitItem(matrices, quads, renderLayer, -1);
        MODEL_FACE.render(HandView.INSTANCE.glowColor.get().withAlpha(HandView.INSTANCE.glowAlpha.get()));
    }
}
