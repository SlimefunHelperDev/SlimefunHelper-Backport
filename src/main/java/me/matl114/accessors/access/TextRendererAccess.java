package me.matl114.accessors.access;

import java.util.function.Function;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.resources.ResourceLocation;

public interface TextRendererAccess {
    Function<ResourceLocation, FontSet> getFontStorageAccessor();

    static TextRendererAccess of(Font renderer) {
        return (TextRendererAccess) renderer;
    }
}
