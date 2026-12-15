package net.kogasachan.kogasa_addiction_compat.compat.magic;

import io.redspace.ironsspellbooks.item.SpellBook;
import net.kogasachan.kogasa_addiction.item.IKogasaEquipment;
import net.minecraft.world.item.Item;

/**
 * 空白之书：直接继承 Iron's Spells 的 SpellBook。
 * 默认使用“初学者日志”（copper_spell_book）的 5 个法术槽与无额外属性。
 *
 * <p>不能在构造期读取 ItemRegistry：附属的 RegisterEvent 可能早于 ISS 的物品注册。
 *
 * <p>属性只在作为 Curios 法术书装备时生效：由 {@code CompatCurioAttributeHandler} 监听
 * Curios 的 {@code CurioAttributeModifierEvent} 合并成长/吸收属性。这里不再重写
 * {@code getAttributeModifiers(EquipmentSlot...)}——那个入口只覆盖主手等原版装备槽，
 * 之前会让空白之书拿在手里就加属性。
 */
public class BlankSpellbookItem extends SpellBook implements IKogasaEquipment {

    public BlankSpellbookItem() {
        super(5, new Item.Properties().stacksTo(1));
    }
}
