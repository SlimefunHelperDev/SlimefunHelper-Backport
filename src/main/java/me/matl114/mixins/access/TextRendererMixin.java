package me.matl114.mixins.access;

import java.util.function.Function;
import me.matl114.accessors.access.TextRendererAccess;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Font.class)
public interface TextRendererMixin extends TextRendererAccess {
    @Override
    @Accessor("fonts")
    Function<ResourceLocation, FontSet> getFontStorageAccessor();
}
