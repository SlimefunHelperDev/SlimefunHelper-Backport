package me.matl114.mixins.events;

import me.matl114.events.FluidVelocityContext;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityFluidInteraction.class)
public abstract class EntityFluidInteractionEvents {
    @Inject(method = "applyCurrentTo", at = @At("HEAD"))
    private void slimefunhelper$enterFluid(TagKey<Fluid> fluid, Entity entity, double magnitude, CallbackInfo ci) {
        FluidVelocityContext.enter(fluid);
    }

    @Inject(method = "applyCurrentTo", at = @At("RETURN"))
    private void slimefunhelper$exitFluid(TagKey<Fluid> fluid, Entity entity, double magnitude, CallbackInfo ci) {
        FluidVelocityContext.exit();
    }
}
