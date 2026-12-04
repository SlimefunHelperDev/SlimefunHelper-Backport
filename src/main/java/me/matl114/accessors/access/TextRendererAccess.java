package me.matl114.accessors.access;

import java.util.function.Function;
import net.minecraft.client.font.FontStorage;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.util.Identifier;

public interface TextRendererAccess {
    Function<Identifier, FontStorage> getFontStorageAccessor();

    static TextRendererAccess of(TextRenderer renderer) {
        return (TextRendererAccess) renderer;
    }
}
