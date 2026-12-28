package net.kogasachan.kogasa_addiction.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.NonNullList;

/**
 * 工匠铁砧的持久输入栏：普通铁砧关闭界面时会把两格输入丢回玩家，
 * 工匠铁砧则把这两格保存在方块实体里，重新打开时原样放回。
 */
public class ArtisanAnvilBlockEntity extends BlockEntity implements Container {

    private final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);

    public ArtisanAnvilBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARTISAN_ANVIL.get(), pos, state);
    }

    @Override
    public int getContainerSize() {
        return 2;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(this.items, slot, amount);
        if (!result.isEmpty()) this.setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void setChanged() {
        super.setChanged();
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < this.items.size(); i++) {
            this.items.set(i, ItemStack.EMPTY);
        }
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, this.items);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        for (int i = 0; i < this.items.size(); i++) {
            this.items.set(i, ItemStack.EMPTY);
        }
        ContainerHelper.loadAllItems(tag, this.items);
    }

    /** 判断菜单绑定的是否是工匠铁砧方块实体。 */
    public static boolean isArtisanAnvil(ContainerLevelAccess access) {
        return access.evaluate((level, pos) -> level.getBlockEntity(pos) instanceof ArtisanAnvilBlockEntity).orElse(false);
    }

    /** 把铁砧菜单的输入格写回方块实体；只有服务端才需要真正落盘。 */
    public static void saveInputs(ContainerLevelAccess access, Container inputSlots) {
        access.execute((level, pos) -> {
            if (level.isClientSide) return;
            if (level.getBlockEntity(pos) instanceof ArtisanAnvilBlockEntity anvil) {
                for (int i = 0; i < 2; i++) {
                    anvil.items.set(i, inputSlots.getItem(i).copy());
                }
                anvil.setChanged();
            }
        });
    }
}
