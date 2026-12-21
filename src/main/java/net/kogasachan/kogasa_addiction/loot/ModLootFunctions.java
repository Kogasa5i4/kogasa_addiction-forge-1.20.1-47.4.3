package net.kogasachan.kogasa_addiction.loot;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 本模组所有战利品函数的统一注册入口。
 */
public final class ModLootFunctions {

    public static final DeferredRegister<LootItemFunctionType> LOOT_FUNCTION_TYPES =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, KogasaAddiction.MODID);

    public static final RegistryObject<LootItemFunctionType> LOCKED_EQUIPMENT =
            LOOT_FUNCTION_TYPES.register("locked_equipment",
                    () -> new LootItemFunctionType(new KogasaLockedEquipmentFunction.Serializer()));

    public static final RegistryObject<LootItemFunctionType> UPGRADE_ORB =
            LOOT_FUNCTION_TYPES.register("upgrade_orb",
                    () -> new LootItemFunctionType(new KogasaUpgradeOrbFunction.Serializer()));

    private ModLootFunctions() {
    }
}
