package net.kogasachan.kogasa_addiction_compat.compat.magic;

import com.google.common.collect.Multimap;
import io.redspace.ironsspellbooks.item.weapons.StaffItem;
import io.redspace.ironsspellbooks.item.weapons.StaffTier;
import net.kogasachan.kogasa_addiction.item.IKogasaEquipment;
import net.kogasachan.kogasa_addiction_compat.compat.BlankEquipmentAttributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 空白之杖：直接继承 Iron's Spells 的 StaffItem，默认使用“长者手杖”
 * （graybeard_staff）的 StaffTier 基础属性。
 */
public class BlankStaffItem extends StaffItem implements IKogasaEquipment {

    public BlankStaffItem() {
        super(new Item.Properties().stacksTo(1).fireResistant(), StaffTier.GRAYBEARD);
    }
    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(
            EquipmentSlot slot, ItemStack stack) {
        return BlankEquipmentAttributes.merge(this, slot, stack,
                super.getAttributeModifiers(slot, stack));
    }

}
