package net.kogasachan.kogasa_addiction_compat.compat;

import net.kogasachan.kogasa_addiction.util.KogasaOrbs;
import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** Shows the lingering potion payload and the durability rule on potion orbs. */
@Mod.EventBusSubscriber(modid = KogasaCompatAddon.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class OrbPotionTooltipHandler {

    private OrbPotionTooltipHandler() {
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        KogasaOrbs.readOrb(stack).ifPresent(orb -> {
            List<MobEffectInstance> effects = OrbPotionData.effectsOf(orb);
            if (effects.isEmpty()) return;
            PotionUtils.addPotionTooltip(effects, event.getToolTip(), 1.0F);
            event.getToolTip().add(Component.translatable(
                    "tooltip.kogasa_addiction_compat.potion_orb.trigger").withStyle(ChatFormatting.GRAY));
            event.getToolTip().add(Component.translatable(
                    "tooltip.kogasa_addiction_compat.potion_orb.cost").withStyle(ChatFormatting.DARK_GRAY));
        });
    }
}
