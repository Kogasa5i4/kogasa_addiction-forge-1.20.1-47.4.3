package net.kogasachan.kogasa_addiction.compat.jei;

import net.minecraft.world.item.ItemStack;

/** 深寒冻炉的 JEI 逆向配方：熟物（烹饪产物）→ 未烹饪原料。 */
public record DeepFreezeRecipe(ItemStack cooked, ItemStack uncooked) {
}
