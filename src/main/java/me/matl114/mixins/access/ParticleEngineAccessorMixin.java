package me.matl114.mixins.access;

import me.matl114.accessors.access.ParticleEngineAccess;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ParticleEngine.class)
public interface ParticleEngineAccessorMixin extends ParticleEngineAccess {
    @Override
    @Accessor("resourceManager")
    ParticleResources getResourceManager();
}
