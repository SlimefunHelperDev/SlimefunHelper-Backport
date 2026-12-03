package me.matl114.mixins.access;

import me.matl114.accessors.access.GuiAccess;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Gui.class)
public interface GuiAccessorMixin extends GuiAccess {
    @Override
    @Accessor("screen")
    @Nullable
    Screen slimefunhelper$getScreen();

    @Override
    @Accessor("screen")
    void slimefunhelper$setScreen(@Nullable Screen screen);

    @Override
    @Accessor("clientLevelTeardownInProgress")
    boolean slimefunhelper$isClientLevelTeardownInProgress();
}
