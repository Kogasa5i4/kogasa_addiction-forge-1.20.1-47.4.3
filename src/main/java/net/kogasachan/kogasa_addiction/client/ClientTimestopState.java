package net.kogasachan.kogasa_addiction.client;

import net.kogasachan.kogasa_addiction.network.TimestopStatePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

import java.util.List;

/**
 * 客户端保存的时停状态，由 {@link TimestopStatePacket} 更新。
 *
 * <p>{@link #isFrozen()} 只表示"本地玩家自己发动的时停"（用于 tooltip）；
 * 视觉冻结则走 {@link #shouldFreeze(Entity)}，按所有会话的维度与半径判断。
 */
public final class ClientTimestopState {

    private static volatile boolean frozen;
    private static volatile List<TimestopStatePacket.Session> sessions = List.of();

    private ClientTimestopState() {
    }

    public static boolean isFrozen() {
        return frozen;
    }

    public static void accept(boolean selfFrozen, List<TimestopStatePacket.Session> activeSessions) {
        frozen = selfFrozen;
        sessions = List.copyOf(activeSessions);
    }

    /**
     * 该实体是否处在任意一个时停会话的作用范围内。
     */
    public static boolean shouldFreeze(Entity entity) {
        List<TimestopStatePacket.Session> active = sessions;
        if (active.isEmpty()) {
            return false;
        }
        ResourceLocation dimension = entity.level().dimension().location();
        for (TimestopStatePacket.Session session : active) {
            if (!session.dimension().equals(dimension)) {
                continue;
            }
            if (entity.distanceToSqr(session.x(), session.y(), session.z()) <= session.radiusSq()) {
                return true;
            }
        }
        return false;
    }
}
