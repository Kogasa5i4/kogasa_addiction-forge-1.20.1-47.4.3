package net.kogasachan.kogasa_addiction.block;

import net.kogasachan.kogasa_addiction.block.entity.ArtisanAnvilBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/**
 * 工匠铁砧：使用原版铁砧界面与合成逻辑，但不进入可损坏的铁砧方块标签，
 * 输入栏则持久保存在方块实体里（关闭界面不会丢回玩家）。
 */
public class ArtisanAnvilBlock extends AnvilBlock implements EntityBlock {
    private static final Component CONTAINER_TITLE = Component.translatable("block.kogasa_addiction.artisan_anvil");

    public ArtisanAnvilBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ArtisanAnvilBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider((id, inventory, player) -> {
            AnvilMenu menu = new AnvilMenu(id, inventory, ContainerLevelAccess.create(level, pos));
            if (level.getBlockEntity(pos) instanceof ArtisanAnvilBlockEntity anvil) {
                // 先把两格都复制出来：Slot#set 会触发 createResult，而 createResult 会把当前
                // 菜单输入同步回方块实体。若边读边写，第一格触发同步时会把尚未读取的第二格清空。
                ItemStack first = anvil.getItem(0).copy();
                ItemStack second = anvil.getItem(1).copy();
                menu.getSlot(0).set(first);
                menu.getSlot(1).set(second);
                menu.createResult();
            }
            return menu;
        }, CONTAINER_TITLE);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof ArtisanAnvilBlockEntity anvil) {
                Containers.dropContents(level, pos, anvil);
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}
