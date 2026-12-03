package me.matl114.hacks.utils.recipes;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.ArmorDyeRecipe;
import net.minecraft.world.item.crafting.BannerDuplicateRecipe;
import net.minecraft.world.item.crafting.BookCloningRecipe;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.FireworkRocketRecipe;
import net.minecraft.world.item.crafting.FireworkStarFadeRecipe;
import net.minecraft.world.item.crafting.FireworkStarRecipe;
import net.minecraft.world.item.crafting.MapCloningRecipe;
import net.minecraft.world.item.crafting.MapExtendingRecipe;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import net.minecraft.world.item.crafting.ShieldDecorationRecipe;
import net.minecraft.world.item.crafting.TippedArrowRecipe;
import net.minecraft.world.level.Level;

public final class SpecialCraftingRules {
    private SpecialCraftingRules() {}

    private abstract static class VanillaRule<T extends CraftingRecipe> implements SpecialCraftingRule {
        private final T recipe;

        private VanillaRule(T recipe) {
            this.recipe = recipe;
        }

        @Override
        public boolean matches(CraftingInput input, Level world) {
            return recipe.matches(input, world);
        }

        @Override
        public ItemStack craft(CraftingInput input, HolderLookup.Provider registries) {
            return recipe.assemble(input, registries);
        }
    }

    public static final class ArmorDye extends VanillaRule<ArmorDyeRecipe> {
        public ArmorDye() {
            super(new ArmorDyeRecipe(CraftingBookCategory.MISC));
        }
    }

    public static final class BannerDuplicate extends VanillaRule<BannerDuplicateRecipe> {
        public BannerDuplicate() {
            super(new BannerDuplicateRecipe(CraftingBookCategory.MISC));
        }
    }

    public static final class BookCloning extends VanillaRule<BookCloningRecipe> {
        public BookCloning() {
            super(new BookCloningRecipe(CraftingBookCategory.MISC));
        }
    }

    public static final class FireworkRocket extends VanillaRule<FireworkRocketRecipe> {
        public FireworkRocket() {
            super(new FireworkRocketRecipe(CraftingBookCategory.MISC));
        }
    }

    public static final class FireworkStar extends VanillaRule<FireworkStarRecipe> {
        public FireworkStar() {
            super(new FireworkStarRecipe(CraftingBookCategory.MISC));
        }
    }

    public static final class FireworkStarFade extends VanillaRule<FireworkStarFadeRecipe> {
        public FireworkStarFade() {
            super(new FireworkStarFadeRecipe(CraftingBookCategory.MISC));
        }
    }

    public static final class MapCloning extends VanillaRule<MapCloningRecipe> {
        public MapCloning() {
            super(new MapCloningRecipe(CraftingBookCategory.MISC));
        }
    }

    public static final class MapExtending extends VanillaRule<MapExtendingRecipe> {
        public MapExtending() {
            super(new MapExtendingRecipe(CraftingBookCategory.MISC));
        }
    }

    public static final class MapLocking implements SpecialCraftingRule {
        @Override
        public boolean matches(CraftingInput input, Level world) {
            return false;
        }

        @Override
        public ItemStack craft(CraftingInput input, HolderLookup.Provider registries) {
            return ItemStack.EMPTY;
        }
    }

    public static final class NetheriteUpgrade implements SpecialCraftingRule {
        @Override
        public boolean matches(CraftingInput input, Level world) {
            return false;
        }

        @Override
        public ItemStack craft(CraftingInput input, HolderLookup.Provider registries) {
            return ItemStack.EMPTY;
        }
    }

    public static final class RepairItem extends VanillaRule<RepairItemRecipe> {
        public RepairItem() {
            super(new RepairItemRecipe(CraftingBookCategory.MISC));
        }
    }

    public static final class ShieldDecoration extends VanillaRule<ShieldDecorationRecipe> {
        public ShieldDecoration() {
            super(new ShieldDecorationRecipe(CraftingBookCategory.MISC));
        }
    }

    public static final class TippedArrow extends VanillaRule<TippedArrowRecipe> {
        public TippedArrow() {
            super(new TippedArrowRecipe(CraftingBookCategory.MISC));
        }
    }
}
