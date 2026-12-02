package me.matl114.events;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

public final class FluidVelocityContext {
    private static final ThreadLocal<TagKey<Fluid>> CURRENT_FLUID = new ThreadLocal<>();

    private FluidVelocityContext() {}

    public static void enter(TagKey<Fluid> fluid) {
        CURRENT_FLUID.set(fluid);
    }

    public static void exit() {
        CURRENT_FLUID.remove();
    }

    public static TagKey<Fluid> currentFluid() {
        return CURRENT_FLUID.get();
    }
}
