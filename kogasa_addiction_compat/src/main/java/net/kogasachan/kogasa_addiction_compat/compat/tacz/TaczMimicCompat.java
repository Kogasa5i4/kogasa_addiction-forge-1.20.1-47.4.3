package net.kogasachan.kogasa_addiction_compat.compat.tacz;

import net.kogasachan.kogasa_addiction_compat.compat.EquipmentMimicData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

/**
 * TACZ 模仿装备桥接。
 *
 * <p>Kogasa 装备保留自己的物品 ID，但把目标枪械的 GunId、弹药、附件等根 NBT
 * 合并到自身；同时由 {@code TaczIGunMixin} 让 IGun 查询把模仿装备识别为目标枪械。
 */
public final class TaczMimicCompat {

    private static final Set<String> RESERVED = Set.of(
            "KogasaMimic", "KogasaCompat", "KogasaAbilities", "KogasaEquipment",
            "KogasaArmor", "Damage", "Enchantments", "RepairCost", "display", "CustomModelData");

    private TaczMimicCompat() {
    }

    public static void copyGunData(ItemStack mimic, ItemStack target) {
        if (mimic.isEmpty() || target.isEmpty()) return;
        CompoundTag source = target.getTag();
        if (source == null) return;
        CompoundTag dest = mimic.getOrCreateTag();
        for (String key : source.getAllKeys()) {
            if (RESERVED.contains(key)) continue;
            Tag value = source.get(key);
            if (value != null) dest.put(key, value.copy());
        }
    }

    public static boolean isMimicGun(ItemStack stack) {
        if (!EquipmentMimicData.isMimic(stack)) return false;
        ItemStack target = EquipmentMimicData.getMimicStack(stack);
        return !target.isEmpty() && TaczCompat.isGun(target);
    }
}
