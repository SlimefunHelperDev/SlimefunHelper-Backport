package me.matl114.mixins.access;

import java.util.Optional;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderStateShard.TextureStateShard.class)
public interface RenderPhaseTextureAccess {
    @Accessor("texture")
    Optional<ResourceLocation> getTexture();
}
