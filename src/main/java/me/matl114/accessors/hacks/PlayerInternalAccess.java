package me.matl114.accessors.hacks;

import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public interface PlayerInternalAccess extends EntityInternalAccess<Player> {
    Vec3 invokeMaybeBackOffFromEdge(Vec3 movement, MoverType moverType);
}
