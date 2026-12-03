package me.matl114.mixins.access;

import me.matl114.accessors.access.GuiTextRenderStateAccess;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiTextRenderState.class)
public interface GuiTextRenderStateAccessorMixin extends GuiTextRenderStateAccess {
    @Override
    @Accessor("x")
    int x();

    @Override
    @Accessor("y")
    int y();

    @Override
    @Accessor("text")
    FormattedCharSequence text();

    @Override
    @Accessor("dropShadow")
    boolean dropShadow();

    @Override
    @Accessor("color")
    int color();

    @Override
    @Accessor("backgroundColor")
    int backgroundColor();
}
