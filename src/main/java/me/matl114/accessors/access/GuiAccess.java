package me.matl114.accessors.access;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;

public interface GuiAccess {
    static GuiAccess of(Gui gui) {
        return (GuiAccess) (Object) gui;
    }

    @Nullable
    Screen slimefunhelper$getScreen();

    void slimefunhelper$setScreen(@Nullable Screen screen);

    boolean slimefunhelper$isClientLevelTeardownInProgress();
}
