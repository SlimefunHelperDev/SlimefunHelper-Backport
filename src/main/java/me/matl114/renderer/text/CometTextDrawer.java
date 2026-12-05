package me.matl114.renderer.text;

import me.matl114.plugins.MainPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public final class CometTextDrawer extends ResourceFontTextDrawer {
    public static final ResourceLocation COMET_FONT_ID = MainPlugin.identifier("comet");

    public CometTextDrawer() {
        this(Minecraft.getInstance().font);
    }

    public CometTextDrawer(net.minecraft.client.gui.Font delegate) {
        super(delegate, COMET_FONT_ID);
    }
}
