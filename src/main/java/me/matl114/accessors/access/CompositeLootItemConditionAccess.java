package me.matl114.accessors.access;

import net.minecraft.core.HolderSet;
import net.minecraft.world.level.storage.loot.predicates.CompositeLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public interface CompositeLootItemConditionAccess {
    static CompositeLootItemConditionAccess of(CompositeLootItemCondition condition) {
        return (CompositeLootItemConditionAccess) (Object) condition;
    }

    HolderSet<LootItemCondition> terms();
}
