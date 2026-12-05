package me.matl114.accessors.access;

import java.util.Map;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.resources.ResourceLocation;

public interface ParticleManagerAccess {
    Map<ResourceLocation, SpriteSet> getSpriteAwareFactories();

    static ParticleManagerAccess of(ParticleEngine manager) {
        return (ParticleManagerAccess) manager;
    }
}
