package net.kogasachan.kogasa_addiction.recipe;

import net.kogasachan.kogasa_addiction.Config;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * 疾速熔炉与深寒冻炉共用的烹饪配方查找。
 * 四类原版烹饪配方都参与：高炉、烟熏炉、熔炉、营火。
 */
public final class KogasaCookingRecipes {

    /** 疾速熔炉可用的所有烹饪配方类型。 */
    private static final List<RecipeType<? extends AbstractCookingRecipe>> COOKING_TYPES = List.of(
            RecipeType.BLASTING,
            RecipeType.SMOKING,
            RecipeType.SMELTING,
            RecipeType.CAMPFIRE_COOKING
    );

    private static final TagKey<Item> FORGE_ORES = ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ores"));

    private KogasaCookingRecipes() {
    }

    /** 疾速熔炉匹配：取耗时最短的配方。 */
    public record RapidMatch(AbstractCookingRecipe recipe, int cookingTime) {
    }

    /** 深寒冻炉匹配：recipe 的产物等于输入，uncooked 是还原出的原料。 */
    public record ReverseMatch(AbstractCookingRecipe recipe, ItemStack uncooked, int cookingTime) {
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Optional<? extends AbstractCookingRecipe> findFor(Level level, RecipeType<?> type, ItemStack stack) {
        return level.getRecipeManager().getRecipeFor((RecipeType) type, new SimpleContainer(stack), level);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static List<AbstractCookingRecipe> allRecipesFor(Level level, RecipeType<?> type) {
        return (List) level.getRecipeManager().getAllRecipesFor((RecipeType) type);
    }

    /**
     * 在四类烹饪配方中寻找当前原料可用的最短配方（高炉/烟熏炉的 100 tick 配方优先于熔炉的 200 tick）。
     */
    public static Optional<RapidMatch> findFastest(Level level, ItemStack input) {
        if (input.isEmpty()) return Optional.empty();

        AbstractCookingRecipe best = null;
        for (RecipeType<? extends AbstractCookingRecipe> type : COOKING_TYPES) {
            Optional<? extends AbstractCookingRecipe> found = findFor(level, type, input);
            if (found.isEmpty()) continue;
            AbstractCookingRecipe recipe = found.get();
            if (best == null || recipe.getCookingTime() < best.getCookingTime()) {
                best = recipe;
            }
        }
        if (best == null) return Optional.empty();
        return Optional.of(new RapidMatch(best, Math.max(1, best.getCookingTime() / 4)));
    }

    /**
     * 枚举四类烹饪配方中所有可以逆向还原的配方。
     * 每个匹配包含熟物（配方产物）对应的未烹饪原料；矿石过滤规则与机器一致。
     * 供 JEI 配方页等需要一次列出全部逆向配方的调用方使用。
     */
    public static List<ReverseMatch> allReverseMatches(Level level) {
        List<ReverseMatch> matches = new ArrayList<>();
        for (RecipeType<? extends AbstractCookingRecipe> type : COOKING_TYPES) {
            for (AbstractCookingRecipe recipe : allRecipesFor(level, type)) {
                ItemStack output = recipe.getResultItem(level.registryAccess());
                if (output.isEmpty()) continue;

                ItemStack uncooked = pickUncookedInput(recipe);
                if (uncooked.isEmpty()) continue;

                matches.add(new ReverseMatch(recipe, uncooked, Math.max(1, recipe.getCookingTime())));
            }
        }
        return matches;
    }

    /**
     * 逆向查找：把所有烹饪配方的成品与输入的熟物比较，找到对应的未烹饪原料。
     * 默认排除 {@code forge:ores} 矿石方块（远古残骸例外），保留粗矿等普通原料。
     */
    public static List<ReverseMatch> findReverseAll(Level level, ItemStack cooked) {
        if (cooked.isEmpty()) return List.of();

        List<ReverseMatch> matches = new ArrayList<>();
        for (ReverseMatch match : allReverseMatches(level)) {
            ItemStack output = match.recipe().getResultItem(level.registryAccess());
            if (ItemStack.isSameItemSameTags(output, cooked)) {
                matches.add(match);
            }
        }
        return matches;
    }

    /** 未安装多态合成时的默认选择：耗时最短的逆向配方。 */
    public static Optional<ReverseMatch> findReverse(Level level, ItemStack cooked) {
        return findReverseAll(level, cooked).stream()
                .min(Comparator.comparingInt(ReverseMatch::cookingTime));
    }

    /**
     * 展开配方第一格原料的 Tag，返回应用矿石过滤后的全部候选。
     * 深寒冻炉运行时取首个候选；JEI 则把整个列表放入同一个输出槽循环展示。
     */
    public static List<ItemStack> getUncookedInputs(AbstractCookingRecipe recipe) {
        if (recipe.getIngredients().isEmpty()) return List.of();
        List<ItemStack> candidates = new ArrayList<>();
        Set<Item> seen = new HashSet<>();
        for (ItemStack candidate : recipe.getIngredients().get(0).getItems()) {
            if (candidate.isEmpty()) continue;
            if (!Config.DEEP_FREEZE_ALLOW_ORE_BLOCKS.get()
                    && candidate.is(FORGE_ORES)
                    && !candidate.is(Items.ANCIENT_DEBRIS)) {
                continue;
            }
            if (seen.add(candidate.getItem())) {
                candidates.add(candidate.copyWithCount(1));
            }
        }
        return candidates;
    }

    private static ItemStack pickUncookedInput(AbstractCookingRecipe recipe) {
        List<ItemStack> candidates = getUncookedInputs(recipe);
        return candidates.isEmpty() ? ItemStack.EMPTY : candidates.get(0);
    }
}
