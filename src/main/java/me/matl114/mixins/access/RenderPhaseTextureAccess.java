package me.matl114.mixins.access;

import java.util.Optional;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderPhase.Texture.class)
public interface RenderPhaseTextureAccess {
    @Accessor("id")
    Optional<Identifier> getId();
}
