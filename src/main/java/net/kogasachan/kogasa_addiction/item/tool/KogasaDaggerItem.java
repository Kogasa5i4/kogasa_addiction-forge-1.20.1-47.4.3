package net.kogasachan.kogasa_addiction.item.tool;

import net.kogasachan.kogasa_addiction.item.KogasaTier;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecialization;
import net.kogasachan.kogasa_addiction.item.specialization.SpecializedKogasaEquipment;
import net.minecraft.world.item.Item;

/**
 * 匕首：基础行为完全复制小伞剑，只是专业化数值不同。
 *
 * <p>数值修正由 {@code KogasaEquipmentHelper} 统一读取，避免只改构造器后
 * 被 helper 里的剑类型硬编码覆盖。
 */
public class KogasaDaggerItem extends KogasaSwordItem implements SpecializedKogasaEquipment {

    public KogasaDaggerItem(Item.Properties properties) {
        super(KogasaTier.INSTANCE, 3, -2.4F, properties);
    }

    @Override
    public KogasaSpecialization specialization() {
        return KogasaSpecialization.DAGGER;
    }
}
