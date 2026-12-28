package net.kogasachan.kogasa_addiction.client.gui;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.menu.DeepFreezeFurnaceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.recipebook.SmeltingRecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * 深寒冻炉界面：背景是左右翻转的高炉界面，进度条从右往左填充。
 */
public class DeepFreezeFurnaceScreen extends AbstractFurnaceScreen<DeepFreezeFurnaceMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(KogasaAddiction.MODID, "textures/gui/container/deep_freeze_furnace.png");

    public DeepFreezeFurnaceScreen(DeepFreezeFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, new SmeltingRecipeBookComponent(), inventory, title, TEXTURE);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = this.leftPos;
        int top = this.topPos;
        // 贴图整张做了横向翻转：176 宽的面板在翻转后的 256 宽图里位于 x=80..255。
        graphics.blit(TEXTURE, left, top, 80, 0, this.imageWidth, this.imageHeight);

        if (this.menu.isLit()) {
            int k = this.menu.getLitProgress();
            // 原版火焰区 x=56..69 经 176 宽镜像后位于 x=106..119；UV 也同样镜像。
            graphics.blit(TEXTURE, left + 106, top + 36 + 12 - k, 66, 12 - k, 14, k + 1);
        }

        int progress = this.menu.getBurnProgress();
        int filled = progress + 1; // 0..25，与原版一样最小显示 1 像素
        // 原版进度箭头区 x=79..103 镜像到 x=72..96；火焰（箭头）从右往左填充。
        graphics.blit(TEXTURE, left + 72 + (25 - filled), top + 34, 55 + (25 - filled), 14, filled, 16);
    }
}
