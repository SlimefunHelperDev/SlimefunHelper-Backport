package me.matl114.mixins.fix;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.matl114.hacks.InvTasks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(AbstractContainerMenu.class)
public abstract class ScreenHandlerFixMixin {

    @WrapOperation(
            method = "clicked",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/inventory/AbstractContainerMenu;doClick(IILnet/minecraft/world/inventory/ClickType;Lnet/minecraft/world/entity/player/Player;)V"))
    private void suppressDropItemSpawn(
            AbstractContainerMenu instance,
            int slotIndex,
            int button,
            ClickType actionType,
            Player player,
            Operation<Void> original) {
        boolean clientWorld = player.level().isClientSide();
        if (!clientWorld) {
            original.call(instance, slotIndex, button, actionType, player);
            return;
        }

        boolean previous = InvTasks.SUPPRESS_DROPITEM_SPAWN.get();
        InvTasks.SUPPRESS_DROPITEM_SPAWN.set(true);
        try {
            original.call(instance, slotIndex, button, actionType, player);
        } finally {
            InvTasks.SUPPRESS_DROPITEM_SPAWN.set(previous);
        }
    }
}
