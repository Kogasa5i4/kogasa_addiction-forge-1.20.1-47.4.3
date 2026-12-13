package net.kogasachan.kogasa_addiction_compat.compat;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 彩虹水晶。
 *
 * <p>把水晶丢进熔岩（或熔岩炼药锅）会按概率转化为随机能力锭，见 {@link RainbowLavaHandler}。
 */
public class RainbowCrystalItem extends Item {

    public RainbowCrystalItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.kogasa_addiction_compat.rainbow_crystal.tooltip2")
                .withStyle(ChatFormatting.GRAY));
    }
}
