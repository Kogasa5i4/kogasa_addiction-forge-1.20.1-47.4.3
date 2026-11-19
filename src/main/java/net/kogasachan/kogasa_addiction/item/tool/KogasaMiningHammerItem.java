package net.kogasachan.kogasa_addiction.item.tool;

import net.kogasachan.kogasa_addiction.item.KogasaTier;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecialization;
import net.kogasachan.kogasa_addiction.item.specialization.SpecializedKogasaEquipment;
import net.minecraft.world.item.Item;

/** 采掘锤：镐类范围挖掘。 */
public class KogasaMiningHammerItem extends KogasaPickaxeItem implements SpecializedKogasaEquipment {

    public KogasaMiningHammerItem(Item.Properties properties) {
        super(KogasaTier.INSTANCE, 1, -2.8F, properties);
    }

    @Override
    public KogasaSpecialization specialization() {
        return KogasaSpecialization.MINING_HAMMER;
    }
}
