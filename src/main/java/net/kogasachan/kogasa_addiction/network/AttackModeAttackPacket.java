package net.kogasachan.kogasa_addiction.network;

import net.kogasachan.kogasa_addiction.util.KogasaAttackMode;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 客户端 → 服务端：攻击模式下对一个生物发起左键攻击。
 * <p>
 * 不能直接走原版交互包：原版服务端校验固定用实体触及距离 + 3，
 * 而攻击模式允许按照工具的方块触及距离选目标，因此由服务端在这里按同一套距离复核。
 */
public class AttackModeAttackPacket {

    private final int entityId;

    public AttackModeAttackPacket(int entityId) {
        this.entityId = entityId;
    }

    public AttackModeAttackPacket(FriendlyByteBuf buf) {
        this.entityId = buf.readVarInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
    }

    public static void handle(AttackModeAttackPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null || player.isSpectator() || !KogasaAttackMode.isAttackMode(player)) {
                return;
            }
            ServerLevel level = player.serverLevel();
            Entity entity = level.getEntity(msg.entityId);
            if (!(entity instanceof LivingEntity target) || target == player
                    || !target.isAlive() || target.isSpectator()) {
                return;
            }
            if (!level.getWorldBorder().isWithinBounds(target.blockPosition())) {
                return;
            }
            // 与客户端选目标时使用同一基准：取方块触及与实体触及中的较大值。
            // 额外 3 格与原版 ServerGamePacketListenerImpl#handleInteract 的容差一致。
            double reach = Math.max(player.getBlockReach(), player.getEntityReach()) + 3.0D;
            if (target.getBoundingBox().distanceToSqr(player.getEyePosition()) > reach * reach) {
                return;
            }
            player.resetLastActionTime();
            player.attack(target);
            player.resetAttackStrengthTicker();
        });
        ctx.setPacketHandled(true);
    }
}
