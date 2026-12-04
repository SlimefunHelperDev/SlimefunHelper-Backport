package me.matl114.mixins.fix;

import me.matl114.accessors.interfaces.MetadataHolder;
import me.matl114.hacks.RenderTasks;
import me.matl114.hacks.modules.render.RenderOptimize;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.AbstractSignBlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignBlockEntityRenderer.class)
public abstract class SignBlockEntityRendererFixMixin {
    @Inject(method = "renderText", at = @At("HEAD"), cancellable = true)
    private void onRenderSignText(
            BlockPos pos,
            SignText signText,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            int lineHeight,
            int color,
            boolean front,
            CallbackInfo ci) {
        var world = MinecraftClient.getInstance().world;
        if (world == null || !(world.getBlockEntity(pos) instanceof SignBlockEntity sign)) return;
        if (!(sign instanceof MetadataHolder holder)) return;
        RenderOptimize optimize = RenderTasks.getRenderOptimize();
        if (!optimize.enableBlockLabelRenderOpt.get()
                || !(holder.getMetadata().get(optimize, RenderOptimize.KEY_RENDER_CONTROL)
                        instanceof RenderOptimize.RenderController controller)) {
            return;
        }
        if ((signText == sign.getBackText() && controller.hideLabelBack())
                || (signText == sign.getFrontText() && controller.hideLabelFront())) {
            ci.cancel();
        }
    }
}
