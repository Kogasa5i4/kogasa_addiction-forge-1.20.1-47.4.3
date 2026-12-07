package net.kogasachan.kogasa_addiction.item.armor;

import net.kogasachan.kogasa_addiction.item.KogasaArmorItem;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecialization;
import net.kogasachan.kogasa_addiction.item.specialization.SpecializedKogasaEquipment;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;

/** 绯想天衣：天子与绯色金属联动的专业化四件套。 */
public class HisouArmorItem extends KogasaArmorItem implements SpecializedKogasaEquipment {

    public HisouArmorItem(ArmorMaterial material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public KogasaSpecialization specialization() {
        return KogasaSpecialization.HISOU;
    }
}
