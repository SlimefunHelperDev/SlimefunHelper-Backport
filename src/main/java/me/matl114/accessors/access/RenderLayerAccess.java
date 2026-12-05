package me.matl114.accessors.access;

import java.util.Optional;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public interface RenderLayerAccess {
    public Optional<ResourceLocation> getRenderTexture();

    static RenderLayerAccess of(RenderType layer) {
        return (RenderLayerAccess) layer;
    }
}
