package me.matl114.mixins.versioned;

import me.matl114.versioned.accessors.GuiRenderStateLayerAccess;
import net.minecraft.client.gui.render.state.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GuiRenderState.Layer.class)
public abstract class GuiRenderStateLayerMixin implements GuiRenderStateLayerAccess {
    @Unique
    private int slimefunhelper$depth;

    @Override
    public int getDepth() {
        return this.slimefunhelper$depth;
    }

    @Override
    public void setDepth(int depth) {
        this.slimefunhelper$depth = depth;
    }
}
