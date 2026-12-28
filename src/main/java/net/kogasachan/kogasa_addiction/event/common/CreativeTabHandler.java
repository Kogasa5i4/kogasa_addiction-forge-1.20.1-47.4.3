package net.kogasachan.kogasa_addiction.event.common;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.block.ModBlocks;
import net.kogasachan.kogasa_addiction.item.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CreativeTabHandler {

    @SubscribeEvent
    public static void onBuildTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.KOGASA_INGOT);
            event.accept(ModItems.AYA_INGOT);
            event.accept(ModItems.CIRNO_INGOT);
            event.accept(ModItems.KOISHI_INGOT);
            event.accept(ModItems.TENSHI_INGOT);
            event.accept(ModItems.SAKUYA_INGOT);
            event.accept(ModItems.REIMU_INGOT);
            event.accept(ModItems.MARISA_INGOT);
        }
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ModItems.PEACH_SODA);
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.KOGASA_SWORD);
            event.accept(ModItems.KOGASA_DAGGER);
            event.accept(ModItems.KOGASA_AXE);
            event.accept(ModItems.KOGASA_BATTLEAXE);
            event.accept(ModItems.TENSHI_HELMET);
            event.accept(ModItems.TENSHI_CHESTPLATE);
            event.accept(ModItems.TENSHI_LEGGINGS);
            event.accept(ModItems.TENSHI_BOOTS);
            event.accept(ModItems.HISOU_HELMET);
            event.accept(ModItems.HISOU_CHESTPLATE);
            event.accept(ModItems.HISOU_LEGGINGS);
            event.accept(ModItems.HISOU_BOOTS);
            event.accept(ModItems.AYA_BOW);
            event.accept(ModItems.AYA_CROSSBOW);
            event.accept(ModItems.AYA_ARROW);
            event.accept(ModItems.SAKUYA_KNIFE);
            event.accept(ModItems.BROKEN_SAKUYA_KNIFE);
        }
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(ModBlocks.ARTISAN_ANVIL_ITEM);
            event.accept(ModBlocks.RAPID_FURNACE_ITEM);
            event.accept(ModBlocks.DEEP_FREEZE_FURNACE_ITEM);
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.KOGASA_PICKAXE);
            event.accept(ModItems.KOGASA_AXE);
            event.accept(ModItems.KOGASA_SHOVEL);
            event.accept(ModItems.KOGASA_HOE);
            event.accept(ModItems.KOGASA_BATTLEAXE);
            event.accept(ModItems.KOGASA_MINING_HAMMER);
            event.accept(ModItems.KOGASA_MINING_SHOVEL);
            event.accept(ModItems.KOGASA_GARDEN_SCYTHE);
            event.accept(ModItems.TIME_CAPSULE);
            // 手册靠 Patchouli 打开；没装 Patchouli 时不在创造模式物品栏里出现
            if (ModList.get().isLoaded("patchouli")) {
                event.accept(ModItems.KOGASA_MANUAL);
            }
        }
    }
}