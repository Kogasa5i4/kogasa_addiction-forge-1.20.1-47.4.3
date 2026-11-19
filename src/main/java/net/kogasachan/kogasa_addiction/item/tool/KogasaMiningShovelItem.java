package net.kogasachan.kogasa_addiction.item.tool;

import net.kogasachan.kogasa_addiction.item.KogasaTier;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecialization;
import net.kogasachan.kogasa_addiction.item.specialization.SpecializedKogasaEquipment;
import net.minecraft.world.item.Item;

/** 采掘铲：锹类范围挖掘。 */
public class KogasaMiningShovelItem extends KogasaShovelItem implements SpecializedKogasaEquipment {

    public KogasaMiningShovelItem(Item.Properties properties) {
        super(KogasaTier.INSTANCE, 1.5F, -3.0F, properties);
    }

    @Override
    public KogasaSpecialization specialization() {
        return KogasaSpecialization.MINING_SHOVEL;
    }
}
