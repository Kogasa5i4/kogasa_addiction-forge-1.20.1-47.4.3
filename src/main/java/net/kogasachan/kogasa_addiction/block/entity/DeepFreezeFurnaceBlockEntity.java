package net.kogasachan.kogasa_addiction.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 临时熔炉式 BlockEntity：本轮只提供原版熔炉 UI 作为占位，
 * 后续再替换为逆向熔炼与冰雪消耗实现。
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
        return new FurnaceMenu(id, inventory, this, this.dataAccess);
    }
}
