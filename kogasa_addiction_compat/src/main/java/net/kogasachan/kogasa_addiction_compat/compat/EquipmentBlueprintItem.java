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

/** 空白蓝图保存目标装备 ID；主模组装备与带 ID 的蓝图在铁砧中合成后进入模仿状态。 */
public class EquipmentBlueprintItem extends Item {

    public EquipmentBlueprintItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        ItemStack target = EquipmentMimicData.getBlueprintStack(stack);
        if (target.isEmpty()) return super.getName(stack);
        return Component.translatable("item.kogasa_addiction_compat.equipment_blueprint.named",
                target.getHoverName());
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        ItemStack target = EquipmentMimicData.getBlueprintStack(stack);
        if (target.isEmpty()) {
            tooltip.add(Component.translatable(
                    "tooltip.kogasa_addiction_compat.equipment_blueprint.blank")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable(
                            "tooltip.kogasa_addiction_compat.equipment_blueprint.target",
                            target.getHoverName())
                    .withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable(
                        "tooltip.kogasa_addiction_compat.equipment_blueprint.usage")
                .withStyle(ChatFormatting.DARK_GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
