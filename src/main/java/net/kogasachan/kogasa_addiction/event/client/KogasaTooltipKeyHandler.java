package net.kogasachan.kogasa_addiction.event.client;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.client.KeyInit;
import net.kogasachan.kogasa_addiction.client.gui.EquipmentDetailScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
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
 *
 * <p>界面里必须走 {@link ScreenEvent.KeyPressed.Pre}：原版只在没有界面时更新
 * {@code KeyMapping} 的点击状态，所以 {@code consumeClick()} 在库存/箱子里永远是 false。
 * 没有界面时才用 tick + consumeClick 处理折叠开关。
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

    /**
     * 任何界面里的按键都先经过这里；命中我们的快捷键就吞掉事件，避免界面再处理一次。
     */
    @SubscribeEvent
    public static void onScreenKey(ScreenEvent.KeyPressed.Pre event) {
        Screen screen = event.getScreen();
        if (isTyping(screen) || screen instanceof EquipmentDetailScreen) {
            return;
        }
        if (KeyInit.TOOLTIP_ENCHANT_TOGGLE_KEY.matches(event.getKeyCode(), event.getScanCode())) {
            toggleEnchantments();
            event.setCanceled(true);
            return;
        }
        if (KeyInit.TOOLTIP_DETAIL_KEY.matches(event.getKeyCode(), event.getScanCode())) {
            if (openDetail(screen)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) return;
        if (KeyInit.TOOLTIP_ENCHANT_TOGGLE_KEY.consumeClick()) {
            toggleEnchantments();
        }
    }

    /**
     * 输入框获得焦点时不抢按键（创造模式搜索、铁砧命名、命令方块等）。
     */
    private static boolean isTyping(Screen screen) {
        if (screen instanceof ChatScreen
                || screen instanceof SignEditScreen
                || screen instanceof BookEditScreen) {
            return true;
        }
        return screen.getFocused() instanceof EditBox editBox && editBox.canConsumeInput();
    }

    private static void toggleEnchantments() {
        enchantmentsCollapsed = !enchantmentsCollapsed;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        minecraft.player.displayClientMessage(
                Component.translatable(enchantmentsCollapsed
                                ? "message.kogasa_addiction.enchantments.collapsed"
                                : "message.kogasa_addiction.enchantments.expanded",
                        KeyInit.TOOLTIP_ENCHANT_TOGGLE_KEY.getTranslatedKeyMessage())
                        .withStyle(ChatFormatting.GRAY), true);
    }

    private static boolean openDetail(Screen previous) {
        if (hovered.isEmpty() || Util.getMillis() - hoveredAt > HOVER_TIMEOUT_MS) {
            return false;
        }
        ItemStack stack = hovered.copy();
        hovered = ItemStack.EMPTY;
        Minecraft.getInstance().setScreen(new EquipmentDetailScreen(previous, stack));
        return true;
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
        Set<String> descriptionKeys = new HashSet<>();
        for (Map.Entry<Enchantment, Integer> entry : enchantments.entrySet()) {
            names.add(entry.getKey().getFullname(entry.getValue()).getString());
            // Enchantment Descriptions 等模组用 enchantment.<namespace>.<path>.desc 追加说明行；
            // 这些行也要跟着附魔一起收起，否则收起后仍是一长串说明。
            descriptionKeys.add(entry.getKey().getDescriptionId() + ".desc");
        }

        int firstIndex = -1;
        for (int i = 0; i < tooltip.size(); i++) {
            Component line = tooltip.get(i);
            if (names.contains(line.getString()) || isEnchantmentDescription(line, descriptionKeys)) {
                firstIndex = i;
                break;
            }
        }
        if (firstIndex < 0) {
            return;
        }

        tooltip.removeIf(line -> names.contains(line.getString())
                || isEnchantmentDescription(line, descriptionKeys));
        tooltip.add(firstIndex, Component.translatable(
                        "tooltip.kogasa_addiction.enchantments.collapsed",
                        enchantments.size(),
                        KeyInit.TOOLTIP_ENCHANT_TOGGLE_KEY.getTranslatedKeyMessage())
                .withStyle(ChatFormatting.GRAY));
    }

    /**
     * 判断一行 tooltip 是否由某个附魔的描述翻译键生成。
     *
     * <p>EnchantmentDescriptions 会在描述前拼缩进前缀（Component.literal("  ").append(desc)），
     * 所以要把 sibling 也递归检查一遍。
     */
    private static boolean isEnchantmentDescription(Component component, Set<String> descriptionKeys) {
        if (component.getContents() instanceof TranslatableContents translatable
                && descriptionKeys.contains(translatable.getKey())) {
            return true;
        }
        for (Component sibling : component.getSiblings()) {
            if (isEnchantmentDescription(sibling, descriptionKeys)) {
                return true;
            }
        }
        return false;
    }
}
