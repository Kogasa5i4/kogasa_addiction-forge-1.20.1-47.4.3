package net.kogasachan.kogasa_addiction.network;

import net.kogasachan.kogasa_addiction.event.client.AttackModeClientData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** 服务端 → 客户端：同步玩家当前的攻击模式状态。 */
public class AttackModeSyncPacket {

    private final boolean attackMode;

    public AttackModeSyncPacket(boolean attackMode) {
        this.attackMode = attackMode;
    }

    public AttackModeSyncPacket(FriendlyByteBuf buf) {
        this.attackMode = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(attackMode);
    }

    public static void handle(AttackModeSyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> AttackModeClientData.accept(msg.attackMode)));
        ctx.get().setPacketHandled(true);
    }
}
