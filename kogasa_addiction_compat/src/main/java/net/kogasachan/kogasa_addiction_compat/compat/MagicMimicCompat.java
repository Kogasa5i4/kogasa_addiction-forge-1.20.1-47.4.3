package net.kogasachan.kogasa_addiction_compat.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;

/**
 * 魔法装备模仿适配。
 *
 * <p>把目标法术书/卷轴/法杖的根 NBT 合并到 Kogasa 装备，保留 Kogasa 自身数据；
 * 通用 use/攻击委托仍使用目标堆栈，因此 ISS 卷轴、Goety 聚晶、Ars 羊皮纸等
 * 目标物品自己的施法逻辑可以继续读取完整法术数据。
 */
public final class MagicMimicCompat {

    private static final Set<String> MAGIC_NAMESPACES = Set.of(
            "irons_spellbooks", "ars_nouveau", "goety", "youkaishomecoming");

    private static final Set<String> RESERVED = Set.of(
            "KogasaMimic", "KogasaCompat", "KogasaAbilities", "KogasaEquipment",
            "KogasaArmor", "Damage", "Enchantments", "RepairCost", "display",
            "CustomModelData", "GunId", "GunDisplayId", "bladeState");

    private MagicMimicCompat() {
    }

    public static boolean isMagicTarget(ItemStack target) {
        if (target.isEmpty() || target.getTag() == null) return false;
        CompoundTag tag = target.getTag();
        if (tag.contains("irons_spellbooks:spell_container", Tag.TAG_COMPOUND)) return true;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(target.getItem());
        return id != null && MAGIC_NAMESPACES.contains(id.getNamespace());
    }

    public static void copyMagicData(ItemStack mimic, ItemStack target) {
        if (mimic.isEmpty() || target.isEmpty() || !isMagicTarget(target)) return;
        CompoundTag source = target.getTag();
        if (source == null) return;
        CompoundTag dest = mimic.getOrCreateTag();
        for (String key : source.getAllKeys()) {
            if (RESERVED.contains(key)) continue;
            Tag value = source.get(key);
            if (value != null) dest.put(key, value.copy());
        }
    }
}
