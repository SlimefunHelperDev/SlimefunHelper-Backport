package me.matl114.versioned.impl;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Map;
import me.matl114.utils.ItemStackUtils;
import me.matl114.versioned.DataVersion;
import me.matl114.versioned.api.VItem;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.Weapon;

public class ItemUtils_v1_21_8 implements VItem {
    @Override
    public boolean canGlide(ItemStack stack) {
        return stack.has(DataComponents.GLIDER);
    }

    @Override
    public boolean isSpear(ItemStack stack) {
        Item item = stack.getItem();
        if (item.builtInRegistryHolder().is(ItemTags.SWORDS)) {
            Integer viaId = getOptionalViaItemId(stack);
            if (viaId != null && viaId >= 1296) {
                return true;
            }
            Component name = stack.getCustomName();
            if (name != null) {
                String value = name.getString();
                if (value.contains("1.21.11") && value.contains("Spear")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Integer getOptionalViaItemId(ItemStack stack) {
        CustomData component = stack.get(DataComponents.CUSTOM_DATA);
        if (component == null) return null;
        CompoundTag nbt = component.getUnsafe();
        if (nbt != null
                && nbt.get("VV|original_hashes") instanceof CompoundTag original
                && original.get("id") instanceof IntTag intValue) {
            return intValue.intValue();
        }
        if (nbt != null && nbt.get("VB|Protocol1_21_11To1_21_9|id") instanceof IntTag intValue) {
            return intValue.intValue();
        }
        return null;
    }

    @Override
    public boolean isWeapon(ItemStack stack) {
        return stack.has(DataComponents.WEAPON);
    }

    @Override
    public boolean isTool(ItemStack stack) {
        return stack.has(DataComponents.TOOL);
    }

    @Override
    public boolean isNotAttackingTool(ItemStack stack) {
        return isTool(stack) && !isWeapon(stack);
    }

    @Override
    public boolean isShield(ItemStack stack) {
        return stack.has(DataComponents.BLOCKS_ATTACKS);
    }

    @Override
    public boolean isAxe(ItemStack stack) {
        return stack.getItem() instanceof AxeItem;
    }

    @Override
    public boolean isEatable(ItemStack stack) {
        return stack.has(DataComponents.CONSUMABLE);
    }

    @Override
    public Integer getAttackDurabilityCost(ItemStack stack) {
        Weapon weapon = stack.get(DataComponents.WEAPON);
        return weapon == null ? null : weapon.itemDamagePerAttack();
    }

    @Override
    public float getUseSpeedMultiplier(ItemStack stack) {
        return switch (stack.getUseAnimation()) {
            case EAT, DRINK, BLOCK, BOW, SPEAR, CROSSBOW, SPYGLASS, TOOT_HORN, BRUSH -> 0.2F;
            default -> 1.0F;
        };
    }

    @Override
    public ItemStack fromNbt(CompoundTag tag, HolderLookup.Provider lookup) {
        if (tag.isEmpty()) {
            return ItemStack.EMPTY;
        }
        HolderLookup.Provider registry = lookup == null ? ItemStackUtils.registry() : lookup;
        return ItemStack.CODEC
                .decode(registry.createSerializationContext(NbtOps.INSTANCE), tag)
                .getOrThrow()
                .getFirst();
    }

    @Override
    public CompoundTag toNbt(ItemStack stack, HolderLookup.Provider lookup) {
        if (stack.isEmpty()) {
            return new CompoundTag();
        }
        HolderLookup.Provider registry = lookup == null ? ItemStackUtils.registry() : lookup;
        CompoundTag result = (CompoundTag) ItemStack.CODEC
                .encodeStart(registry.createSerializationContext(NbtOps.INSTANCE), stack)
                .getOrThrow();
        result.putInt(DataVersion.DATA_VERSION_FLAG, DataVersion.getDataVersion());
        return result;
    }

    @Override
    public MutableComponent getFormattedName(ItemStack stack) {
        return Component.empty()
                .append(stack.getHoverName())
                .withStyle(stack.getRarity().color());
    }

    @Override
    public CustomModelData createModelData(int cmd) {
        return new CustomModelData(List.of((float) cmd), List.of(), List.of(), List.of());
    }

    @Override
    public Map<DataComponentType<?>, Codec<?>> getVersionCompatCodecs() {
        return Map.of();
    }
}
