package net.kogasachan.kogasa_addiction.block;

import net.kogasachan.kogasa_addiction.block.entity.DeepFreezeFurnaceBlockEntity;
import net.kogasachan.kogasa_addiction.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/**
 * 深寒冻炉：使用冰雪类燃料，把熔炉、高炉、烟熏炉与营火烹饪出的物品逆向还原为原料。
 */
public class DeepFreezeFurnaceBlock extends FurnaceBlock {
    public DeepFreezeFurnaceBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DeepFreezeFurnaceBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return createTickerHelper(type, ModBlockEntities.DEEP_FREEZE_FURNACE.get(), DeepFreezeFurnaceBlockEntity::serverTick);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;

        double x = pos.getX() + 0.5D;
        double y = pos.getY();
        double z = pos.getZ() + 0.5D;

        if (random.nextDouble() < 0.1D) {
            level.playLocalSound(x, y, z, SoundEvents.FURNACE_FIRE_CRACKLE,
                    SoundSource.BLOCKS, 1.0F, 1.0F, false);
        }

        Direction direction = state.getValue(FACING);
        Direction.Axis axis = direction.getAxis();
        double offsetA = random.nextDouble() * 0.6D - 0.3D;
        double height = random.nextDouble() * 6.0D / 16.0D;
        double offsetB = random.nextDouble() * 0.6D - 0.3D;
        double dx = axis == Direction.Axis.X ? direction.getStepX() * 0.52D : offsetA;
        double dz = axis == Direction.Axis.Z ? direction.getStepZ() * 0.52D : offsetB;
        double px = x + dx;
        double py = y + height;
        double pz = z + dz;

        // 冷气从炉口向外飘散：主粒子是雪晶，搭配少量云雾和雪球碎屑。
        level.addParticle(ParticleTypes.SNOWFLAKE, px, py, pz, 0.0D, 0.0D, 0.0D);
        level.addParticle(ParticleTypes.SNOWFLAKE, px + offsetA * 0.5D, py + 0.1D, pz + offsetB * 0.5D,
                0.0D, -0.01D, 0.0D);
        if (random.nextFloat() < 0.35F) {
            level.addParticle(ParticleTypes.CLOUD, px, py + 0.1D, pz, 0.0D, 0.01D, 0.0D);
        }
        if (random.nextFloat() < 0.12F) {
            level.addParticle(ParticleTypes.ITEM_SNOWBALL, px, py, pz, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected void openContainer(Level level, BlockPos pos, Player player) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof DeepFreezeFurnaceBlockEntity furnace) {
            player.openMenu(furnace);
            player.awardStat(Stats.INTERACT_WITH_FURNACE);
        }
    }
}
