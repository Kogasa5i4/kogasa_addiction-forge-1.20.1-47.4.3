package net.kogasachan.kogasa_addiction.item.specialization;

import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/** 专业化查询入口；空栈/普通装备返回 null。 */
public final class KogasaSpecializations {

    private KogasaSpecializations() {
    }

    @Nullable
    public static KogasaSpecialization specialization(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        if (stack.getItem() instanceof SpecializedKogasaEquipment specialized) {
            return specialized.specialization();
        }
        return null;
    }

    @Nullable
    public static KogasaSpecializationProfile profile(ItemStack stack) {
        KogasaSpecialization specialization = specialization(stack);
        return specialization == null ? null : specialization.profile();
    }
}
