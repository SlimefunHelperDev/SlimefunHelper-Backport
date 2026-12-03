package me.matl114.accessors.access;

import net.minecraft.util.FormattedCharSequence;

public interface GuiTextRenderStateAccess {
    int x();

    int y();

    FormattedCharSequence text();

    boolean dropShadow();

    int color();

    int backgroundColor();
}
