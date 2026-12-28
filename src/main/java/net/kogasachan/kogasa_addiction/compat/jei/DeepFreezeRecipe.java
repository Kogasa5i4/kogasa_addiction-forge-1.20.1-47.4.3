package net.kogasachan.kogasa_addiction.compat.jei;

import net.minecraft.world.item.ItemStack;

import java.util.List;

/** 深寒冻炉的 JEI 逆向配方：熟物（烹饪产物）→ 全部可还原的未烹饪原料（同一槽位循环显示）。 */
public record DeepFreezeRecipe(ItemStack cooked, List<ItemStack> uncooked) {
}
