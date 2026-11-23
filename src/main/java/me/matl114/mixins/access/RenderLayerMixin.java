package me.matl114.mixins.access;

import java.util.Optional;
import me.matl114.accessors.access.RenderLayerAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(RenderType.class)
public abstract class RenderLayerMixin implements RenderLayerAccess {
    @Shadow
    @Final
    private RenderSetup state;

    @Unique
    Optional<Identifier> optionalRenderTexture;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void onInit(CallbackInfo ci) {
        optionalRenderTexture =
                this.state.textures.values().stream().findFirst().map(RenderSetup.TextureBinding::location);
    }

    public Optional<Identifier> getRenderTexture() {
        return optionalRenderTexture;
    }
}
