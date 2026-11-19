package net.kogasachan.kogasa_addiction.item.tool;

import net.kogasachan.kogasa_addiction.item.KogasaTier;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecialization;
import net.kogasachan.kogasa_addiction.item.specialization.SpecializedKogasaEquipment;
import net.minecraft.world.item.Item;

/** 战斧：高伤害、低攻速、低挖掘速度，基础行为复制小伞斧。 */
public class KogasaBattleaxeItem extends KogasaAxeItem implements SpecializedKogasaEquipment {

    public KogasaBattleaxeItem(Item.Properties properties) {
        super(KogasaTier.INSTANCE, 6.0F, -3.2F, properties);
    }

    @Override
    public KogasaSpecialization specialization() {
        return KogasaSpecialization.BATTLEAXE;
    }
}
