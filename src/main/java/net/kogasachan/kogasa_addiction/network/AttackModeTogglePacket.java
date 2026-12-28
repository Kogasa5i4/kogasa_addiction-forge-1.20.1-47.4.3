package net.kogasachan.kogasa_addiction.network;

import net.kogasachan.kogasa_addiction.util.KogasaAttackMode;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

/** 客户端 → 服务端：请求切换当前攻击模式。 */
public class AttackModeTogglePacket {

    private final boolean attackMode;

    public AttackModeTogglePacket(boolean attackMode) {
        this.attackMode = attackMode;
    }

    public AttackModeTogglePacket(FriendlyByteBuf buf) {
        this.attackMode = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(attackMode);
    }

    public static void handle(AttackModeTogglePacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) {
                return;
            }
            KogasaAttackMode.setAttackMode(player, msg.attackMode);
            PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player),
                    new AttackModeSyncPacket(msg.attackMode));
        });
        ctx.setPacketHandled(true);
    }
}
