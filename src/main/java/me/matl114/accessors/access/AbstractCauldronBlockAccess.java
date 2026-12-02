package me.matl114.accessors.access;

import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.level.block.AbstractCauldronBlock;

public interface AbstractCauldronBlockAccess {
    CauldronInteraction.Dispatcher slimefunhelper$getInteractions();

    static AbstractCauldronBlockAccess of(AbstractCauldronBlock block) {
        return (AbstractCauldronBlockAccess) (Object) block;
    }
}
