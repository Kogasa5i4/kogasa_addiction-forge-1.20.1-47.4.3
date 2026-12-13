package net.kogasachan.kogasa_addiction.event.common;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.item.ModItems;
import net.kogasachan.kogasa_addiction.util.SakuyaKnifeBreakLogic;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 咲夜飞刀的近战损坏判定。
 *
 * <p>飞刀没有耐久，远程投掷在拾取时按概率损坏；这里让近战命中沿用同一套概率，
 * 否则高伤害近战等于完全免费的武器。每次挥击只掷一次骰（横扫的多个目标不会重复判定）。
 *
 * <p>若飞刀带琪露诺能力，损坏时先尝试消耗成长值“复活”（与耐久复活共用配置），
 * 成功则不变成损坏状态。
 */
@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SakuyaKnifeMeleeBreakHandler {

    /** 记录最近一次掷骰的游戏时间，避免横扫/多目标在同一 tick 内重复判定。 */
    private static final String LAST_ROLL_TICK = "KogasaKnifeMeleeRollTick";

    private SakuyaKnifeMeleeBreakHandler() {
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        // 只处理玩家近战：投掷飞刀的直接伤害源是飞刀实体，不会走这里
        if (event.getSource().getDirectEntity() != player) return;

        ItemStack held = player.getMainHandItem();
        if (!held.is(ModItems.SAKUYA_KNIFE.get())) return;

        long now = player.level().getGameTime();
        CompoundTag data = player.getPersistentData();
        if (data.getLong(LAST_ROLL_TICK) == now) return;
        data.putLong(LAST_ROLL_TICK, now);

        if (player.getRandom().nextDouble() >= SakuyaKnifeBreakLogic.breakChance(held)) {
            return;
        }

        // 琪露诺能力：消耗成长值阻止损坏
        if (CirnoAbilityHandler.tryPreventKnifeBreak(player, held)) {
            return;
        }

        ItemStack broken = SakuyaKnifeBreakLogic.toBroken(held);
        if (held.getCount() > 1) {
            held.shrink(1);
            if (!player.getInventory().add(broken)) {
                player.drop(broken, false);
            }
        } else {
            player.setItemInHand(InteractionHand.MAIN_HAND, broken);
        }
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
        player.level().playSound(null, player.blockPosition(),
                SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
