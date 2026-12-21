package net.kogasachan.kogasa_addiction_compat;

import net.kogasachan.kogasa_addiction.util.KogasaEquipmentHelper;
import net.kogasachan.kogasa_addiction_compat.compat.*;
import net.kogasachan.kogasa_addiction_compat.compat.recipe.CompatRecipes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Kogasa Addiction: Compat —— 兼容附属。
 *
 * <p>目前提供两层内容：
 * <ul>
 *   <li><b>兼容层</b>（{@code compat} 包）：配置总开关默认关闭，关闭时只对本模组原生装备
 *       （含空白装备）与蓝图模仿产物生效；开启后标签/额外判定过的非本模组工具武器也能吃
 *       成长、强化、封印等数值机制（属性通过 Forge 的 {@code ItemAttributeModifierEvent} 接管）；</li>
 *   <li><b>彩虹内容</b>：彩虹矿石/水晶的熔岩转化等既有功能。</li>
 * </ul>
 */
@Mod(KogasaCompatAddon.MODID)
public final class KogasaCompatAddon {

    public static final String MODID = "kogasa_addiction_compat";

    /**
     * 使用 Forge 的构造器注入（1.20.1 支持单参数 {@link FMLJavaModLoadingContext}），
     * 避免调用已标记为移除的 {@code FMLJavaModLoadingContext.get()} / {@code ModLoadingContext.get()}。
     */
    public KogasaCompatAddon(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();

        // 把“兼容物品”接入主模组的统一装备判定（主模组侧只保留一个注册点，逻辑仍在 compat 包）
        KogasaEquipmentHelper.registerEquipmentPredicate(KogasaCompat::isCompatible);
        KogasaEquipmentHelper.registerReinforcementMatcher(
                net.kogasachan.kogasa_addiction_compat.compat.MagicMimicCompat::matchesStaffMaterial);
        // genericEquipment 配置列表（默认含灾变与幻想乡遗物的冈格尼尔/莱瓦汀）里的武器，
        // 即使不是 SwordItem 也没打 minecraft:swords 标签，也可以作为剑/斧/飞刀的强化材料。
        KogasaEquipmentHelper.registerReinforcementMatcher(
                net.kogasachan.kogasa_addiction_compat.compat.CompatGenericEquipment::matchesConfiguredMaterial);
        if (net.minecraftforge.fml.ModList.get().isLoaded("slashblade")) {
            SlashBladeCompat.register();
        }
        if (net.minecraftforge.fml.ModList.get().isLoaded("tacz")) {
            net.kogasachan.kogasa_addiction_compat.compat.tacz.TaczCompat.register();
            net.kogasachan.kogasa_addiction_compat.compat.tacz.TaczEventHandler.register();
        }

        net.minecraftforge.common.crafting.CraftingHelper.register(
                DisplayNbtIngredient.ID, DisplayNbtIngredient.SERIALIZER);
        // 接入主模组的 /kogasa config（路径前缀 compat:）
        net.kogasachan.kogasa_addiction.command.KogasaConfigCommands.registerExternalConfig(
                "compat", CompatConfig.SPEC, CompatConfigEntries::values);

        CompatRegistry.register(modBus);
        CompatRecipes.register(modBus);
        BlankEquipmentItems.register(modBus);
        context.registerConfig(ModConfig.Type.COMMON, CompatConfig.SPEC,
                "kogasa_addiction_compat-common-" + CompatConfig.CONFIG_VERSION + ".toml");

        modBus.addListener(this::onBuildCreativeTabs);
    }

    private void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(CompatRegistry.RAINBOW_CRYSTAL.get());
            event.accept(CompatRegistry.EQUIPMENT_BLUEPRINT.get());
        } else if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(CompatRegistry.RAINBOW_ORE_ITEM.get());
        } else if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            acceptBlank(event, BlankEquipmentItems.BLANK_GUN);
            acceptBlank(event, BlankEquipmentItems.BLANK_SLASHBLADE);
            acceptBlank(event, BlankEquipmentItems.BLANK_STAFF);
            acceptBlank(event, BlankEquipmentItems.BLANK_SPELLBOOK);
        }
    }

    private static void acceptBlank(BuildCreativeModeTabContentsEvent event,
                                    net.minecraftforge.registries.RegistryObject<net.minecraft.world.item.Item> item) {
        if (BlankEquipmentItems.present(item)) {
            event.accept(item.get().getDefaultInstance());
        }
    }
}
