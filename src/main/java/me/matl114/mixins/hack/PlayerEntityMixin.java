package me.matl114.mixins.hack;

import me.matl114.accessors.events.LivingEntityAccess;
import me.matl114.accessors.events.PlayerEntityAccess;
import me.matl114.accessors.hacks.EntityInternalAccess;
import me.matl114.accessors.hacks.PlayerInternalAccess;
import me.matl114.hacks.modules.combat.CombatExtra;
import me.matl114.hacks.modules.combat.PositionPredict;
import me.matl114.hacks.modules.interact.InteractExtra;
import me.matl114.hacks.utils.entity.Predictor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(Player.class)
public abstract class PlayerEntityMixin extends LivingEntity
        implements LivingEntityAccess<Player>,
                EntityInternalAccess<Player>,
                PlayerInternalAccess,
                PlayerEntityAccess<Player> {
    protected PlayerEntityMixin(EntityType<? extends LivingEntity> entityType, Level world) {
        super(entityType, world);
    }

    @Invoker("maybeBackOffFromEdge")
    public abstract Vec3 invokeMaybeBackOffFromEdge(Vec3 movement, MoverType moverType);

    @Override
    public Predictor getPositionPredictor() {
        return PositionPredict.getPlayerPredictor(this);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void positionRecordTick(CallbackInfo ci) {
        getPositionPredictor().tick();
    }

    @Inject(method = "blockInteractionRange", at = @At("RETURN"), cancellable = true)
    private void getBlockInteractionRange(CallbackInfoReturnable<Double> cir) {
        double reach = InteractExtra.INSTANCE.reachDistance.get();
        if (reach > 1E-6) {
            cir.setReturnValue(cir.getReturnValueD() + reach);
        }
    }

    @Inject(method = "entityInteractionRange", at = @At("RETURN"), cancellable = true)
    private void getEntityInteractionRange(CallbackInfoReturnable<Double> cir) {
        if (CombatExtra.INSTANCE.range.get() > 0.1) {
            cir.setReturnValue(CombatExtra.INSTANCE.getAttackRange());
        }
    }
}
