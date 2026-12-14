package net.kogasachan.kogasa_addiction.item;

import net.kogasachan.kogasa_addiction.Config;
import net.kogasachan.kogasa_addiction.ability.KogasaAbility;
import net.kogasachan.kogasa_addiction.client.KeyInit;
import net.kogasachan.kogasa_addiction.util.KogasaNumberFormatHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class KogasaAbilityIngotItem extends Item {

    private final KogasaAbility ability;

    public KogasaAbilityIngotItem(KogasaAbility ability, Properties properties) {
        super(properties);
        this.ability = ability;
    }

    public KogasaAbility getAbility() {
        return ability;
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return super.getName(stack).copy()
                .withStyle(style -> style.withColor(ChatFormatting.GOLD));
    }

    @Override
    public @NotNull Rarity getRarity(@NotNull ItemStack pStack) {
        return Rarity.EPIC;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, @NotNull TooltipFlag flag) {
        // 1. 能力名
        tooltip.add(Component.translatable(
                        "tooltip.kogasa_addiction.ability_ingot.ability",
                        ability.getDisplayName())
                .withStyle(ChatFormatting.AQUA));

        // 2. 空行分隔（具体效果说明见 JEI “能力锭”分类）
        tooltip.add(Component.empty());

        // 3. 获取方式（剧透）：按住提示键才展开，避免提前剧透
        if (KeyInit.isHolding(KeyInit.TOOLTIP_REINFORCEMENT_KEY)) {
            tooltip.add(Component.translatable(
                            "tooltip.kogasa_addiction.ability_ingot.summary.header")
                    .withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.translatable(
                            "tooltip.kogasa_addiction.ability_ingot.summary." + ability.getId())
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable(
                            "tooltip.kogasa_addiction.ability_ingot.obtain.header")
                    .withStyle(ChatFormatting.YELLOW));
            for (String key : ability.getObtainKeys()) {
                tooltip.add(createObtainLine(key));
            }
        } else {
            tooltip.add(Component.translatable(
                            "tooltip.kogasa_addiction.ability_ingot.obtain.spoiler_hint",
                            KeyInit.TOOLTIP_REINFORCEMENT_KEY.getTranslatedKeyMessage())
                    .withStyle(ChatFormatting.DARK_GRAY));
        }

        // 4. 空行 + 使用提示
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable(
                        "tooltip.kogasa_addiction.ability_ingot.usage")
                .withStyle(ChatFormatting.DARK_GRAY));

        super.appendHoverText(stack, level, tooltip, flag);
    }

    /**
     * 根据当前配置生成获取方式提示，保证配置修改后 Tooltip 仍然准确。
     */
    private Component createObtainLine(String key) {
        Component result = switch (ability) {
            case AYA -> {
                String chance = formatPercent(Config.SHOOT_INGOT_CHANCE.get());
                int cooldownSeconds = Config.SHOOT_COOLDOWN_SECONDS.get();
                Component cooldown = cooldownSeconds <= 0
                        ? Component.translatable("tooltip.kogasa_addiction.cooldown.none")
                        : Component.translatable("tooltip.kogasa_addiction.cooldown.seconds", cooldownSeconds);
                yield Component.translatable(key, chance, cooldown);
            }
            case CIRNO -> Component.translatable(
                    key, formatPercent(Config.CIRNO_INGOT_DROP_CHANCE.get()));
            case KOGASA -> Component.translatable(
                    key, formatPercent(Config.KOGASA_INGOT_CHANCE.get()));
            case KOISHI -> {
                if (key.endsWith(".2")) {
                    yield Component.translatable(
                            key, Config.KOISHI_GHAST_KILLS_REQUIRED.get());
                }
                yield Component.translatable(key);
            }
            case TENSHI -> Component.translatable(key,
                    Config.TENSHI_INGOT_MIN_Y.get(), formatPercent(Config.TENSHI_INGOT_CHANCE.get()));
            case SAKUYA -> Component.translatable(key,
                    formatPercent(Config.SAKUYA_INGOT_CHANCE.get()));
            case REIMU, MARISA -> Component.translatable(key);
        };
        return result.copy().withStyle(ChatFormatting.GRAY);
    }

    private static String formatPercent(double chance) {
        if (chance > 0.0 && chance < 0.0001) {
            return "<0.01%";
        }
        return KogasaNumberFormatHelper.formatPercentTrimmed(chance, 2);
    }
}