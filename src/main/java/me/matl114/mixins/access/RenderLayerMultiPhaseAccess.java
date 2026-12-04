package me.matl114.mixins.access;

import net.minecraft.client.render.RenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderLayer.MultiPhase.class)
public interface RenderLayerMultiPhaseAccess {
    @Accessor("phases")
    RenderLayer.MultiPhaseParameters getPhases();
}
