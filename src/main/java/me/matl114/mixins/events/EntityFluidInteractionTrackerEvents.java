package me.matl114.mixins.events;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.matl114.events.Event;
import me.matl114.events.FluidVelocityContext;
import me.matl114.events.Listener;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.world.entity.EntityFluidInteraction$CurrentAccumulator")
public abstract class EntityFluidInteractionTrackerEvents {
    @WrapOperation(
            method = "applyTo",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/entity/Entity;addDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private void slimefunhelper$onFluidCurrent(Entity entity, Vec3 delta, Operation<Void> original) {
        if (entity != Minecraft.getInstance().player) {
            original.call(entity, delta);
            return;
        }

        Event<Vec3> event = new Event<>(delta, true, true, FluidVelocityContext.currentFluid());
        Listener.getPlayerFluidVelocityPoint().handleValue(event);
        if (!event.isCancelled()) {
            original.call(entity, event.context());
        }
    }
}
