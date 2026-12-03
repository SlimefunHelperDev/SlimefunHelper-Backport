package me.matl114.mixins.access;

import me.matl114.accessors.access.CompositeLootItemConditionAccess;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.storage.loot.predicates.CompositeLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CompositeLootItemCondition.class)
public interface CompositeLootItemConditionAccessorMixin extends CompositeLootItemConditionAccess {
    @Override
    @Accessor("terms")
    HolderSet<LootItemCondition> terms();
}
