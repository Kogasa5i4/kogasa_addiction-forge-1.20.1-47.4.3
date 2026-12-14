package net.kogasachan.kogasa_addiction.client.gui;

import net.kogasachan.kogasa_addiction.client.KeyInit;
import net.kogasachan.kogasa_addiction.event.client.KogasaTooltipAlt;
import net.kogasachan.kogasa_addiction.event.client.KogasaTooltipGrowth;
import net.kogasachan.kogasa_addiction.event.client.KogasaTooltipReinforcement;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentData;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentHelper;
import net.kogasachan.kogasa_addiction.util.ModConfigCache;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * 装备详情页：按详情键打开，显示当前悬停物品的强化、成长、倍率、能力与耐久。
 *
 * <p>内容直接复用 tooltip 的三段详情构建器，保证两处数值完全一致；
 * 面板支持滚轮滚动，ESC 或再按一次详情键关闭并返回原界面。
 */
public class EquipmentDetailScreen extends Screen {

    private static final int LINE_HEIGHT = 12;
    private static final int PANEL_MAX_WIDTH = 380;

    private final Screen previous;
    private final ItemStack stack;
    private final List<Component> lines = new ArrayList<>();
    private int scroll;

    public EquipmentDetailScreen(Screen previous, ItemStack stack) {
        super(Component.translatable("screen.kogasa_addiction.details.title"));
        this.previous = previous;
        this.stack = stack.copy();
        buildLines();
    }

    private void buildLines() {
        lines.clear();
        if (!KogasaEquipmentHelper.isKogasaEquipment(stack)) {
            lines.add(Component.translatable("screen.kogasa_addiction.details.not_kogasa")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        int re = KogasaEquipmentData.getReinforcements(stack);
        double growth = KogasaEquipmentData.getGrowth(stack);
        List<String> used = KogasaEquipmentData.getUsedMaterials(stack);
        int maxRe = KogasaEquipmentHelper.getEffectiveMaxReinforcements(stack);
        double absorbed = KogasaEquipmentData.getAbsorbedValue(stack);

        KogasaTooltipReinforcement.appendDetail(stack, lines, re, maxRe, used, absorbed);
        if (re >= ModConfigCache.growthUnlockReinforcements) {
            KogasaTooltipGrowth.appendDetail(stack, lines, growth);
        }
        lines.add(Component.empty());
        KogasaTooltipAlt.appendDetail(stack, lines, growth);

        if (stack.getMaxDamage() > 0) {
            lines.add(Component.empty());
            lines.add(Component.translatable("screen.kogasa_addiction.details.durability",
                            stack.getMaxDamage() - stack.getDamageValue(), stack.getMaxDamage())
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x99000000);

        int panelWidth = Math.min(PANEL_MAX_WIDTH, this.width - 40);
        int maxRows = Math.max(1, (this.height - 96) / LINE_HEIGHT);
        int panelHeight = Math.min(this.height - 40, 64 + Math.min(lines.size(), maxRows) * LINE_HEIGHT);
        int x = (this.width - panelWidth) / 2;
        int y = (this.height - panelHeight) / 2;

        graphics.fill(x - 1, y - 1, x + panelWidth + 1, y + panelHeight + 1, 0xFF5A1F1F);
        graphics.fill(x, y, x + panelWidth, y + panelHeight, 0xF0160B0B);

        graphics.renderItem(stack, x + 12, y + 12);
        graphics.drawString(this.font, stack.getHoverName(), x + 36, y + 16,
                0xFFFFE6C2, true);

        int rows = Math.max(1, (panelHeight - 64) / LINE_HEIGHT);
        int maxScroll = Math.max(0, lines.size() - rows);
        if (scroll > maxScroll) scroll = maxScroll;
        if (scroll < 0) scroll = 0;

        for (int i = 0; i < rows; i++) {
            int index = scroll + i;
            if (index >= lines.size()) break;
            Component line = lines.get(index);
            graphics.drawString(this.font, line, x + 12, y + 38 + i * LINE_HEIGHT,
                    0xFFDDDDDD, false);
        }

        Component hint = Component.translatable("screen.kogasa_addiction.details.hint",
                KeyInit.TOOLTIP_DETAIL_KEY.getTranslatedKeyMessage());
        graphics.drawString(this.font, hint, x + 12, y + panelHeight - 15,
                0xFF888888, false);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int rows = Math.max(1, ((this.height - 40) - 64) / LINE_HEIGHT);
        int maxScroll = Math.max(0, lines.size() - rows);
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) Math.signum(delta)));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE
                || KeyInit.TOOLTIP_DETAIL_KEY.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(previous);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
