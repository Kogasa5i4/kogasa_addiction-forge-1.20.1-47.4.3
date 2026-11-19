package net.kogasachan.kogasa_addiction.event.client;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.client.KeyInit;
import net.kogasachan.kogasa_addiction.network.ArmorAdjustPacket;
import net.kogasachan.kogasa_addiction.network.PacketHandler;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** H/J/K：只调整已穿戴的对应护甲。 */
@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID,
        bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class KogasaArmorKeyHandler {

    private KogasaArmorKeyHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        // 容器界面内由 ScreenEvent 处理，避免与界面按键重复。
        if (Minecraft.getInstance().screen != null) return;
        while (KeyInit.ARMOR_HELMET_KEY.consumeClick()) send(0);
        while (KeyInit.ARMOR_LEGGINGS_KEY.consumeClick()) send(1);
        while (KeyInit.ARMOR_BOOTS_KEY.consumeClick()) send(2);
    }

    private static void send(int action) {
        PacketHandler.INSTANCE.sendToServer(new ArmorAdjustPacket(action, -1, -1));
    }
}
