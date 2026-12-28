package net.kogasachan.kogasa_addiction.util;

import net.kogasachan.kogasa_addiction.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 每个维度独立保存正在生效的时间胶囊，并为目标方块补充额外的随机刻。
 *
 * <p>原版随机刻会在每个 section（4096 个方块）中每个 tick 选
 * {@code randomTickSpeed} 个位置调用 {@code randomTick}，因此单个方块的期望
 * 概率是 {@code randomTickSpeed / 4096}。这里以相同的概率分布补抽额外次数，
 * 使目标方块的平均随机刻频率变为原来的 {@code multiplier} 倍，而不是让它在
 * 每个 tick 都无条件执行 randomTick。</p>
 */
public class TimeCapsuleSavedData extends SavedData {

    private static final String DATA_NAME = "kogasa_addiction_time_capsules";
    private static final int SECTION_VOLUME = 4096;

    /** 方块坐标 → 效果结束的游戏时间（当前维度自己的 gameTime）。 */
    private final Map<BlockPos, Long> active = new HashMap<>();

    public static TimeCapsuleSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                TimeCapsuleSavedData::load, TimeCapsuleSavedData::new, DATA_NAME);
    }

    private static TimeCapsuleSavedData load(CompoundTag tag) {
        TimeCapsuleSavedData data = new TimeCapsuleSavedData();
        ListTag list = tag.getList("Active", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            BlockPos pos = new BlockPos(entry.getInt("X"), entry.getInt("Y"), entry.getInt("Z"));
            data.active.put(pos, entry.getLong("ExpiresAt"));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<BlockPos, Long> entry : active.entrySet()) {
            CompoundTag saved = new CompoundTag();
            saved.putInt("X", entry.getKey().getX());
            saved.putInt("Y", entry.getKey().getY());
            saved.putInt("Z", entry.getKey().getZ());
            saved.putLong("ExpiresAt", entry.getValue());
            list.add(saved);
        }
        tag.put("Active", list);
        return tag;
    }

    /**
     * 激活或续期一个时间胶囊，返回新的到期时间。
     */
    public long activate(BlockPos pos, long gameTime, long durationTicks) {
        BlockPos key = pos.immutable();
        long expiresAt = Math.max(gameTime, active.getOrDefault(key, 0L)) + Math.max(1L, durationTicks);
        active.put(key, expiresAt);
        setDirty(true);
        return expiresAt;
    }

    public static void tick(ServerLevel level) {
        TimeCapsuleSavedData data = get(level);
        if (data.active.isEmpty()) return;

        long now = level.getGameTime();
        int randomTickSpeed = level.getGameRules().getInt(GameRules.RULE_RANDOMTICKING);
        double multiplier = Config.TIME_CAPSULE_RANDOM_TICK_MULTIPLIER.get();

        // 先取快照，避免在 randomTick 回调期间修改 active 时打断本轮遍历。
        List<BlockPos> positions = new ArrayList<>(data.active.keySet());
        boolean changed = false;
        for (BlockPos pos : positions) {
            Long expiresAt = data.active.get(pos);
            if (expiresAt == null) continue;

            if (expiresAt <= now) {
                data.active.remove(pos);
                changed = true;
                continue;
            }
            if (randomTickSpeed <= 0 || multiplier <= 1.0D || !level.hasChunkAt(pos)) continue;

            BlockState state = level.getBlockState(pos);
            if (!state.isRandomlyTicking()) continue;

            double extraTicks = (multiplier - 1.0D) * randomTickSpeed / SECTION_VOLUME;
            int calls = (int) Math.floor(extraTicks);
            if (level.random.nextDouble() < extraTicks - calls) {
                calls++;
            }
            for (int i = 0; i < calls; i++) {
                state = level.getBlockState(pos);
                if (!state.isRandomlyTicking()) break;
                state.randomTick(level, pos, level.random);
            }
        }
        if (changed) data.setDirty(true);
    }
}
