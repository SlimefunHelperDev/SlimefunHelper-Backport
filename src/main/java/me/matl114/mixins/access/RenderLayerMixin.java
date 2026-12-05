package me.matl114.mixins.access;

import java.util.Optional;
import me.matl114.accessors.access.RenderLayerAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;

@Environment(EnvType.CLIENT)
@Mixin(RenderType.class)
public abstract class RenderLayerMixin implements RenderLayerAccess {
    @Override
    public Optional<ResourceLocation> getRenderTexture() {
        if ((Object) this instanceof RenderType.CompositeRenderType multiPhase) {
            RenderStateShard.EmptyTextureStateShard texture = ((RenderLayerParametersAccess)
                            (Object) ((RenderLayerMultiPhaseAccess) (Object) multiPhase).getState())
                    .getTextureState();
            if (texture instanceof RenderStateShard.TextureStateShard) {
                return ((RenderPhaseTextureAccess) texture).getTexture();
            }
        }
        return Optional.empty();
    }
}
