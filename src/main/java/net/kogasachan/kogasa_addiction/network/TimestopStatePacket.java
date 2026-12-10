package net.kogasachan.kogasa_addiction.network;

import net.kogasachan.kogasa_addiction.client.ClientTimestopState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 服务端 → 客户端：同步所有正在进行的时停会话。
 *
 * <p>旧版只发一个"你自己的时停是否生效"布尔值，客户端因此只能冻结本地玩家附近、
 * 且只认自己发动的时停；现在带上每个会话的维度、拥有者坐标与半径平方，
 * 客户端就能按任意玩家的时停半径冻结实体（多人游戏里别人发动时停时视觉也一致）。
 */
public class TimestopStatePacket {

    /**
     * 一个时停会话：拥有者所在维度与坐标，以及作用半径的平方。
     */
    public record Session(ResourceLocation dimension, double x, double y, double z, double radiusSq) {
    }

    private final boolean selfFrozen;
    private final List<Session> sessions;

    public TimestopStatePacket(boolean selfFrozen, List<Session> sessions) {
        this.selfFrozen = selfFrozen;
        this.sessions = List.copyOf(sessions);
    }

    public TimestopStatePacket(FriendlyByteBuf buf) {
        this.selfFrozen = buf.readBoolean();
        int count = buf.readVarInt();
        List<Session> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            list.add(new Session(buf.readResourceLocation(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble()));
        }
        this.sessions = List.copyOf(list);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(this.selfFrozen);
        buf.writeVarInt(this.sessions.size());
        for (Session session : this.sessions) {
            buf.writeResourceLocation(session.dimension());
            buf.writeDouble(session.x());
            buf.writeDouble(session.y());
            buf.writeDouble(session.z());
            buf.writeDouble(session.radiusSq());
        }
    }

    public static void handle(TimestopStatePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientTimestopState.accept(msg.selfFrozen, msg.sessions)));
        ctx.get().setPacketHandled(true);
    }
}
