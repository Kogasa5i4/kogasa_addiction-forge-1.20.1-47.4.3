package net.kogasachan.kogasa_addiction_compat.compat;

import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 空白装备的说明行。总开关关闭时不显示，保持“关闭状态不显示兼容相关 tooltip”的约定。
 */
@Mod.EventBusSubscriber(modid = KogasaCompatAddon.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class BlankEquipmentTooltipHandler {

    private BlankEquipmentTooltipHandler() {
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (!BlankEquipmentItems.isBlank(event.getItemStack())) return;
        if (!KogasaCompat.isEnabled()) return;
        event.getToolTip().add(Component.translatable(
                        "tooltip.kogasa_addiction_compat.blank")
                .withStyle(ChatFormatting.GRAY));
    }
}
