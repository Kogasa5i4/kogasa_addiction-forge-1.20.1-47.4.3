package net.kogasachan.kogasa_addiction.util;

import net.kogasachan.kogasa_addiction.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

import java.util.Optional;

/**
 * 高炉类方块燃烧时的小伞锭产出逻辑。
 * <p>
 * 高炉与疾速熔炉共用同一套六面容器插入、附近掉落与向上搜索规则，
 * 两者仅在调用方传入的单刻触发概率上不同。
 */
public final class KogasaIngotProduction {

    private KogasaIngotProduction() {
    }

    /**
     * 按给定概率尝试产出一个小伞锭，优先完整插入相邻容器，其次寻找空气/可穿过位置掉落。
     */
    public static void tryProduce(Level level, BlockPos pos, BlockState state, float chance) {
        if (level.isClientSide || chance <= 0.0F) return;
        if (level.random.nextFloat() >= chance) return;

        ItemStack drop = new ItemStack(ModItems.KOGASA_INGOT.get());

        Direction facing = state.getValue(AbstractFurnaceBlock.FACING);
        Direction[] faces = {
                facing,                       // 前
                facing.getClockWise(),        // 左
                facing.getCounterClockWise(), // 右
                facing.getOpposite(),         // 后
                Direction.UP,                 // 上
                Direction.DOWN                // 下
        };

        // 1. 插入六个面的容器
        for (Direction dir : faces) {
            BlockPos targetPos = pos.relative(dir);
            BlockEntity be = level.getBlockEntity(targetPos);
            if (be == null) continue;

            Optional<IItemHandler> resolved = be.getCapability(
                    ForgeCapabilities.ITEM_HANDLER,
                    dir.getOpposite()
            ).resolve();

            if (resolved.isEmpty()) continue;
            if (insertFully(resolved.get(), drop)) return;
        }

        // 2. 六个面有空气/流体 → 掉落
        for (Direction dir : faces) {
            BlockPos targetPos = pos.relative(dir);
            if (canPlaceItemAt(level, targetPos)) {
                spawnItem(level, targetPos, drop);
                return;
            }
        }

        // 3. 上方搜索空气
        BlockPos searchPos = pos.above();
        for (int i = 0; i < ModConfigCache.kogasaIngotSearchHeight; i++) {
            if (canPlaceItemAt(level, searchPos)) {
                spawnItem(level, searchPos, drop);
                return;
            }
            searchPos = searchPos.above();
        }

        // 4. 上表面中心
        spawnItem(level, pos.above(), drop);
    }

    /**
     * 尝试完全插入容器，返回是否成功。
     */
    private static boolean insertFully(IItemHandler handler, ItemStack stack) {
        ItemStack remaining = stack.copy();
        for (int i = 0; i < handler.getSlots() && !remaining.isEmpty(); i++) {
            remaining = handler.insertItem(i, remaining, false);
        }
        return remaining.isEmpty();
    }

    /**
     * 该位置能否放置掉落物。
     */
    private static boolean canPlaceItemAt(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) return true;
        if (!state.getFluidState().isEmpty()) return true;
        // 非实心方块（草、火把等）
        return state.getCollisionShape(level, pos).isEmpty();
    }

    /**
     * 在指定位置生成掉落物。
     */
    private static void spawnItem(Level level, BlockPos pos, ItemStack stack) {
        ItemEntity itemEntity = new ItemEntity(
                level,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                stack
        );
        itemEntity.setDefaultPickUpDelay();
        level.addFreshEntity(itemEntity);
    }
}
