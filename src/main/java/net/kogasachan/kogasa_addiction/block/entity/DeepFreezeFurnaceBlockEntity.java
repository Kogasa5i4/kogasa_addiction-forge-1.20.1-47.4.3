package net.kogasachan.kogasa_addiction.block.entity;

import net.kogasachan.kogasa_addiction.menu.DeepFreezeFurnaceMenu;
import net.kogasachan.kogasa_addiction.recipe.DeepFreezeFuels;
import net.kogasachan.kogasa_addiction.recipe.DeepFreezeRecipeSelection;
import net.kogasachan.kogasa_addiction.recipe.KogasaCookingRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 深寒冻炉：把烹饪成品还原为未烹饪的原料，只接受冰雪类燃料。
 * 逆炼不登记配方使用记录，因此不会产生经验。
 */
public class DeepFreezeFurnaceBlockEntity extends AbstractFurnaceBlockEntity {

    public DeepFreezeFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DEEP_FREEZE_FURNACE.get(), pos, state, RecipeType.SMELTING);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.kogasa_addiction.deep_freeze_furnace");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new DeepFreezeFurnaceMenu(id, inventory, this, this.dataAccess);
    }

    @Override
    protected int getBurnDuration(ItemStack fuel) {
        return DeepFreezeFuels.getBurnTime(fuel);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == 1) {
            return DeepFreezeFuels.isFuel(stack);
        }
        return super.canPlaceItem(slot, stack);
    }

    private boolean isLitNow() {
        return this.dataAccess.get(0) > 0;
    }

    private KogasaCookingRecipes.ReverseMatch findMatch(Level level) {
        return DeepFreezeRecipeSelection.select(this, level, this.items.get(0)).orElse(null);
    }

    private boolean canBurn(KogasaCookingRecipes.ReverseMatch match) {
        if (match == null || this.items.get(0).isEmpty()) return false;

        ItemStack result = match.uncooked();
        if (result.isEmpty()) return false;

        ItemStack output = this.items.get(2);
        int maxStackSize = this.getMaxStackSize();
        if (output.isEmpty()) return true;
        if (!ItemStack.isSameItem(output, result)) return false;

        int total = output.getCount() + result.getCount();
        return total <= maxStackSize && total <= output.getMaxStackSize()
                || total <= result.getMaxStackSize();
    }

    private boolean burn(KogasaCookingRecipes.ReverseMatch match) {
        if (!this.canBurn(match)) return false;

        ItemStack input = this.items.get(0);
        ItemStack output = this.items.get(2);
        ItemStack result = match.uncooked().copy();
        if (output.isEmpty()) {
            this.items.set(2, result);
        } else if (output.is(result.getItem())) {
            output.grow(result.getCount());
        }
        input.shrink(1);
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DeepFreezeFurnaceBlockEntity furnace) {
        boolean wasLit = furnace.isLitNow();
        boolean changed = false;

        if (wasLit) {
            furnace.dataAccess.set(0, furnace.dataAccess.get(0) - 1);
        }

        ItemStack fuel = furnace.items.get(1);
        boolean hasInput = !furnace.items.get(0).isEmpty();
        boolean hasFuel = !fuel.isEmpty();
        // 每次服务端 tick 都经过选择器：输入清空时它也会同步清空多态合成的候选列表。
        KogasaCookingRecipes.ReverseMatch match = furnace.findMatch(level);

        if (furnace.isLitNow() || hasFuel && hasInput) {
            if (!furnace.isLitNow() && furnace.canBurn(match)) {
                int burnTime = furnace.getBurnDuration(fuel);
                furnace.dataAccess.set(0, burnTime);
                furnace.dataAccess.set(1, burnTime);
                if (furnace.isLitNow()) {
                    changed = true;
                    if (fuel.hasCraftingRemainingItem()) {
                        furnace.items.set(1, fuel.getCraftingRemainingItem());
                    } else if (hasFuel) {
                        fuel.shrink(1);
                        if (fuel.isEmpty()) {
                            furnace.items.set(1, fuel.getCraftingRemainingItem());
                        }
                    }
                }
            }

            if (furnace.isLitNow() && furnace.canBurn(match)) {
                int total = match.cookingTime();
                furnace.dataAccess.set(3, total);
                int progress = furnace.dataAccess.get(2) + 1;
                if (progress >= total) {
                    furnace.dataAccess.set(2, 0);
                    furnace.burn(match);
                    changed = true;
                } else {
                    furnace.dataAccess.set(2, progress);
                }
            } else {
                furnace.dataAccess.set(2, 0);
            }
        } else if (!furnace.isLitNow() && furnace.dataAccess.get(2) > 0) {
            furnace.dataAccess.set(2, Mth.clamp(furnace.dataAccess.get(2) - 2, 0, furnace.dataAccess.get(3)));
        }

        boolean lit = furnace.isLitNow();
        if (wasLit != lit) {
            changed = true;
            state = state.setValue(AbstractFurnaceBlock.LIT, lit);
            level.setBlock(pos, state, 3);
        }

        if (changed) {
            setChanged(level, pos, state);
        }
    }
}
