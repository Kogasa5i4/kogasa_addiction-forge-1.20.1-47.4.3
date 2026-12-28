package net.kogasachan.kogasa_addiction.recipe;

import net.kogasachan.kogasa_addiction.block.entity.DeepFreezeFurnaceBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * 深寒冻炉的逆炼配方选择：安装了多态合成时由玩家选择，否则取耗时最短的配方。
 */
public final class DeepFreezeRecipeSelection {

    private static final boolean POLYMORPH_LOADED = ModList.get().isLoaded("polymorph");

    private DeepFreezeRecipeSelection() {
    }

    public static Optional<KogasaCookingRecipes.ReverseMatch> select(
            DeepFreezeFurnaceBlockEntity furnace, Level level, ItemStack cooked) {
        List<KogasaCookingRecipes.ReverseMatch> candidates = KogasaCookingRecipes.findReverseAll(level, cooked);
        if (POLYMORPH_LOADED) {
            Optional<KogasaCookingRecipes.ReverseMatch> chosen = KogasaPolymorphRecipeData.selectAndSync(furnace, candidates);
            if (chosen.isPresent()) return chosen;
        }
        return candidates.stream().min(Comparator.comparingInt(KogasaCookingRecipes.ReverseMatch::cookingTime));
    }
}
