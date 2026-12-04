package me.matl114.versioned.impl;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Map;
import me.matl114.utils.ItemStackUtils;
import me.matl114.versioned.DataVersion;
import me.matl114.versioned.api.VItem;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.component.type.WeaponComponent;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public class ItemUtils_v1_21_8 implements VItem {
    @Override
    public boolean canGlide(ItemStack stack) {
        return stack.contains(DataComponentTypes.GLIDER);
    }

    @Override
    public boolean isSpear(ItemStack stack) {
        Item item = stack.getItem();
        if (item.getRegistryEntry().isIn(ItemTags.SWORDS)) {
            Integer viaId = getOptionalViaItemId(stack);
            if (viaId != null && viaId >= 1296) {
                return true;
            }
            Text name = stack.getCustomName();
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
        NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (component == null) return null;
        NbtCompound nbt = component.getNbt();
        if (nbt != null
                && nbt.get("VV|original_hashes") instanceof NbtCompound original
                && original.get("id") instanceof NbtInt intValue) {
            return intValue.intValue();
        }
        if (nbt != null && nbt.get("VB|Protocol1_21_11To1_21_9|id") instanceof NbtInt intValue) {
            return intValue.intValue();
        }
        return null;
    }

    @Override
    public boolean isWeapon(ItemStack stack) {
        return stack.contains(DataComponentTypes.WEAPON);
    }

    @Override
    public boolean isTool(ItemStack stack) {
        return stack.contains(DataComponentTypes.TOOL);
    }

    @Override
    public boolean isNotAttackingTool(ItemStack stack) {
        return isTool(stack) && !isWeapon(stack);
    }

    @Override
    public boolean isShield(ItemStack stack) {
        return stack.contains(DataComponentTypes.BLOCKS_ATTACKS);
    }

    @Override
    public boolean isAxe(ItemStack stack) {
        return stack.getItem() instanceof AxeItem;
    }

    @Override
    public boolean isEatable(ItemStack stack) {
        return stack.contains(DataComponentTypes.CONSUMABLE);
    }

    @Override
    public Integer getAttackDurabilityCost(ItemStack stack) {
        WeaponComponent weapon = stack.get(DataComponentTypes.WEAPON);
        return weapon == null ? null : weapon.itemDamagePerAttack();
    }

    @Override
    public float getUseSpeedMultiplier(ItemStack stack) {
        return switch (stack.getUseAction()) {
            case EAT, DRINK, BLOCK, BOW, SPEAR, CROSSBOW, SPYGLASS, TOOT_HORN, BRUSH -> 0.2F;
            default -> 1.0F;
        };
    }

    @Override
    public ItemStack fromNbt(NbtCompound tag, RegistryWrapper.WrapperLookup lookup) {
        if (tag.isEmpty()) {
            return ItemStack.EMPTY;
        }
        RegistryWrapper.WrapperLookup registry = lookup == null ? ItemStackUtils.registry() : lookup;
        return ItemStack.CODEC
                .decode(registry.getOps(NbtOps.INSTANCE), tag)
                .getOrThrow()
                .getFirst();
    }

    @Override
    public NbtCompound toNbt(ItemStack stack, RegistryWrapper.WrapperLookup lookup) {
        if (stack.isEmpty()) {
            return new NbtCompound();
        }
        RegistryWrapper.WrapperLookup registry = lookup == null ? ItemStackUtils.registry() : lookup;
        NbtCompound result = (NbtCompound) ItemStack.CODEC
                .encodeStart(registry.getOps(NbtOps.INSTANCE), stack)
                .getOrThrow();
        result.putInt(DataVersion.DATA_VERSION_FLAG, DataVersion.getDataVersion());
        return result;
    }

    @Override
    public MutableText getFormattedName(ItemStack stack) {
        return Text.empty().append(stack.getName()).formatted(stack.getRarity().getFormatting());
    }

    @Override
    public CustomModelDataComponent createModelData(int cmd) {
        return new CustomModelDataComponent(List.of((float) cmd), List.of(), List.of(), List.of());
    }

    @Override
    public Map<ComponentType<?>, Codec<?>> getVersionCompatCodecs() {
        return Map.of();
    }
}
