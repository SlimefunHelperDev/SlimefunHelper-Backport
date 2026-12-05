package me.matl114.renderer.text;

import me.matl114.plugins.MainPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public final class CustomFontTextDrawer extends ResourceFontTextDrawer {
    public static final ResourceLocation UNICODE_FONT_ID = MainPlugin.identifier("unicode");

    public CustomFontTextDrawer() {
        this(Minecraft.getInstance().font);
    }

    public CustomFontTextDrawer(net.minecraft.client.gui.Font delegate) {
        super(delegate, UNICODE_FONT_ID);
    }
}
