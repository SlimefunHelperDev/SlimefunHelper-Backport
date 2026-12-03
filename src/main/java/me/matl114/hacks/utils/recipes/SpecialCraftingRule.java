package me.matl114.hacks.utils.recipes;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.Level;

public interface SpecialCraftingRule {
    boolean matches(CraftingInput input, Level world);

    ItemStack craft(CraftingInput input, HolderLookup.Provider registries);
}
