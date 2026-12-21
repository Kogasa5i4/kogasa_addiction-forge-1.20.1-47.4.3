package net.kogasachan.kogasa_addiction.item;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.util.KogasaOrbs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 本模组自己的创造模式物品栏。升级宝珠因为每种词条都带不同 NBT，不放进原版材料栏，
 * 而是集中到专属栏；栏内列出每个玩家可获属性 × 四种稀有度（取该档最大百分点）。
 */
public final class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, KogasaAddiction.MODID);

    public static final RegistryObject<CreativeModeTab> UPGRADE_ORBS =
            CREATIVE_MODE_TABS.register("upgrade_orbs", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.kogasa_addiction.upgrade_orbs"))
                    .icon(() -> new ItemStack(ModItems.UPGRADE_ORB.get()))
                    .displayItems((parameters, output) -> KogasaOrbs.fillCreativeTab(output))
                    .build());

    private ModCreativeTabs() {
    }
}
