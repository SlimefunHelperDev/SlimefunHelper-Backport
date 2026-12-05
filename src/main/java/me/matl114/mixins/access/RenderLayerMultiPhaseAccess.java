package me.matl114.mixins.access;

import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderType.CompositeRenderType.class)
public interface RenderLayerMultiPhaseAccess {
    @Accessor("state")
    RenderType.CompositeState getState();
}
