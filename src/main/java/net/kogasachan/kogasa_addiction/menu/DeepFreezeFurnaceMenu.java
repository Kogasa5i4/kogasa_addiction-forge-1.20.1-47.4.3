package net.kogasachan.kogasa_addiction.menu;

import net.kogasachan.kogasa_addiction.recipe.DeepFreezeFuels;
import net.kogasachan.kogasa_addiction.recipe.KogasaCookingRecipes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.FurnaceFuelSlot;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * 深寒冻炉的菜单：交互与槽位沿用 AbstractFurnaceMenu 的原版布局，
 * 只把燃料槽换成仅接受五种冰雪燃料的版本（原版燃料槽还会接受空桶）。
 */
public class DeepFreezeFurnaceMenu extends AbstractFurnaceMenu {

    public DeepFreezeFurnaceMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(3), new SimpleContainerData(4));
    }

    public DeepFreezeFurnaceMenu(int id, Inventory inventory, Container container, ContainerData data) {
        super(requireMenuType(), RecipeType.SMELTING, RecipeBookType.FURNACE, id, inventory, container, data);

        // 原版构造器的坐标与未翻转的界面贴图一致；重建槽位只是为了换掉燃料槽。
        this.slots.clear();
        this.addSlot(new Slot(container, 0, 56, 17));
        this.addSlot(new DeepFreezeFuelSlot(this, container, 1, 56, 53));
        this.addSlot(new FurnaceResultSlot(inventory.player, container, 2, 116, 35));

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }
    }

    private static MenuType<?> requireMenuType() {
        return ModMenus.DEEP_FREEZE_FURNACE.get();
    }

    @Override
    protected boolean canSmelt(ItemStack stack) {
        return KogasaCookingRecipes.findReverse(this.level, stack).isPresent();
    }

    @Override
    protected boolean isFuel(ItemStack stack) {
        return DeepFreezeFuels.isFuel(stack);
    }

    /** 只允许五种冰雪燃料，不接受原版燃料槽的空桶特例。 */
    private static final class DeepFreezeFuelSlot extends FurnaceFuelSlot {
        private DeepFreezeFuelSlot(DeepFreezeFurnaceMenu menu, Container container, int slot, int x, int y) {
            super(menu, container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return DeepFreezeFuels.isFuel(stack);
        }
    }
}
