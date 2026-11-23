package me.matl114.accessors.access;

import net.minecraft.network.protocol.game.ServerboundInteractPacket;

public interface PlayerInteractEntityC2SPacketAccess {
    void setEntityId(int entityId);

    int getEntityId();

    void setType(ServerboundInteractPacket.Action type);

    void setPlayerSneaking(boolean playerSneaking);

    boolean isAttack();

    static PlayerInteractEntityC2SPacketAccess of(ServerboundInteractPacket packet) {
        return (PlayerInteractEntityC2SPacketAccess) packet;
    }
}
