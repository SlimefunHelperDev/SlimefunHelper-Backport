package me.matl114.mixins.hack;

import com.mojang.blaze3d.vertex.PoseStack;
import me.matl114.accessors.interfaces.MetadataHolder;
import me.matl114.hacks.RenderTasks;
import me.matl114.hacks.modules.render.RenderOptimize;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignRenderer.class)
public abstract class AbstractSignBlockEntityRendererMixin {
    @Inject(method = "renderSignText", at = @At("HEAD"), cancellable = true)
    private void onRenderSignText(
            BlockPos pos,
            SignText signText,
            PoseStack matrices,
            MultiBufferSource vertexConsumers,
            int light,
            int lineHeight,
            int color,
            boolean front,
            CallbackInfo ci) {
        var world = Minecraft.getInstance().level;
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
