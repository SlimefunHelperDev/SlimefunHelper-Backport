package me.matl114.hacks.utils.survival;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;

public enum ToolCategory {
    SWORD,
    BOW,
    AXE,
    MACE,
    HELMET,
    CHEST_PLATE,
    ELYTRA,
    LEGGINGS,
    BOOTS,
    TOOL;

    public static ToolCategory of(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        Item item = stack.getItem();
        var entry = item.builtInRegistryHolder();
        if (item instanceof MaceItem) {
            return MACE;
        }
        if (entry.is(ItemTags.SWORDS)) {
            return SWORD;
        }
        if (item == Items.BOW) {
            return BOW;
        }
        if (entry.is(ItemTags.AXES)) {
            return AXE;
        }
        if (entry.is(ItemTags.HEAD_ARMOR)) {
            return HELMET;
        }
        if (item == Items.ELYTRA) {
            return ELYTRA;
        }
        if (entry.is(ItemTags.CHEST_ARMOR)) {
            return CHEST_PLATE;
        }
        if (entry.is(ItemTags.LEG_ARMOR)) {
            return LEGGINGS;
        }
        if (entry.is(ItemTags.FOOT_ARMOR)) {
            return BOOTS;
        }
        if (entry.is(ItemTags.PICKAXES) || entry.is(ItemTags.SHOVELS) || entry.is(ItemTags.HOES)) {
            return TOOL;
        }
        return null;
    }
}
