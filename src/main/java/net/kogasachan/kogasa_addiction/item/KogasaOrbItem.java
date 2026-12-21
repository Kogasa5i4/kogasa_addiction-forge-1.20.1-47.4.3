package net.kogasachan.kogasa_addiction.item;

import net.kogasachan.kogasa_addiction.util.KogasaOrbs;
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

/**
 * 升级宝珠：一个物品承载随机属性词条，也可以是不带属性、只携带附属效果的“药水宝珠”。
 * 有属性时名字由属性本地化名 +“升级宝珠”组成，名字颜色跟随稀有度；
 * 实际图标由 {@link #getColor} 按属性注册 ID 着色，效果宝珠回退为默认名称和白色。
 */
public class KogasaOrbItem extends Item {

    public KogasaOrbItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return KogasaOrbs.readOrb(stack)
                .filter(orb -> orb.attribute() != null)
                .<Component>map(orb -> Component.translatable(
                        "item.kogasa_addiction.upgrade_orb.named", KogasaOrbs.getAttributeName(orb.attribute())))
                .orElseGet(() -> Component.translatable(this.getDescriptionId(stack)));
    }

    @Override
    public Rarity getRarity(ItemStack stack) {
        return KogasaOrbs.readOrb(stack)
                .map(orb -> orb.rarity().vanillaRarity())
                .orElseGet(() -> super.getRarity(stack));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    /**
     * Let the grindstone accept upgrade orbs. The actual orb-to-crystal conversion is handled
     * by the compatibility addon's grindstone event handler.
     */
    @Override
    public boolean canGrindstoneRepair(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        KogasaOrbs.readOrb(stack).ifPresent(orb -> {
            if (orb.attribute() != null) {
                tooltip.add(Component.translatable(
                                "tooltip.kogasa_addiction.upgrade_orb.effect",
                                KogasaOrbs.getAttributeName(orb.attribute()),
                                KogasaOrbs.formatPercent(orb.percent()) + "%")
                        .withStyle(ChatFormatting.GRAY));
            }
            tooltip.add(Component.translatable("tooltip.kogasa_addiction.upgrade_orb.obtain")
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.kogasa_addiction.upgrade_orb.use")
                    .withStyle(ChatFormatting.GRAY));
        });
    }

    /**
     * 供 RegisterColorHandlersEvent.Item 使用：layer0 的 tintIndex 0 按属性着色，
     * 无词条的物品回退为原来的白色绿宝石。
     */
    public int getColor(ItemStack stack, int tintIndex) {
        if (tintIndex != 0) return -1;
        return KogasaOrbs.readOrb(stack)
                .filter(orb -> orb.attribute() != null)
                .map(orb -> KogasaOrbs.colorFor(orb.attribute()))
                .orElse(0xFFFFFF);
    }
}
