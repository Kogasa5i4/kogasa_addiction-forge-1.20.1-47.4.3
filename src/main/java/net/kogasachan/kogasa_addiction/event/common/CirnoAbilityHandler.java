package net.kogasachan.kogasa_addiction.event.common;

import net.kogasachan.kogasa_addiction.Config;
import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.ability.KogasaAbility;
import net.kogasachan.kogasa_addiction.ability.KogasaAbilityData;
import net.kogasachan.kogasa_addiction.ability.KogasaAbilityHelper;
import net.kogasachan.kogasa_addiction.util.KogasaAdvancementHelper;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentData;
import net.kogasachan.kogasa_addiction.util.KogasaNumberFormatHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CirnoAbilityHandler {

    // ========== 攻击时附加缓慢 ==========
    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;

        ItemStack held = player.getMainHandItem();
        if (!KogasaAbilityHelper.isEquipmentWithAbility(held, KogasaAbility.CIRNO)) return;

        LivingEntity target = event.getEntity();

        // 按配置概率对目标施加缓慢（默认 99%、IV 级）
        if (player.getRandom().nextFloat() < Config.CIRNO_SLOW_CHANCE.get()) {
            target.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN,
                    (int) (Config.CIRNO_SLOW_DURATION.get() * 20),
                    Config.CIRNO_SLOW_LEVEL.get() - 1,
                    false, true));
        }

        // 按配置概率对自己施加缓慢（默认 9%）
        if (player.getRandom().nextFloat() < Config.CIRNO_SELF_SLOW_CHANCE.get()) {
            player.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN,
                    (int) (Config.CIRNO_SELF_SLOW_DURATION.get() * 20),
                    Config.CIRNO_SELF_SLOW_LEVEL.get() - 1,
                    false, true));
        }
    }

    // ========== 耐久耗尽时复活 ==========
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (!Config.CIRNO_REVIVE_ENABLED.get()) return;

        // 检查主手、副手、4 个盔甲槽
        checkAndRevive(player, player.getMainHandItem());
        checkAndRevive(player, player.getOffhandItem());
        checkAndRevive(player, player.getItemBySlot(EquipmentSlot.HEAD));
        checkAndRevive(player, player.getItemBySlot(EquipmentSlot.CHEST));
        checkAndRevive(player, player.getItemBySlot(EquipmentSlot.LEGS));
        checkAndRevive(player, player.getItemBySlot(EquipmentSlot.FEET));
    }

    private static void checkAndRevive(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return;
        if (!net.kogasachan.kogasa_addiction.util.KogasaEquipmentHelper.isKogasaEquipment(stack)) return;
        if (!KogasaAbilityData.hasAbility(stack, KogasaAbility.CIRNO)) return;

        // 耐久是否接近耗尽（下次损坏就会碎）
        int damage = stack.getDamageValue();
        int max = stack.getMaxDamage();
        if (damage < max - 1) return;

        // 成长值是否足够
        double growth = KogasaEquipmentData.getGrowth(stack);
        double cost = Config.CIRNO_REVIVE_GROWTH_COST.get();
        if (growth < cost) return;

        // 复活：清空天子能力的无念无想记录，再消耗成长值并恢复耐久。
        TenshiAbilityHandler.clearCharge(player);
        KogasaEquipmentData.setGrowth(stack, growth - cost);
        // 必须至少留到 max-2，否则低耐久装备会停留在 max-1 的复活判定线上，
        // 下一 tick 再次触发复活并反复扣除成长值。
        int restoredDamage = Math.max(0, Math.min((int) (max * 0.99), max - 2));
        stack.setDamageValue(restoredDamage);
        player.getInventory().setChanged();

        // 音效 + 提示
        player.level().playSound(null, player.blockPosition(),
                SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.displayClientMessage(
                Component.translatable("message.kogasa_addiction.cirno_revive",
                        KogasaNumberFormatHelper.formatTrimmed(cost, 2)).withStyle(net.minecraft.ChatFormatting.AQUA),
                true);
        KogasaAdvancementHelper.grant(player, "cirno_revive");
    }

    /**
     * 飞刀损坏骰的“琪露诺复活”：消耗成长值阻止飞刀变成损坏状态。
     *
     * <p>远程拾取时调用方可能拿不到玩家（其它模组读取掉落物），此时仍然消耗成长值，
     * 只是不播放音效/不显示提示。
     *
     * @return true 表示这次损坏被阻止
     */
    public static boolean tryPreventKnifeBreak(@Nullable Player player, ItemStack knife) {
        if (knife.isEmpty() || !Config.CIRNO_REVIVE_ENABLED.get()) return false;
        if (!KogasaAbilityData.hasAbility(knife, KogasaAbility.CIRNO)) return false;

        double growth = KogasaEquipmentData.getGrowth(knife);
        double cost = Config.CIRNO_REVIVE_GROWTH_COST.get();
        if (growth < cost) return false;

        KogasaEquipmentData.setGrowth(knife, growth - cost);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.level().playSound(null, serverPlayer.blockPosition(),
                    SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
            serverPlayer.displayClientMessage(
                    Component.translatable("message.kogasa_addiction.cirno_revive",
                                    KogasaNumberFormatHelper.formatTrimmed(cost, 2))
                            .withStyle(net.minecraft.ChatFormatting.AQUA),
                    true);
            KogasaAdvancementHelper.grant(serverPlayer, "cirno_revive");
        }
        return true;
    }
}