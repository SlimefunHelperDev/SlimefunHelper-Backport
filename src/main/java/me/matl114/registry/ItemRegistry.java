package me.matl114.registry;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class ItemRegistry {
    public static void init() {}

    public static Item TESTITEM;

    static {
        TESTITEM = Items.registerItem("myitem", Item::new);
    }
}
