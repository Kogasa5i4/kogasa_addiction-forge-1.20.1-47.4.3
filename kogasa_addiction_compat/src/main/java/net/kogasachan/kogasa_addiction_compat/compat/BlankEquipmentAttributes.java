package net.kogasachan.kogasa_addiction_compat.compat;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 空白装备同时继承外部模组物品类并实现 IKogasaEquipment，但它不是主模组的
 * KogasaSwordItem 等类，不会自动走 KogasaEquipmentHelper.getAttributeModifiers。
 * 这里把原生属性与 Kogasa 的成长/吸收属性合并：
 *  - 同属性只保留一条 ADDITION（合并到原生行）；
 *  - 吸收产生的新属性追加；
 *  - 非 ADDITION 的 multiplier 追加。
 */
public final class BlankEquipmentAttributes {

    private BlankEquipmentAttributes() {
    }

    public static Multimap<Attribute, AttributeModifier> merge(
            Item item, EquipmentSlot slot, ItemStack stack,
            Multimap<Attribute, AttributeModifier> nativeModifiers) {

        Map<Attribute, List<AttributeModifier>> merged = new LinkedHashMap<>();
        for (var entry : nativeModifiers.entries()) {
            merged.computeIfAbsent(entry.getKey(), key -> new ArrayList<>())
                    .add(entry.getValue());
        }

        Multimap<Attribute, AttributeModifier> kogasa =
                KogasaEquipmentHelper.getAttributeModifiers(item, slot, stack);
        boolean helperIncludesBase = item instanceof SwordItem
                || item instanceof DiggerItem
                || item instanceof TridentItem;

        for (var entry : kogasa.entries()) {
            Attribute attribute = entry.getKey();
            AttributeModifier modifier = entry.getValue();
            List<AttributeModifier> existing = merged.computeIfAbsent(
                    attribute, key -> new ArrayList<>());

            if (modifier.getOperation() == AttributeModifier.Operation.ADDITION) {
                double extra = modifier.getAmount();
                if (helperIncludesBase) {
                    // helper 返回的是“原生基础 + 成长/吸收”的总值，只取增量。
                    extra -= addition(existing);
                }
                adjustSameOperation(existing, modifier, extra);
            } else {
                adjustSameOperation(existing, modifier, modifier.getAmount());
            }
        }

        // 蓝图目标的属性在这里与原生/吸收合并，避免 mimic handler 再追加一遍。
        ItemStack target = EquipmentMimicData.getMimicStack(stack).copy();
        if (!target.isEmpty() && target.getItem() != item) {
            Multimap<Attribute, AttributeModifier> targetModifiers =
                    EquipmentMimicHandler.collectTargetModifiers(target, slot);
            // 和普通模仿装备一致：目标带攻速时替换原生攻速，而不是叠加两把剑的攻速。
            if (!targetModifiers.get(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED).isEmpty()) {
                merged.remove(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED);
            }
            for (var entry : targetModifiers.entries()) {
                Attribute attribute = entry.getKey();
                AttributeModifier modifier = entry.getValue();
                List<AttributeModifier> existing = merged.computeIfAbsent(
                        attribute, key -> new ArrayList<>());
                adjustSameOperation(existing, modifier, modifier.getAmount());
            }
        }

        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        merged.forEach((attribute, modifiers) -> modifiers.forEach(m -> builder.put(attribute, m)));
        return builder.build();
    }

    private static double addition(List<AttributeModifier> modifiers) {
        double sum = 0.0D;
        for (AttributeModifier modifier : modifiers) {
            if (modifier.getOperation() == AttributeModifier.Operation.ADDITION) {
                sum += modifier.getAmount();
            }
        }
        return sum;
    }

    private static void adjustSameOperation(List<AttributeModifier> modifiers,
                                            AttributeModifier source, double extra) {
        if (Math.abs(extra) < 1.0E-7D) return;
        AttributeModifier.Operation operation = source.getOperation();
        for (int i = 0; i < modifiers.size(); i++) {
            AttributeModifier current = modifiers.get(i);
            if (current.getOperation() == operation) {
                modifiers.set(i, new AttributeModifier(
                        current.getId(), current.getName(),
                        current.getAmount() + extra, operation));
                return;
            }
        }
        modifiers.add(new AttributeModifier(
                source.getId(), source.getName(), extra, operation));
    }
}
