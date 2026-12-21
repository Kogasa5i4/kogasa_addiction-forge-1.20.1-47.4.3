package net.kogasachan.kogasa_addiction.event.client;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.item.KogasaOrbItem;
import net.kogasachan.kogasa_addiction.item.ModItems;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 注册升级宝珠的 layer0 着色：同一个白色绿宝石贴图按词条属性 ID 生成唯一颜色。
 */
@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.MOD)
public final class KogasaOrbColorHandler {

    private KogasaOrbColorHandler() {
    }

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        KogasaOrbItem item = (KogasaOrbItem) ModItems.UPGRADE_ORB.get();
        event.register(item::getColor, item);
    }
}
