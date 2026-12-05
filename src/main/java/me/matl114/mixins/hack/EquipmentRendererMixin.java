package me.matl114.mixins.hack;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.matl114.hacks.modules.render.NoRender;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Environment(EnvType.CLIENT)
@Mixin(EquipmentLayerRenderer.class)
public abstract class EquipmentRendererMixin {
    private static final String RENDER_METHOD =
            "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/resources/ResourceLocation;)V";

    // TODO(Ravel): target not a literal or array of literals
    // TODO(Ravel): target not a literal or array of literals
    @WrapWithCondition(
            method = RENDER_METHOD,
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/model/Model;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"))
    private boolean noArmorRender(
            Model model, PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        return !NoRender.INSTANCE.noArmorRender();
    }

    // TODO(Ravel): target not a literal or array of literals
    // TODO(Ravel): target not a literal or array of literals
    @WrapWithCondition(
            method = RENDER_METHOD,
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/model/Model;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"))
    private boolean noArmorTrimRender(
            Model model, PoseStack matrices, VertexConsumer vertices, int light, int overlay) {
        return !NoRender.INSTANCE.noArmorRender() && !NoRender.INSTANCE.noArmorTrimRender();
    }

    // TODO(Ravel): target not a literal or array of literals
    // TODO(Ravel): target not a literal or array of literals
    @ModifyArg(
            method = RENDER_METHOD,
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/entity/ItemRenderer;getArmorFoilBuffer(Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/RenderType;Z)Lcom/mojang/blaze3d/vertex/VertexConsumer;"),
            index = 2)
    private boolean noArmorGlintRender(boolean hasGlint) {
        return hasGlint && !NoRender.INSTANCE.noArmorGlintRender();
    }
}
