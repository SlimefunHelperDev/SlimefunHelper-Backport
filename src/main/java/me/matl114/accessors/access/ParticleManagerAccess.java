package me.matl114.accessors.access;

import java.util.Map;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.util.Identifier;

public interface ParticleManagerAccess {
    Map<Identifier, SpriteProvider> getSpriteAwareFactories();

    static ParticleManagerAccess of(ParticleManager manager) {
        return (ParticleManagerAccess) manager;
    }
}
