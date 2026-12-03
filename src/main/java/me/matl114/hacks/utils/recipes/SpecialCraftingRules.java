package me.matl114.hacks.utils.recipes;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.crafting.BannerDuplicateRecipe;
import net.minecraft.world.item.crafting.BookCloningRecipe;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.DyeRecipe;
import net.minecraft.world.item.crafting.FireworkRocketRecipe;
import net.minecraft.world.item.crafting.FireworkStarFadeRecipe;
import net.minecraft.world.item.crafting.FireworkStarRecipe;
import net.minecraft.world.item.crafting.ImbueRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.MapExtendingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import net.minecraft.world.item.crafting.ShieldDecorationRecipe;
import net.minecraft.world.item.crafting.TransmuteRecipe;
import net.minecraft.world.level.Level;

public final class SpecialCraftingRules {
    private SpecialCraftingRules() {}

    private static final Recipe.CommonInfo COMMON_INFO = new Recipe.CommonInfo(true);

    private static Ingredient allDyes() {
        return Ingredient.of(
                Items.WHITE_DYE,
                Items.ORANGE_DYE,
                Items.MAGENTA_DYE,
                Items.LIGHT_BLUE_DYE,
                Items.YELLOW_DYE,
                Items.LIME_DYE,
                Items.PINK_DYE,
                Items.GRAY_DYE,
                Items.LIGHT_GRAY_DYE,
                Items.CYAN_DYE,
                Items.PURPLE_DYE,
                Items.BLUE_DYE,
                Items.BROWN_DYE,
                Items.GREEN_DYE,
                Items.RED_DYE,
                Items.BLACK_DYE);
    }

    private static Ingredient allBanners() {
        return Ingredient.of(
                Items.WHITE_BANNER,
                Items.ORANGE_BANNER,
                Items.MAGENTA_BANNER,
                Items.LIGHT_BLUE_BANNER,
                Items.YELLOW_BANNER,
                Items.LIME_BANNER,
                Items.PINK_BANNER,
                Items.GRAY_BANNER,
                Items.LIGHT_GRAY_BANNER,
                Items.CYAN_BANNER,
                Items.PURPLE_BANNER,
                Items.BLUE_BANNER,
                Items.BROWN_BANNER,
                Items.GREEN_BANNER,
                Items.RED_BANNER,
                Items.BLACK_BANNER);
    }

    private abstract static class VanillaRule<T extends CraftingRecipe> implements SpecialCraftingRule {
        private final Supplier<T> factory;
        private T recipe;

        private VanillaRule(Supplier<T> factory) {
            this.factory = factory;
        }

        private T getRecipe() {
            if (recipe == null) {
                recipe = factory.get();
            }
            return recipe;
        }

        @Override
        public boolean matches(CraftingInput input, Level world) {
            return getRecipe().matches(input, world);
        }

        @Override
        public ItemStack craft(CraftingInput input, HolderLookup.Provider registries) {
            return getRecipe().assemble(input);
        }
    }

    public static final class ArmorDye implements SpecialCraftingRule {
        private final Map<Item, DyeRecipe> recipes = new ConcurrentHashMap<>();

        private DyeRecipe resolveRecipe(CraftingInput input) {
            for (int i = 0; i < input.size(); i++) {
                ItemStack stack = input.getItem(i);
                if (!stack.isEmpty() && stack.is(ItemTags.CAULDRON_CAN_REMOVE_DYE)) {
                    Item item = stack.getItem();
                    return recipes.computeIfAbsent(
                            item,
                            target -> new DyeRecipe(
                                    COMMON_INFO,
                                    new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, "dyed_armor"),
                                    Ingredient.of(target),
                                    allDyes(),
                                    new ItemStackTemplate(target)));
                }
            }
            return null;
        }

        @Override
        public boolean matches(CraftingInput input, Level world) {
            DyeRecipe recipe = resolveRecipe(input);
            return recipe != null && recipe.matches(input, world);
        }

