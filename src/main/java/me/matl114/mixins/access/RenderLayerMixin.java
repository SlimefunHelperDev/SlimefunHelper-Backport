package me.matl114.mixins.access;

import java.util.Optional;
import me.matl114.accessors.access.RenderLayerAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;

@Environment(EnvType.CLIENT)
@Mixin(RenderLayer.class)
public abstract class RenderLayerMixin implements RenderLayerAccess {
    @Override
    public Optional<Identifier> getRenderTexture() {
        if ((Object) this instanceof RenderLayer.MultiPhase multiPhase) {
            RenderPhase.TextureBase texture = ((RenderLayerParametersAccess)
                            (Object) ((RenderLayerMultiPhaseAccess) (Object) multiPhase).getPhases())
                    .getTexture();
            if (texture instanceof RenderPhase.Texture) {
                return ((RenderPhaseTextureAccess) texture).getId();
            }
        }
        return Optional.empty();
    }
}
