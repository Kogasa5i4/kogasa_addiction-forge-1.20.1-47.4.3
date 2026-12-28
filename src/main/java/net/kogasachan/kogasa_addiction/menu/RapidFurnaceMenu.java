package net.kogasachan.kogasa_addiction.menu;

import net.kogasachan.kogasa_addiction.recipe.KogasaCookingRecipes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * 疾速熔炉的菜单：沿用原版 AbstractFurnaceMenu 的布局与交互，
 * 只把配方预览改成自定义的四类烹饪配方查找。
 */
public class RapidFurnaceMenu extends AbstractFurnaceMenu {

    public RapidFurnaceMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(3), new SimpleContainerData(4));
    }

    public RapidFurnaceMenu(int id, Inventory inventory, Container container, ContainerData data) {
        super(requireMenuType(), RecipeType.BLASTING, RecipeBookType.FURNACE, id, inventory, container, data);
    }

    private static MenuType<?> requireMenuType() {
        return ModMenus.RAPID_FURNACE.get();
    }

    @Override
    protected boolean canSmelt(ItemStack stack) {
        return KogasaCookingRecipes.findFastest(this.level, stack).isPresent();
    }
}
