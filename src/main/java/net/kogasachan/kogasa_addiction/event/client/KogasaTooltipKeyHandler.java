package net.kogasachan.kogasa_addiction.event.client;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.client.KeyInit;
import net.kogasachan.kogasa_addiction.client.gui.EquipmentDetailScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * tooltip 相关快捷键的客户端处理：
 * <ul>
 *   <li>详情键：打开当前悬停物品的独立详情页；</li>
 *   <li>附魔折叠键：全局切换“附魔行折叠为一行摘要”；</li>
 *   <li>同时记录最近悬停的物品，供详情页使用。</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class KogasaTooltipKeyHandler {

    private static final long HOVER_TIMEOUT_MS = 5000L;

    private static ItemStack hovered = ItemStack.EMPTY;
    private static long hoveredAt;
    private static boolean enchantmentsCollapsed;

    private KogasaTooltipKeyHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!stack.isEmpty()) {
            hovered = stack.copy();
            hoveredAt = Util.getMillis();
        }
        if (enchantmentsCollapsed) {
            collapseEnchantments(stack, event.getToolTip());
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;

        Screen screen = minecraft.screen;
        boolean typing = screen instanceof ChatScreen
                || screen instanceof SignEditScreen
                || screen instanceof BookEditScreen;

        if (!typing && KeyInit.TOOLTIP_ENCHANT_TOGGLE_KEY.consumeClick()) {
            enchantmentsCollapsed = !enchantmentsCollapsed;
            minecraft.player.displayClientMessage(
                    Component.translatable(enchantmentsCollapsed
                                    ? "message.kogasa_addiction.enchantments.collapsed"
                                    : "message.kogasa_addiction.enchantments.expanded",
                            KeyInit.TOOLTIP_ENCHANT_TOGGLE_KEY.getTranslatedKeyMessage())
                            .withStyle(ChatFormatting.GRAY), true);
        }

        if (!typing && KeyInit.TOOLTIP_DETAIL_KEY.consumeClick()) {
            if (screen == null || screen instanceof EquipmentDetailScreen) return;
            if (hovered.isEmpty() || Util.getMillis() - hoveredAt > HOVER_TIMEOUT_MS) return;
            ItemStack stack = hovered.copy();
            hovered = ItemStack.EMPTY;
            minecraft.setScreen(new EquipmentDetailScreen(screen, stack));
        }
    }

    private static void collapseEnchantments(ItemStack stack, List<Component> tooltip) {
        Map<Enchantment, Integer> enchantments = new LinkedHashMap<>(EnchantmentHelper.getEnchantments(stack));
        if (stack.is(Items.ENCHANTED_BOOK)) {
            enchantments.putAll(EnchantmentHelper.deserializeEnchantments(
                    EnchantedBookItem.getEnchantments(stack)));
        }
        if (enchantments.isEmpty()) {
            return;
        }

        Set<String> names = new HashSet<>();
        for (Map.Entry<Enchantment, Integer> entry : enchantments.entrySet()) {
            names.add(entry.getKey().getFullname(entry.getValue()).getString());
        }

        int firstIndex = -1;
        for (int i = 0; i < tooltip.size(); i++) {
            if (names.contains(tooltip.get(i).getString())) {
                firstIndex = i;
                break;
            }
        }
        if (firstIndex < 0) {
            return;
        }

        tooltip.removeIf(line -> names.contains(line.getString()));
        tooltip.add(firstIndex, Component.translatable(
                        "tooltip.kogasa_addiction.enchantments.collapsed",
                        enchantments.size(),
                        KeyInit.TOOLTIP_ENCHANT_TOGGLE_KEY.getTranslatedKeyMessage())
                .withStyle(ChatFormatting.GRAY));
    }
}
