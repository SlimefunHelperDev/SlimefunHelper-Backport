package me.matl114.mixins.fix;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(Entity.class)
public abstract class EntityIdFixMixin {
    @Shadow
    private int id;

    @Inject(method = "getId", at = @At("HEAD"), cancellable = true)
    private void onSkipIdCheck(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(this.id);
    }
}
