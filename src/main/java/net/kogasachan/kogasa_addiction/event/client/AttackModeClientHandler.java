package net.kogasachan.kogasa_addiction.event.client;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.client.KeyInit;
import net.kogasachan.kogasa_addiction.network.AttackModeAttackPacket;
import net.kogasachan.kogasa_addiction.network.AttackModeTogglePacket;
import net.kogasachan.kogasa_addiction.network.PacketHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 客户端攻击模式的输入处理。
 * <p>
 * 在 {@link TickEvent.ClientTickEvent} 的 START 阶段消费原版也尚未读取的点击，
 * 这样攻击模式下点左键不会再触发 {@code Minecraft#startAttack()} 的“看见方块就开挖”分支；
 * 另外取消 {@code InteractionKeyMappingTriggered}，防止按住左键时原版 {@code continueAttack} 继续拆方块。
 */
@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class AttackModeClientHandler {

    private AttackModeClientHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.screen != null) {
            return;
        }

        while (KeyInit.TOGGLE_ATTACK_MODE_KEY.consumeClick()) {
            boolean attackMode = !AttackModeClientData.isAttackMode();
            AttackModeClientData.accept(attackMode);
            PacketHandler.INSTANCE.sendToServer(new AttackModeTogglePacket(attackMode));
            if (attackMode && mc.gameMode.isDestroying()) {
                mc.gameMode.stopDestroyBlock();
            }
            player.displayClientMessage(Component.translatable(attackMode
                            ? "message.kogasa_addiction.attack_mode.enabled"
                            : "message.kogasa_addiction.attack_mode.disabled")
                    .withStyle(attackMode ? ChatFormatting.RED : ChatFormatting.AQUA), true);
        }

        if (!AttackModeClientData.isAttackMode() || player.isUsingItem()) {
            return;
        }
        while (mc.options.keyAttack.consumeClick()) {
            if (player.isHandsBusy() || !player.getMainHandItem().isItemEnabled(mc.level.enabledFeatures())) {
                continue;
            }
            Entity target = findAttackTarget(mc, player, mc.level);
            if (target != null) {
                PacketHandler.INSTANCE.sendToServer(new AttackModeAttackPacket(target.getId()));
                player.resetAttackStrengthTicker();
            } else {
                ForgeHooks.onEmptyLeftClick(player);
            }
            player.swing(InteractionHand.MAIN_HAND);
        }
    }

    @SubscribeEvent
    public static void onInteractionInput(InputEvent.InteractionKeyMappingTriggered event) {
        if (event.isAttack() && event.getKeyMapping() == Minecraft.getInstance().options.keyAttack
                && AttackModeClientData.isAttackMode()) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        AttackModeClientData.reset();
    }

    /**
     * 在攻击模式下为本地玩家挑选目标。
     * <p>
     * 原版 {@code GameRenderer#pick} 最后会用实体触及距离（默认 3 格）再次过滤，
     * 因此长触及工具在攻击模式下仍然够不到远处生物。这里以两种触及距离的较大值为准，
     * 同时仍会尊重方块遮挡：视线先碰到的方块之后的目标不会被选中。
     */
    private static Entity findAttackTarget(Minecraft mc, LocalPlayer player, ClientLevel level) {
        double reach = Math.max(player.getBlockReach(), player.getEntityReach());
        if (reach <= 0.0D) {
            return null;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = eye.add(look.scale(reach));
        double maxDistSq = reach * reach;

        BlockHitResult blockHit = level.clip(new ClipContext(eye, end,
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (blockHit.getType() != HitResult.Type.MISS) {
            double blockDistSq = blockHit.getLocation().distanceToSqr(eye);
            double blockReach = player.getBlockReach();
            if (blockDistSq <= blockReach * blockReach) {
                maxDistSq = Math.min(maxDistSq, blockDistSq);
            }
        }

        AABB searchBox = player.getBoundingBox().expandTowards(look.scale(reach)).inflate(1.0D);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, end, searchBox,
                e -> e != player && e instanceof LivingEntity && e.isAlive() && !e.isSpectator() && e.isPickable(),
                maxDistSq);
        if (hit == null) {
            return null;
        }
        double hitDistSq = hit.getLocation().distanceToSqr(eye);
        if (hitDistSq > maxDistSq || hitDistSq > reach * reach) {
            return null;
        }
        return hit.getEntity();
    }
}
