package me.matl114.mixins.versioned;

import me.matl114.versioned.accessors.GuiRenderStateLayerAccess;
import me.matl114.versioned.impl.DrawContext_v26_1;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.state.gui.GuiRenderState$Node")
public abstract class GuiRenderStateLayerMixin implements GuiRenderStateLayerAccess {
    // add depth impl
    @Inject(method = "<init>", at = @At(value = "RETURN"))
    private void onInit(CallbackInfo ci) {
        this.depthLevel = DrawContext_v26_1.getCurrentDepthLevel();
    }

    @Unique
    int depthLevel = 0;

    @Unique
    public int getDepth() {
        return depthLevel;
    }

    @Unique
    public void setDepth(int depth) {
        this.depthLevel = depth;
    }
}
