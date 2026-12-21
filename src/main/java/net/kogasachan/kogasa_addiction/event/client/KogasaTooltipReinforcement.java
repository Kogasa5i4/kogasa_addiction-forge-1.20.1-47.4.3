package net.kogasachan.kogasa_addiction.event.client;

import net.kogasachan.kogasa_addiction.client.KeyInit;
import net.kogasachan.kogasa_addiction.util.KogasaDisplayHelper;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentHelper;
import net.kogasachan.kogasa_addiction.util.KogasaNumberFormatHelper;
import net.kogasachan.kogasa_addiction.util.KogasaOrbs;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionUtils;

import java.util.List;

/**
 * 强化信息区块（按住强化提示键）：强化次数、成长倍率、已吸收材料、宝珠效果。
 */
public final class KogasaTooltipReinforcement {

    private KogasaTooltipReinforcement() {
    }

    public static void apply(ItemStack stack, List<Component> tooltip,
                             int re, int maxRe, List<String> used, double absorbed) {
        if (KeyInit.isHolding(KeyInit.TOOLTIP_REINFORCEMENT_KEY)) {
            appendDetail(stack, tooltip, re, maxRe, used, absorbed);
        } else {
            tooltip.add(Component.translatable("tooltip.kogasa_addiction.hint.shift",
                            KeyInit.TOOLTIP_REINFORCEMENT_KEY.getTranslatedKeyMessage())
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    /**
     * 无条件追加强化详情；tooltip 与独立详情页共用。
     */
    public static void appendDetail(ItemStack stack, List<Component> tooltip,
                                    int re, int maxRe, List<String> used, double absorbed) {
        // 强化次数
        tooltip.add(Component.translatable(
                        "tooltip.kogasa_addiction.reinforcement", re, maxRe)
                .withStyle(ChatFormatting.GOLD));

        // 成长倍率
        double growthMult = KogasaEquipmentHelper.getGrowthMultiplier(stack);

        tooltip.add(Component.translatable(
                        "tooltip.kogasa_addiction.multiplier.growth",
                        KogasaNumberFormatHelper.formatTrimmed(growthMult, 2))
                .withStyle(ChatFormatting.YELLOW));

        // 综合倍率
        double totalMult = KogasaEquipmentHelper.getTotalMultiplier(stack);
        tooltip.add(Component.translatable(
                        "tooltip.kogasa_addiction.multiplier.total",
                        KogasaNumberFormatHelper.formatTrimmed(totalMult, 3))
                .withStyle(ChatFormatting.GOLD));

        // 已吸收装备
        if (used.isEmpty()) {
            tooltip.add(Component.translatable(
                            "tooltip.kogasa_addiction.reinforcement.none")
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            for (String id : used) {
                Component itemName = KogasaDisplayHelper.getItemDisplayName(id);
                tooltip.add(Component.translatable(
                                "tooltip.kogasa_addiction.reinforcement.entry", itemName)
                        .withStyle(ChatFormatting.GRAY));
            }
        }

        // 吸收的升级宝珠：属性宝珠显示百分比加成，效果宝珠（药水宝珠）显示携带的药水效果
        List<KogasaOrbs.AppliedOrb> orbs = KogasaOrbs.getAppliedOrbs(stack);
        if (orbs.isEmpty()) return;
        tooltip.add(Component.translatable("tooltip.kogasa_addiction.orbs.header")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        for (KogasaOrbs.AppliedOrb entry : orbs) {
            KogasaOrbs.OrbData orb = entry.orb();
            if (orb.attribute() != null) {
                tooltip.add(Component.translatable(
                                "tooltip.kogasa_addiction.orbs.attribute",
                                KogasaOrbs.getAttributeName(orb.attribute()),
                                KogasaOrbs.formatPercent(orb.percent()) + "%")
                        .withStyle(ChatFormatting.GRAY));
            }
            List<MobEffectInstance> effects = KogasaOrbs.getPotionEffects(orb);
            if (!effects.isEmpty()) {
                PotionUtils.addPotionTooltip(effects, tooltip, 1.0F);
            }
        }
    }
}
