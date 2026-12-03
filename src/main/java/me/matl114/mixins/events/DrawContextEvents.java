package me.matl114.mixins.events;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import me.matl114.events.RenderListener;
import me.matl114.events.impl.TooltipsRender;
import me.matl114.versioned.api.VDrawContext;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GuiGraphicsExtractor.class)
public abstract class DrawContextEvents {
    @WrapMethod(method = "tooltip")
    private void onRenderTooltip(
            Font textRenderer,
            List<ClientTooltipComponent> components,
            int x,
            int y,
            ClientTooltipPositioner positioner,
            @org.jspecify.annotations.Nullable Identifier texture,
            boolean extraSpaceAfterFirstLine,
            Operation<Void> original) {
        TooltipsRender tooltipRender = new TooltipsRender(
                VDrawContext.of((GuiGraphicsExtractor) (Object) this), components, x, y, positioner, texture);
        RenderListener.getRenderTooltipEvent().broadcast(tooltipRender);
        original.call(
                textRenderer,
                components,
                tooltipRender.x,
                tooltipRender.y,
                positioner,
                texture,
                extraSpaceAfterFirstLine);
    }
}
