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
 * REIMU（乐园的巫女）的 tooltip：
 * 护甲上的四件套无惯性飞行状态，以及武器 / 工具上的破甲与远程追踪增益。
 */
public final class ReimuAbilityTooltip implements KogasaAbilityTooltip {

    @Override
    public void append(KogasaAbilityTooltipContext ctx) {
        ItemStack stack = ctx.stack();

        // 护甲：只看四件套是否齐全，飞行能力由服务端按同一条件授予
        if (stack.getItem() instanceof ArmorItem) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) {
                return;
            }
            boolean fullSet = KogasaAbilityHelper.hasFullAbilityArmor(player, KogasaAbility.REIMU);
            ctx.add(Component.translatable(fullSet
                            ? "tooltip.kogasa_addiction.reimu.flight.active"
                            : "tooltip.kogasa_addiction.reimu.flight.inactive")
                    .withStyle(fullSet ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY));
            return;
        }

        // 武器 / 工具：破甲、追踪与按成长值的远程增伤（激光不增伤）
        double growth = Math.max(0.0D, ctx.growth());
        String bonus = KogasaNumberFormatHelper.formatPercentTrimmed(growth, 0);
        boolean tool = stack.getItem() instanceof DiggerItem;
        ctx.add(Component.translatable(tool
                        ? "tooltip.kogasa_addiction.reimu.tool"
                        : "tooltip.kogasa_addiction.reimu.weapon", bonus)
                .withStyle(ChatFormatting.AQUA));
    }
}
