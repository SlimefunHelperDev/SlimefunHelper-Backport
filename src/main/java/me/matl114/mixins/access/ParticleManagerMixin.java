package me.matl114.mixins.access;

import java.util.Map;
import me.matl114.accessors.access.ParticleManagerAccess;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ParticleEngine.class)
public interface ParticleManagerMixin extends ParticleManagerAccess {
    @Override
    @Accessor("spriteSets")
    Map<ResourceLocation, SpriteSet> getSpriteAwareFactories();
}
