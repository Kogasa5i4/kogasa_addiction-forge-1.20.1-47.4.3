package net.kogasachan.kogasa_addiction.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * 玩家的“挖掘 / 攻击模式”开关。
 * <p>
 * 状态存进玩家持久化 NBT，随玩家一起保存；客户端由 {@code AttackModeSyncPacket} 同步一份只读副本。
 * 默认未设置，即挖掘模式。
 */
public final class KogasaAttackMode {

    public static final String TAG = "KogasaAttackMode";

    private KogasaAttackMode() {
    }

    public static boolean isAttackMode(Player player) {
        return player != null && player.getPersistentData().getBoolean(TAG);
    }

    public static void setAttackMode(Player player, boolean attackMode) {
        if (player == null) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        if (attackMode) {
            data.putBoolean(TAG, true);
        } else {
            data.remove(TAG);
        }
    }
}
