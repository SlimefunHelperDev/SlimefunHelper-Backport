package me.matl114.registry;

import me.matl114.plugins.MainPlugin;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class ItemRegistry {
    public static void init() {}

    public static Item TESTITEM;

    static {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, MainPlugin.identifier("myitem"));
        TESTITEM = Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));
    }
}
