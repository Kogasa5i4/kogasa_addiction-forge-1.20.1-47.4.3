package net.kogasachan.kogasa_addiction_compat.compat.magic;

import com.google.common.collect.Multimap;
import io.redspace.ironsspellbooks.item.SpellBook;
import net.kogasachan.kogasa_addiction.item.IKogasaEquipment;
import net.kogasachan.kogasa_addiction_compat.compat.BlankEquipmentAttributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 空白之书：直接继承 Iron's Spells 的 SpellBook。
 * 默认使用“初学者日志”（copper_spell_book）的 5 个法术槽与无额外属性。
 *
 * <p>不能在构造期读取 ItemRegistry：附属的 RegisterEvent 可能早于 ISS 的物品注册。
 */
public class BlankSpellbookItem extends SpellBook implements IKogasaEquipment {

    public BlankSpellbookItem() {
        super(5, new Item.Properties().stacksTo(1));
    }
    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(
            EquipmentSlot slot, ItemStack stack) {
        return BlankEquipmentAttributes.merge(this, slot, stack,
                super.getAttributeModifiers(slot, stack));
    }

}
