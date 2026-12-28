package net.kogasachan.kogasa_addiction.client.gui;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.menu.DeepFreezeFurnaceMenu;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.recipebook.SmeltingRecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * 深寒冻炉界面：沿用原版熔炉的布局逻辑，仅使用蓝色火焰的自定义贴图。
 */
public class DeepFreezeFurnaceScreen extends AbstractFurnaceScreen<DeepFreezeFurnaceMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(KogasaAddiction.MODID, "textures/gui/container/deep_freeze_furnace.png");

    public DeepFreezeFurnaceScreen(DeepFreezeFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, new SmeltingRecipeBookComponent(), inventory, title, TEXTURE);
    }
}
