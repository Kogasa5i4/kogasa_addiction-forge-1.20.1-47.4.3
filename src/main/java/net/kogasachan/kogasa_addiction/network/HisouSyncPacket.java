package net.kogasachan.kogasa_addiction.network;

import net.kogasachan.kogasa_addiction.event.client.HisouClientData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** 服务端 → 客户端：气质、绯想天与 HUD 可见性。 */
public class HisouSyncPacket {

    private final boolean visible;
    private final int temperament;
    private final int max;
    private final int awakeningTicks;
    private final int cooldownTicks;

    public HisouSyncPacket(boolean visible, int temperament, int max,
                           int awakeningTicks, int cooldownTicks) {
        this.visible = visible;
        this.temperament = temperament;
        this.max = max;
        this.awakeningTicks = awakeningTicks;
        this.cooldownTicks = cooldownTicks;
    }

    public HisouSyncPacket(FriendlyByteBuf buf) {
        this.visible = buf.readBoolean();
        this.temperament = buf.readVarInt();
        this.max = buf.readVarInt();
        this.awakeningTicks = buf.readVarInt();
        this.cooldownTicks = buf.readVarInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(visible);
        buf.writeVarInt(temperament);
        buf.writeVarInt(max);
        buf.writeVarInt(awakeningTicks);
        buf.writeVarInt(cooldownTicks);
    }

    public static void handle(HisouSyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> HisouClientData.accept(msg.visible, msg.temperament, msg.max,
                        msg.awakeningTicks, msg.cooldownTicks)));
        ctx.get().setPacketHandled(true);
    }
}
