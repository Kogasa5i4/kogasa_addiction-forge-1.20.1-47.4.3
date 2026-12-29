package net.kogasachan.kogasa_addiction.block.entity;

import net.kogasachan.kogasa_addiction.menu.RapidFurnaceMenu;
import net.kogasachan.kogasa_addiction.recipe.KogasaCookingRecipes;
import net.kogasachan.kogasa_addiction.util.KogasaIngotProduction;
import net.kogasachan.kogasa_addiction.util.ModConfigCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 疾速熔炉：按四类烹饪配方中最快的一种工作，烹饪进度为原配方耗时的 1/4。
 * 燃料方面传入基础熔炉的燃烧时间，再除以 8（即高炉燃料消耗速度的 4 倍）。
 */
public class RapidFurnaceBlockEntity extends AbstractFurnaceBlockEntity {

    public RapidFurnaceBlockEntity(BlockPos pos, BlockState state) {
        // 燃料计时/燃料槽规则与高炉同一套，再在 getBurnDuration 里按高炉基准加速。
        super(ModBlockEntities.RAPID_FURNACE.get(), pos, state, RecipeType.BLASTING);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.kogasa_addiction.rapid_furnace");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new RapidFurnaceMenu(id, inventory, this, this.dataAccess);
    }

    @Override
    protected int getBurnDuration(ItemStack fuel) {
        // super 以普通熔炉为基准；高炉为 /2，本熔炉相对高炉再快 4 倍 → /8。
        return super.getBurnDuration(fuel) / 8;
    }

    private boolean isLitNow() {
        return this.dataAccess.get(0) > 0;
    }

    /** 使用当前输入能在四类烹饪配方中找到的最快结果。 */
    private KogasaCookingRecipes.RapidMatch findMatch(Level level) {
        return KogasaCookingRecipes.findFastest(level, this.items.get(0)).orElse(null);
    }

    private boolean canBurn(Level level, KogasaCookingRecipes.RapidMatch match) {
        if (match == null || this.items.get(0).isEmpty()) return false;

        ItemStack result = match.recipe().assemble(this, level.registryAccess());
        if (result.isEmpty()) return false;

        ItemStack output = this.items.get(2);
        int maxStackSize = this.getMaxStackSize();
        if (output.isEmpty()) return true;
        if (!ItemStack.isSameItem(output, result)) return false;

        int total = output.getCount() + result.getCount();
        return total <= maxStackSize && total <= output.getMaxStackSize()
                || total <= result.getMaxStackSize();
    }

    private boolean burn(Level level, KogasaCookingRecipes.RapidMatch match) {
        if (!this.canBurn(level, match)) return false;

        ItemStack result = match.recipe().assemble(this, level.registryAccess());
        ItemStack input = this.items.get(0);
        ItemStack output = this.items.get(2);
        if (output.isEmpty()) {
            this.items.set(2, result.copy());
        } else if (output.is(result.getItem())) {
            output.grow(result.getCount());
        }

        // 与熔炉一致：湿海绵配空桶烧干时，空桶会换成水桶。
        if (input.is(net.minecraft.world.level.block.Blocks.WET_SPONGE.asItem())
                && !this.items.get(1).isEmpty()
                && this.items.get(1).is(Items.BUCKET)) {
            this.items.set(1, new ItemStack(Items.WATER_BUCKET));
        }

        input.shrink(1);
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RapidFurnaceBlockEntity furnace) {
        // 与高炉共用的概率产出规则，本炉的触发概率为高炉的两倍。
        if (!level.isClientSide && furnace.isLitNow()) {
            KogasaIngotProduction.tryProduce(level, pos, state,
                    Math.min(1.0F, ModConfigCache.kogasaIngotChance * 2.0F));
        }

        boolean wasLit = furnace.isLitNow();
        boolean changed = false;

        if (wasLit) {
            furnace.dataAccess.set(0, furnace.dataAccess.get(0) - 1);
        }

        ItemStack fuel = furnace.items.get(1);
        boolean hasInput = !furnace.items.get(0).isEmpty();
        boolean hasFuel = !fuel.isEmpty();
        KogasaCookingRecipes.RapidMatch match = hasInput ? furnace.findMatch(level) : null;

        if (furnace.isLitNow() || hasFuel && hasInput) {
            if (!furnace.isLitNow() && furnace.canBurn(level, match)) {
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

            if (furnace.isLitNow() && furnace.canBurn(level, match)) {
                int total = match.cookingTime();
                furnace.dataAccess.set(3, total);
                int progress = furnace.dataAccess.get(2) + 1;
                if (progress >= total) {
                    furnace.dataAccess.set(2, 0);
                    if (furnace.burn(level, match)) {
                        furnace.setRecipeUsed(match.recipe());
                    }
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
