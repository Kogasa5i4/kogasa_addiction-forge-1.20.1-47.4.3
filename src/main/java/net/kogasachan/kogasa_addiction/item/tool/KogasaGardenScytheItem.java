package net.kogasachan.kogasa_addiction.item.tool;

import net.kogasachan.kogasa_addiction.item.KogasaTier;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecialization;
import net.kogasachan.kogasa_addiction.item.specialization.SpecializedKogasaEquipment;
import net.minecraft.world.item.Item;

/** 园艺镰：锄类，范围收割成熟作物并补种。 */
public class KogasaGardenScytheItem extends KogasaHoeItem implements SpecializedKogasaEquipment {

    public KogasaGardenScytheItem(Item.Properties properties) {
        super(KogasaTier.INSTANCE, 0, -3.0F, properties);
    }

    @Override
    public KogasaSpecialization specialization() {
        return KogasaSpecialization.GARDEN_SCYTHE;
    }
}
