package me.matl114.mixins.access;

import me.matl114.accessors.access.AbstractCauldronBlockAccess;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractCauldronBlock.class)
public interface AbstractCauldronBlockAccessorMixin extends AbstractCauldronBlockAccess {
    @Override
    @Accessor("interactions")
    CauldronInteraction.Dispatcher slimefunhelper$getInteractions();
}
