package net.kogasachan.kogasa_addiction_compat.compat;

import com.mojang.logging.LogUtils;
import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.kogasachan.kogasa_addiction_compat.compat.magic.IssBlankItems;
import net.kogasachan.kogasa_addiction_compat.compat.slashblade.SlashbladeBlankItems;
import net.kogasachan.kogasa_addiction_compat.compat.tacz.TaczBlankItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

/**
 * 默认兼容的“空白”装备。
 *
 * <p>四种物品分别直接继承 TACZ / SlashBlade / Iron's Spells 的真实物品类，
 * 因此使用对应模组自己的模型、属性、渲染器与交互逻辑。只有在对应模组存在时，
 * 才会加载并注册对应物品。
 */
public final class BlankEquipmentItems {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Item> GUNS =
            DeferredRegister.create(ForgeRegistries.ITEMS, KogasaCompatAddon.MODID);
    public static final DeferredRegister<Item> BLADES =
            DeferredRegister.create(ForgeRegistries.ITEMS, KogasaCompatAddon.MODID);
    public static final DeferredRegister<Item> STAFFS =
            DeferredRegister.create(ForgeRegistries.ITEMS, KogasaCompatAddon.MODID);
    public static final DeferredRegister<Item> SPELLBOOKS =
            DeferredRegister.create(ForgeRegistries.ITEMS, KogasaCompatAddon.MODID);

    /** 对应模组缺失时为 null；所有调用点都必须先检查。 */
    public static RegistryObject<Item> BLANK_GUN = null;
    public static RegistryObject<Item> BLANK_SLASHBLADE = null;
    public static RegistryObject<Item> BLANK_STAFF = null;
    public static RegistryObject<Item> BLANK_SPELLBOOK = null;

    private BlankEquipmentItems() {
    }

    public static void register(IEventBus modBus) {
        if (ModList.get().isLoaded("tacz")) {
            TaczBlankItems.register();
            GUNS.register(modBus);
            LOGGER.info("Registered blank compat gun (TaCZ / Glock 17)");
        }
        if (ModList.get().isLoaded("slashblade")) {
            SlashbladeBlankItems.register();
            BLADES.register(modBus);
            LOGGER.info("Registered blank compat slashblade (SlashBlade / Nameless)");
        }
        if (ModList.get().isLoaded("irons_spellbooks")) {
            IssBlankItems.register();
            STAFFS.register(modBus);
            SPELLBOOKS.register(modBus);
            LOGGER.info("Registered blank compat staff/spellbook (Iron's Spells)");
        }
    }

    public static boolean isBlank(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id != null
                && KogasaCompatAddon.MODID.equals(id.getNamespace())
                && id.getPath().startsWith("blank_");
    }

    public static boolean present(RegistryObject<Item> item) {
        return item != null && item.isPresent();
    }
}
