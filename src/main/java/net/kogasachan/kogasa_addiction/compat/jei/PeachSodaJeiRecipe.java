package net.kogasachan.kogasa_addiction.compat.jei;

import net.minecraft.world.item.ItemStack;

/**
 * 桃子汽水的 JEI 展示配方：一种神龟药水变体 + 天子锭 → 保留同种药水 NBT 的桃子汽水。
 */
public record PeachSodaJeiRecipe(ItemStack potion, ItemStack output) {
}
