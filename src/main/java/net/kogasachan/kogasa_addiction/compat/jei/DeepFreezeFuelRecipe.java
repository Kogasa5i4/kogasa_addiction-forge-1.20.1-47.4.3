package net.kogasachan.kogasa_addiction.compat.jei;

import net.minecraft.world.item.ItemStack;

/** 深寒冻炉的 JEI 燃料信息：燃料物品与其燃烧时间（tick）。 */
public record DeepFreezeFuelRecipe(ItemStack fuel, int burnTime) {
}