        @Override
        public ItemStack craft(CraftingInput input, HolderLookup.Provider registries) {
            DyeRecipe recipe = resolveRecipe(input);
            return recipe != null ? recipe.assemble(input) : ItemStack.EMPTY;
        }
    }

    public static final class BannerDuplicate implements SpecialCraftingRule {
        private final Map<Item, BannerDuplicateRecipe> recipes = new ConcurrentHashMap<>();

        private BannerDuplicateRecipe resolveRecipe(CraftingInput input) {
            for (int i = 0; i < input.size(); i++) {
                ItemStack stack = input.getItem(i);
                if (!stack.isEmpty() && stack.getItem() instanceof BannerItem banner) {
                    return recipes.computeIfAbsent(
                            banner,
                            item -> new BannerDuplicateRecipe(Ingredient.of(item), new ItemStackTemplate(item)));
                }
            }
            return null;
        }

        @Override
        public boolean matches(CraftingInput input, Level world) {
            BannerDuplicateRecipe recipe = resolveRecipe(input);
            return recipe != null && recipe.matches(input, world);
        }

        @Override
        public ItemStack craft(CraftingInput input, HolderLookup.Provider registries) {
            BannerDuplicateRecipe recipe = resolveRecipe(input);
            return recipe != null ? recipe.assemble(input) : ItemStack.EMPTY;
        }
    }

    public static final class BookCloning extends VanillaRule<BookCloningRecipe> {
        public BookCloning() {
            super(() -> new BookCloningRecipe(
                    Ingredient.of(Items.WRITTEN_BOOK),
                    Ingredient.of(Items.WRITABLE_BOOK),
                    BookCloningRecipe.DEFAULT_BOOK_GENERATION_RANGES,
                    new ItemStackTemplate(Items.WRITTEN_BOOK)));
        }
    }

    public static final class FireworkRocket extends VanillaRule<FireworkRocketRecipe> {
        public FireworkRocket() {
            super(() -> new FireworkRocketRecipe(
                    Ingredient.of(Items.PAPER),
                    Ingredient.of(Items.GUNPOWDER),
                    Ingredient.of(Items.FIREWORK_STAR),
                    new ItemStackTemplate(Items.FIREWORK_ROCKET, 3)));
        }
    }

    public static final class FireworkStar extends VanillaRule<FireworkStarRecipe> {
        public FireworkStar() {
            super(() -> new FireworkStarRecipe(
                    Map.of(
                            FireworkExplosion.Shape.BURST,
                            Ingredient.of(Items.FEATHER),
                            FireworkExplosion.Shape.CREEPER,
                            Ingredient.of(
                                    Items.SKELETON_SKULL,
                                    Items.WITHER_SKELETON_SKULL,
                                    Items.CREEPER_HEAD,
                                    Items.PLAYER_HEAD,
                                    Items.ZOMBIE_HEAD,
                                    Items.PIGLIN_HEAD,
                                    Items.DRAGON_HEAD),
                            FireworkExplosion.Shape.LARGE_BALL,
                            Ingredient.of(Items.FIRE_CHARGE),
                            FireworkExplosion.Shape.STAR,
                            Ingredient.of(Items.GOLD_NUGGET)),
                    Ingredient.of(Items.DIAMOND),
                    Ingredient.of(Items.GLOWSTONE_DUST),
                    Ingredient.of(Items.GUNPOWDER),
                    allDyes(),
                    new ItemStackTemplate(Items.FIREWORK_STAR)));
        }
    }

    public static final class FireworkStarFade extends VanillaRule<FireworkStarFadeRecipe> {
        public FireworkStarFade() {
            super(() -> new FireworkStarFadeRecipe(
                    Ingredient.of(Items.FIREWORK_STAR), allDyes(), new ItemStackTemplate(Items.FIREWORK_STAR)));
        }
    }

    public static final class MapCloning extends VanillaRule<TransmuteRecipe> {
        public MapCloning() {
            super(() -> new TransmuteRecipe(
                    COMMON_INFO,
                    new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, "map_cloning"),
                    Ingredient.of(Items.FILLED_MAP),
                    Ingredient.of(Items.MAP),
                    MinMaxBounds.Ints.between(1, 8),
                    new ItemStackTemplate(Items.FILLED_MAP),
                    true));
        }
    }

    public static final class MapExtending extends VanillaRule<MapExtendingRecipe> {
        public MapExtending() {
            super(() -> new MapExtendingRecipe(
                    Ingredient.of(Items.FILLED_MAP),
                    Ingredient.of(Items.PAPER),
                    new ItemStackTemplate(Items.FILLED_MAP)));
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
            super(() -> RepairItemRecipe.INSTANCE);
        }
    }

    public static final class ShieldDecoration extends VanillaRule<ShieldDecorationRecipe> {
        public ShieldDecoration() {
            super(() -> new ShieldDecorationRecipe(
                    allBanners(), Ingredient.of(Items.SHIELD), new ItemStackTemplate(Items.SHIELD)));
        }
    }

    public static final class TippedArrow extends VanillaRule<ImbueRecipe> {
        public TippedArrow() {
            super(() -> new ImbueRecipe(
                    COMMON_INFO,
                    new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""),
                    Ingredient.of(Items.LINGERING_POTION),
                    Ingredient.of(Items.ARROW),
                    new ItemStackTemplate(Items.TIPPED_ARROW, 8)));
        }
    }
}
