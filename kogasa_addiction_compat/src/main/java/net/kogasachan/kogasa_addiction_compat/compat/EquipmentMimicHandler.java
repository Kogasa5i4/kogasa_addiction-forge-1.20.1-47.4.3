package net.kogasachan.kogasa_addiction_compat.compat;

import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 模仿产物的 tooltip：物品本身已经是蓝图目标，额外显示被继承的本模组原物品。
 */
@Mod.EventBusSubscriber(modid = KogasaCompatAddon.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class EquipmentMimicHandler {

    private EquipmentMimicHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!EquipmentMimicData.hasMimicSource(stack)) return;
        ItemStack source = EquipmentMimicData.getMimicSourceStack(stack);
        if (source.isEmpty()) return;
        event.getToolTip().add(Component.translatable(
                        "tooltip.kogasa_addiction_compat.mimic",
                        source.getHoverName())
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
