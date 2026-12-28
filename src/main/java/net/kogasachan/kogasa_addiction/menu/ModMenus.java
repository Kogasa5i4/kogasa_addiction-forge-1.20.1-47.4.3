package net.kogasachan.kogasa_addiction.menu;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, KogasaAddiction.MODID);

    public static final RegistryObject<MenuType<RapidFurnaceMenu>> RAPID_FURNACE =
            MENUS.register("rapid_furnace", () -> new MenuType<>(RapidFurnaceMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final RegistryObject<MenuType<DeepFreezeFurnaceMenu>> DEEP_FREEZE_FURNACE =
            MENUS.register("deep_freeze_furnace", () -> new MenuType<>(DeepFreezeFurnaceMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ModMenus() {
    }
}
