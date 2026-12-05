package me.matl114.events.impl;

import java.util.List;
import me.matl114.versioned.api.VDrawContext;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class TooltipsRender {
    public final VDrawContext context;
    public final List<ClientTooltipComponent> components;
    public final ClientTooltipPositioner positioner;

    @Nullable
    public final ResourceLocation texture;

    public int x;
    public int y;

    public TooltipsRender(
            VDrawContext context,
            List<ClientTooltipComponent> components,
            int x,
            int y,
            ClientTooltipPositioner positioner,
            @Nullable ResourceLocation texture) {
        this.context = context;
        this.components = components;
        this.x = x;
        this.y = y;
        this.positioner = positioner;
        this.texture = texture;
    }
}
