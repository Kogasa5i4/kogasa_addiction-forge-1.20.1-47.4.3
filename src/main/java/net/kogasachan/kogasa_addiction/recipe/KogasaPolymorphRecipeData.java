package net.kogasachan.kogasa_addiction.recipe;

import com.illusivesoulworks.polymorph.api.PolymorphApi;
import com.illusivesoulworks.polymorph.api.common.base.IRecipePair;
import com.illusivesoulworks.polymorph.api.common.capability.IBlockEntityRecipeData;
import com.illusivesoulworks.polymorph.common.impl.RecipePair;
import net.kogasachan.kogasa_addiction.block.entity.DeepFreezeFurnaceBlockEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * 深寒冻炉与 Polymorph（多态合成）的桥接。
 * <p>
 * Polymorph 的筛选器默认把配方的「成品」当作输出显示；而深寒冻炉的配方是反向的，
 * 所以这里改用它公开的 {@code IRecipeData} 接口直接提供一份「原料作为图标」的列表。
 * Polymorph 只在本类被调用且模组存在时才会加载。
 */
final class KogasaPolymorphRecipeData {

    private KogasaPolymorphRecipeData() {
    }

    static Optional<KogasaCookingRecipes.ReverseMatch> selectAndSync(
            DeepFreezeFurnaceBlockEntity furnace, List<KogasaCookingRecipes.ReverseMatch> candidates) {
        Optional<? extends IBlockEntityRecipeData> maybeData = PolymorphApi.common().getRecipeData(furnace);
        if (maybeData.isEmpty()) return Optional.empty();
        IBlockEntityRecipeData data = maybeData.get();

        if (candidates.isEmpty()) {
            data.setRecipesList(new TreeSet<>());
            if (!data.getListeners().isEmpty()) data.sendRecipesListToListeners(true);
            return Optional.empty();
        }

        List<KogasaCookingRecipes.ReverseMatch> sorted = new ArrayList<>(candidates);
        sorted.sort(Comparator.comparingInt(KogasaCookingRecipes.ReverseMatch::cookingTime));

        // 以还原原料作为选项图标；相同原料的多个配方只保留最快的一个。
        SortedSet<IRecipePair> pairs = new TreeSet<>();
        Map<ResourceLocation, KogasaCookingRecipes.ReverseMatch> byId = new HashMap<>();
        for (KogasaCookingRecipes.ReverseMatch match : sorted) {
            ResourceLocation id = match.recipe().getId();
            if (pairs.add(new RecipePair(id, match.uncooked()))) {
                byId.put(id, match);
            }
        }
        data.setRecipesList(pairs);

        KogasaCookingRecipes.ReverseMatch selected = null;
        Optional<? extends Recipe<?>> current = data.getSelectedRecipe();
        if (current.isPresent()) selected = byId.get(current.get().getId());
        if (selected == null) {
            for (KogasaCookingRecipes.ReverseMatch match : sorted) {
                if (byId.get(match.recipe().getId()) == match) {
                    selected = match;
                    break;
                }
            }
            if (selected == null) return Optional.empty();
            data.setSelectedRecipe(selected.recipe());
        }

        if (!data.getListeners().isEmpty()) data.sendRecipesListToListeners(false);
        return Optional.of(selected);
    }
}
