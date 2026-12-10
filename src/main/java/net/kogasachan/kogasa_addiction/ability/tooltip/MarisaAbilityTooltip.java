package net.kogasachan.kogasa_addiction.ability.tooltip;

import net.kogasachan.kogasa_addiction.ability.KogasaAbility;
import net.kogasachan.kogasa_addiction.ability.KogasaAbilityHelper;
import net.kogasachan.kogasa_addiction.util.KogasaNumberFormatHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;

/**
 * MARISA（普通的魔法使）的 tooltip：
 * 护甲上的四件套创造飞行状态，以及武器 / 工具上的暴击、增伤与掉落物收取。
 */
public final class MarisaAbilityTooltip implements KogasaAbilityTooltip {

    /** 武器近战增伤的最低值（与 MarisaAbilityHandler 一致）。 */
    private static final double MELEE_MIN_BONUS = 0.25D;

    /** 武器远程增伤的最低值（与 MarisaAbilityHandler 一致）。 */
    private static final double RANGED_MIN_BONUS = 2.0D;

    @Override
    public void append(KogasaAbilityTooltipContext ctx) {
        ItemStack stack = ctx.stack();

        // 护甲：只看四件套是否齐全，飞行能力由服务端按同一条件授予
        if (stack.getItem() instanceof ArmorItem) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) {
                return;
            }
            boolean fullSet = KogasaAbilityHelper.hasFullAbilityArmor(player, KogasaAbility.MARISA);
            ctx.add(Component.translatable(fullSet
                            ? "tooltip.kogasa_addiction.marisa.flight.active"
                            : "tooltip.kogasa_addiction.marisa.flight.inactive")
                    .withStyle(fullSet ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY));
            return;
        }

        // 工具：挖掘加速，掉落物由 BlockDropCollectionMixin 直接放进背包
        if (stack.getItem() instanceof DiggerItem) {
            ctx.add(Component.translatable("tooltip.kogasa_addiction.marisa.tool")
                    .withStyle(ChatFormatting.GOLD));
            return;
        }

        // 武器：暴击倍率翻倍，近战 / 远程各有最低增伤（成长值更高时取成长值）
        double growth = Math.max(0.0D, ctx.growth());
        String melee = KogasaNumberFormatHelper.formatPercentTrimmed(
                Math.max(growth, MELEE_MIN_BONUS), 0);
        String ranged = KogasaNumberFormatHelper.formatPercentTrimmed(
                Math.max(growth, RANGED_MIN_BONUS), 0);
        ctx.add(Component.translatable("tooltip.kogasa_addiction.marisa.weapon", melee, ranged)
                .withStyle(ChatFormatting.AQUA));
    }
}
