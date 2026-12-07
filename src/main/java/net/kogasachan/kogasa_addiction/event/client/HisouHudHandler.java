package net.kogasachan.kogasa_addiction.event.client;

import net.kogasachan.kogasa_addiction.Config;
import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 绯想天衣气质 HUD。
 *
 * <p>固定显示为独立横条，默认位于左下角；坐标/尺寸/文字均可配置。
 * {@code hudX} 是距离屏幕左边的像素，{@code hudY} 是横条底边距离屏幕底部的像素。
 */
@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID,
        bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class HisouHudHandler {

    private static final int BACKGROUND = 0xCC160B0B;
    private static final int BORDER = 0xFF5A1F1F;
    private static final int FILL_START = 0xFF8E1B1B;
    private static final int FILL_END = 0xFFF2B45A;
    private static final int AWAKENING_START = 0xFF2E5D9E;
    private static final int AWAKENING_END = 0xFFFFD37A;
    private static final int TEXT = 0xFFFFE6C2;
    private static final int TEXT_VALUE = 0xFFFFFFFF;

    private HisouHudHandler() {
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        if (!event.getOverlay().id().equals(VanillaGuiOverlay.EXPERIENCE_BAR.id())) return;
        if (!HisouClientData.visible) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) return;

        GuiGraphics graphics = event.getGuiGraphics();
        Font font = minecraft.font;
        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();

        int barWidth = Math.max(1, Math.min(Config.HISOU_HUD_WIDTH.get(), screenWidth));
        int barHeight = Math.max(1, Math.min(Config.HISOU_HUD_HEIGHT.get(), screenHeight));
        int x = Math.max(0, Math.min(Config.HISOU_HUD_X.get(), screenWidth - barWidth));
        int y = screenHeight - Config.HISOU_HUD_Y.get() - barHeight;
        y = Math.max(0, Math.min(y, screenHeight - barHeight));

        int max = Math.max(1, HisouClientData.max);
        int value = Math.max(0, Math.min(max, HisouClientData.temperament));
        float ratio = (float) value / (float) max;

        boolean showAwakening = Config.HISOU_HUD_SHOW_AWAKENING.get()
                && HisouClientData.awakeningTicks > 0;
        int fillStart = showAwakening ? AWAKENING_START : FILL_START;
        int fillEnd = showAwakening ? AWAKENING_END : FILL_END;

        graphics.fill(x - 1, y - 1, x + barWidth + 1, y + barHeight + 1, BACKGROUND);
        graphics.fill(x - 1, y - 1, x + barWidth + 1, y, BORDER);
        graphics.fill(x - 1, y + barHeight, x + barWidth + 1, y + barHeight + 1, BORDER);

        int filled = Math.round(barWidth * ratio);
        if (filled > 0) {
            graphics.fillGradient(x, y, x + filled, y + barHeight, fillStart, fillEnd);
        }
        drawThresholds(graphics, x, y, barWidth, barHeight);

        String label = Config.HISOU_HUD_SHOW_TEXT.get()
                ? Component.translatable("hud.kogasa_addiction.hisou").getString()
                : "";
        StringBuilder valueText = new StringBuilder();
        if (Config.HISOU_HUD_SHOW_CURRENT.get()) valueText.append(value);
        if (Config.HISOU_HUD_SHOW_CURRENT.get() && Config.HISOU_HUD_SHOW_MAX.get()) {
            valueText.append(" / ");
        }
        if (Config.HISOU_HUD_SHOW_MAX.get()) valueText.append(max);

        String leftText = label;
        if (!valueText.isEmpty()) {
            if (!leftText.isEmpty()) leftText += " ";
            leftText += valueText;
        }

        int textY = y - font.lineHeight - 2;
        if (textY < 0) textY = 0;
        if (!leftText.isEmpty()) {
            graphics.drawString(font, leftText, x, textY, TEXT, true);
        }
        if (showAwakening) {
            String status = Component.translatable(
                    "hud.kogasa_addiction.hisou.awakening",
                    Math.max(1, (HisouClientData.awakeningTicks + 19) / 20)).getString();
            int statusWidth = font.width(status);
            int statusX = x + font.width(leftText) + 6;
            // 紧跟在气质文字后面，避免跑到横条最右侧；空间不足时才换行。
            if (statusX + statusWidth <= screenWidth - 2) {
                graphics.drawString(font, status, statusX, textY, TEXT_VALUE, true);
            } else {
                int fallbackY = textY - font.lineHeight - 1;
                if (fallbackY < 0) fallbackY = textY;
                graphics.drawString(font, status,
                        Math.max(0, x + barWidth - statusWidth), fallbackY, TEXT_VALUE, true);
            }
        }
    }

    private static void drawThresholds(GuiGraphics graphics, int x, int y, int width, int height) {
        for (int percent : new int[]{25, 50, 80}) {
            int tx = x + Math.round(width * percent / 100.0F);
            graphics.fill(tx, y, tx + 1, y + height, 0xAA2A1114);
        }
        int end = x + width;
        graphics.fill(end - 1, y, end, y + height, 0xAAFFD37A);
    }
}
