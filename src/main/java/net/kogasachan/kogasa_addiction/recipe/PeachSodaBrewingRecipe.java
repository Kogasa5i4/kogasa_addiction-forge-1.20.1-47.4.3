package net.kogasachan.kogasa_addiction.recipe;

import net.kogasachan.kogasa_addiction.item.ModItems;
import net.kogasachan.kogasa_addiction.potion.ModPotions;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.common.brewing.IBrewingRecipe;

/**
 * 酿造台配方：神龟药水（普通/延长/强化） + 天子锭 → 对应的桃子汽水。
 * <p>
 * 普通、喷溅、滞留三种药水瓶都会原样保留，之后照常转成滞留药水来制作药水箭、
 * 给文文弓弩装填弹药。桃子汽水也能像原版药水一样用红石/萤石粉延长或强化。
 */
public class PeachSodaBrewingRecipe implements IBrewingRecipe {

    @Override
    public boolean isInput(ItemStack input) {
        if (!isPotionContainer(input)) return false;
        Potion potion = PotionUtils.getPotion(input);
        return potion == Potions.TURTLE_MASTER
                || potion == Potions.LONG_TURTLE_MASTER
                || potion == Potions.STRONG_TURTLE_MASTER
                || potion == ModPotions.PEACH_SODA.get()
                || potion == ModPotions.LONG_PEACH_SODA.get()
                || potion == ModPotions.STRONG_PEACH_SODA.get();
    }

    @Override
    public boolean isIngredient(ItemStack ingredient) {
        return ingredient.is(ModItems.TENSHI_INGOT.get())
                || ingredient.is(Items.REDSTONE)
                || ingredient.is(Items.GLOWSTONE_DUST);
    }

    @Override
    public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
        if (input.isEmpty() || input.getCount() != 1 || ingredient.isEmpty() || !isPotionContainer(input)) {
            return ItemStack.EMPTY;
        }

        Potion from = PotionUtils.getPotion(input);
        Potion to = getResult(from, ingredient);
        if (to == null || to == from) return ItemStack.EMPTY;

        ItemStack output = input.copy();
        output.setCount(1);
        PotionUtils.setPotion(output, to);
        return output;
    }

    private static Potion getResult(Potion from, ItemStack ingredient) {
        if (ingredient.is(ModItems.TENSHI_INGOT.get())) {
            if (from == Potions.TURTLE_MASTER) return ModPotions.PEACH_SODA.get();
            if (from == Potions.LONG_TURTLE_MASTER) return ModPotions.LONG_PEACH_SODA.get();
            if (from == Potions.STRONG_TURTLE_MASTER) return ModPotions.STRONG_PEACH_SODA.get();
            return null;
        }
        if (ingredient.is(Items.REDSTONE)) {
            return from == ModPotions.PEACH_SODA.get() ? ModPotions.LONG_PEACH_SODA.get() : null;
        }
        if (ingredient.is(Items.GLOWSTONE_DUST)) {
            return from == ModPotions.PEACH_SODA.get() ? ModPotions.STRONG_PEACH_SODA.get() : null;
        }
        return null;
    }

    private static boolean isPotionContainer(ItemStack stack) {
        return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION);
    }
}
