package me.matl114.hacks.utils.clickgui;

import java.util.Objects;
import java.util.function.BiConsumer;
import me.matl114.hacks.modules.task.ClickGui;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** A registered ClickGui layout and the action that opens it. */
public final class ClickGuiStyle {
    private final ResourceLocation id;
    private final Component text;
    private final BiConsumer<ClickGui, ClickGui.ClickGuiMetaData> opener;

    public ClickGuiStyle(ResourceLocation id, BiConsumer<ClickGui, ClickGui.ClickGuiMetaData> opener) {
        this.id = Objects.requireNonNull(id);
        this.text = Component.translatable("widget.click-gui-style." + id.getPath());
        this.opener = Objects.requireNonNull(opener);
    }

    public ResourceLocation id() {
        return id;
    }

    public Component text() {
        return text;
    }

    public BiConsumer<ClickGui, ClickGui.ClickGuiMetaData> opener() {
        return opener;
    }
}
