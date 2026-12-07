package net.kogasachan.kogasa_addiction_compat.compat;

import net.kogasachan.kogasa_addiction_compat.compat.SlashBladeCompat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** 把目标拔刀剑的 bladeState 复制到模仿装备根部。 */
public final class SlashBladeMimicCompat {

    private SlashBladeMimicCompat() {
    }

    public static void copyBladeData(ItemStack mimic, ItemStack target) {
        if (mimic.isEmpty() || target.isEmpty() || !SlashBladeCompat.isSlashBlade(target)) return;
        CompoundTag source = target.getTag();
        if (source == null) return;
        CompoundTag dest = mimic.getOrCreateTag();
        CompoundTag bladeState = source.getCompound("bladeState");
        if (!bladeState.isEmpty()) {
            dest.put("bladeState", bladeState.copy());
        }
    }
}
