package me.matl114.mixins.access;

import java.util.function.Function;
import me.matl114.accessors.access.TextRendererAccess;
import net.minecraft.client.font.FontStorage;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TextRenderer.class)
public interface TextRendererMixin extends TextRendererAccess {
    @Override
    @Accessor("fontStorageAccessor")
    Function<Identifier, FontStorage> getFontStorageAccessor();
}
