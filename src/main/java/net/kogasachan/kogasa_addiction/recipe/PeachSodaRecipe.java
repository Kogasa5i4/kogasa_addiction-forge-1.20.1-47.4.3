package net.kogasachan.kogasa_addiction.recipe;

import net.kogasachan.kogasa_addiction.item.ModItems;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

/**
 * 天子锭 + 神龟药水（无论普通、延长或强化）→ 对应变种的桃子汽水。
 * 输出保留原药水的 NBT，效果转换在 {@link net.kogasachan.kogasa_addiction.item.PeachSodaItem}。
 */
public class PeachSodaRecipe extends CustomRecipe {

    public PeachSodaRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(@NotNull CraftingContainer container, @NotNull Level level) {
        boolean hasIngot = false;
        boolean hasTurtlePotion = false;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.is(ModItems.TENSHI_INGOT.get())) {
                if (hasIngot) return false;
                hasIngot = true;
            } else if (stack.is(Items.POTION)) {
                if (hasTurtlePotion || !isTurtlePotion(PotionUtils.getPotion(stack))) return false;
                hasTurtlePotion = true;
            } else {
                return false;
            }
        }
        return hasIngot && hasTurtlePotion;
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull CraftingContainer container,
                                       @NotNull RegistryAccess registryAccess) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack potionStack = container.getItem(i);
            if (!potionStack.is(Items.POTION)) continue;
            if (!isTurtlePotion(PotionUtils.getPotion(potionStack))) continue;

            ItemStack result = new ItemStack(ModItems.PEACH_SODA.get());
            PotionUtils.setPotion(result, PotionUtils.getPotion(potionStack));
            PotionUtils.setCustomEffects(result, PotionUtils.getCustomEffects(potionStack));
            return result;
        }
        return ItemStack.EMPTY;
    }

    private static boolean isTurtlePotion(Potion potion) {
        return potion == Potions.TURTLE_MASTER
                || potion == Potions.LONG_TURTLE_MASTER
                || potion == Potions.STRONG_TURTLE_MASTER;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return ModRecipes.PEACH_SODA_SERIALIZER.get();
    }
}
