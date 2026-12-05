package me.matl114.mixins.access;

import me.matl114.accessors.access.PlayerInteractEntityC2SPacketAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin(ServerboundInteractPacket.class)
public abstract class PlayerInteractEntityC2SPacketMixin implements PlayerInteractEntityC2SPacketAccess {
    @Shadow
    @Final
    public ServerboundInteractPacket.Action action;

    @Shadow
    @Final
    public static ServerboundInteractPacket.Action ATTACK_ACTION;

    @Override
    @Mutable
    @Accessor("entityId")
    public abstract void setEntityId(int entityId);

    @Mutable
    @Accessor("entityId")
    @Override
    public abstract int getEntityId();

    @Override
    @Mutable
    @Accessor("action")
    public abstract void setType(ServerboundInteractPacket.Action type);

    @Override
    @Mutable
    @Accessor("usingSecondaryAction")
    public abstract void setPlayerSneaking(boolean playerSneaking);

    @Override
    public boolean isAttack() {
        return this.action.getType() == ATTACK_ACTION.getType();
    }
}
