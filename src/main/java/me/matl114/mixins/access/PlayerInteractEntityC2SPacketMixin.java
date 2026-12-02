package me.matl114.mixins.access;

import me.matl114.accessors.access.PlayerInteractEntityC2SPacketAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin(ServerboundInteractPacket.class)
public abstract class PlayerInteractEntityC2SPacketMixin implements PlayerInteractEntityC2SPacketAccess {
    @Override
    @Mutable
    @Accessor("entityId")
    public abstract void setEntityId(int entityId);

    @Mutable
    @Accessor("entityId")
    @Override
    public abstract int getEntityId();

    @Shadow
    @Final
    private InteractionHand hand;

    @Override
    @Mutable
    @Accessor("usingSecondaryAction")
    public abstract void setPlayerSneaking(boolean playerSneaking);

    @Override
    public boolean isAttack() {
        return this.hand == null;
    }
}
