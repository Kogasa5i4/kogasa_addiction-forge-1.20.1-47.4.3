package net.kogasachan.kogasa_addiction_compat.compat;

import com.google.common.collect.Multimap;
import net.kogasachan.kogasa_addiction.util.KogasaAttributeGrowth;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentData;
import net.kogasachan.kogasa_addiction.util.KogasaOrbs;
import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 法术书（Iron's Spells 的 Curios 法术书槽物品）的属性入口。
 *
 * <p>空白之书和模仿出来的法术书都是 Curios 物品：它们的属性不由 Forge 的
 * {@code ItemAttributeModifierEvent} 在 MAINHAND 槽生效，而是由 Curios 在“作为法术书装备”
 * 时通过 {@link CurioAttributeModifierEvent} 收集。此前空白之书只在 {@code getAttributeModifiers
 * (EquipmentSlot...)} 里合并吸收属性，结果拿着书就加属性（主手），正确的位置反而不生效；
 * 模仿书则根本没走到任何属性入口，所以不显示强化/吸收后的属性。
 *
 * <p>本处理器和主模组 {@code KogasaEquipmentHelper.appendAbsorbedAttributes} 的口径一致：
 * 把 Curios 原属性（仅 ADDITION）与吸收的加法属性合并后，统一乘一次成长/强化倍率，
 * 再按属性上限截断；吸收的乘法属性原样追加。只处理“法术书槽”的 Kogasa 兼容物品，
 * 不动普通法术书。
 */
@Mod.EventBusSubscriber(modid = KogasaCompatAddon.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CompatCurioAttributeHandler {

    private static final String SPELLBOOK_SLOT = "spellbook";

    private CompatCurioAttributeHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onCurioAttributes(CurioAttributeModifierEvent event) {
        if (!SPELLBOOK_SLOT.equals(event.getSlotContext().identifier())) return;
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        // 空白书始终处理；模仿/白名单法术书只在确实带有 Kogasa 数据时才处理，
        // 避免把普通法术书原生 Curios 属性的运算方式改掉。
        boolean blank = BlankEquipmentItems.isBlank(stack);
        if (!blank && !(KogasaCompat.isCompatOnly(stack) && KogasaEquipmentData.hasData(stack))) {
            return;
        }

        Map<ResourceLocation, Double> absorbed = KogasaEquipmentData.getAbsorbedAttributes(stack);
        Set<ResourceLocation> ids = new LinkedHashSet<>();
        for (Attribute attribute : event.getModifiers().keySet()) {
            ResourceLocation id = ForgeRegistries.ATTRIBUTES.getKey(attribute);
            if (id != null) ids.add(id);
        }
        ids.addAll(absorbed.keySet());

        for (ResourceLocation id : ids) {
            Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(id);
            if (attribute == null) continue;

            double base = sumAddition(event.getModifiers(), attribute);
            double add = absorbed.getOrDefault(id, 0.0D);
            double growth = KogasaAttributeGrowth.multiplier(stack, id);
            double value = KogasaAttributeGrowth.applyCap(id, (base + add) * growth);
            if (value <= 0.0D) continue;

            // 只替换 ADDITION 原属性；Curios 原属性里的 MULTIPLY_BASE 等其它运算原样保留，
            // 不能把法术书自带的百分比属性弄丢。
            removeAdditions(event, attribute);
            event.addModifier(attribute, new AttributeModifier(
                    UUID.nameUUIDFromBytes(("kogasa_absorbed:" + id).getBytes(StandardCharsets.UTF_8)),
                    "Kogasa growth " + id, value, AttributeModifier.Operation.ADDITION));
        }

        for (KogasaEquipmentData.AbsorbedMultiplier entry : KogasaEquipmentData.getAbsorbedMultipliers(stack)) {
            if (entry.amount() <= 0.0D) continue;
            Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(entry.attribute());
            if (attribute == null) continue;
            // 乘法吸收同样按成长倍率线性增长，和加法属性的处理一致。
            double amount = entry.amount() * KogasaAttributeGrowth.multiplier(stack, entry.attribute());
            if (amount == 0.0D) continue;
            event.addModifier(attribute, new AttributeModifier(
                    entry.uuid(), "Kogasa absorbed multiplier " + entry.attribute(),
                    amount, entry.operation()));
        }

        // 宝珠只在 Curios 法术书槽生效，不经过主手 EquipmentSlot 的属性入口；
        // 与主模组一样在吸收属性之后作为 MULTIPLY_TOTAL 追加。
        KogasaOrbs.appendAttributeModifiers(stack, event::addModifier);
    }

    private static void removeAdditions(CurioAttributeModifierEvent event, Attribute attribute) {
        for (AttributeModifier modifier : new java.util.ArrayList<>(event.getModifiers().get(attribute))) {
            if (modifier.getOperation() == AttributeModifier.Operation.ADDITION) {
                event.removeModifier(attribute, modifier);
            }
        }
    }

    private static double sumAddition(Multimap<Attribute, AttributeModifier> modifiers,
                                      Attribute attribute) {
        double sum = 0.0D;
        for (Map.Entry<Attribute, AttributeModifier> entry : modifiers.entries()) {
            if (entry.getKey() == attribute
                    && entry.getValue().getOperation() == AttributeModifier.Operation.ADDITION) {
                sum += entry.getValue().getAmount();
            }
        }
        return sum;
    }
}
