package net.kogasachan.kogasa_addiction_compat.compat;

import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.UUID;

/** 模仿装备：叠加目标装备的基础属性，并显示模仿提示。 */
@Mod.EventBusSubscriber(modid = KogasaCompatAddon.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class EquipmentMimicHandler {

    /** 采集目标装备属性时暂时跳过兼容层的“替换/叠加”，避免把目标属性再按 Kogasa 公式算一遍。 */
    private static final ThreadLocal<Boolean> COLLECTING = ThreadLocal.withInitial(() -> false);

    private EquipmentMimicHandler() {
    }

    @SubscribeEvent
    public static void onAttributeModifiers(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (!EquipmentMimicData.isMimic(stack)) return;
        ItemStack target = EquipmentMimicData.getMimicStack(stack).copy();
        if (target.isEmpty() || target.getItem() == stack.getItem()) return;

        EquipmentSlot slot = event.getSlotType();
        String targetId = EquipmentMimicData.getMimicId(stack);
        COLLECTING.set(true);
        try {
            // 标记为兼容后，目标模组自己的 ItemAttributeModifierEvent 适配器才会补上
            // TACZ/拔刀剑等动态属性；CompatAttributeHandler 由 COLLECTING 跳过。
            KogasaCompat.markCompatible(target);
            var targetModifiers = target.getAttributeModifiers(slot);
            // 攻速不能“自身基础 + 目标基础”叠加：两把剑的 -2.4 会叠成极慢攻速，
            // 表现为手抬不起来。目标带攻速时，清掉主模组原有的攻速后只保留目标攻速。
            boolean targetHasAttackSpeed = !targetModifiers.get(Attributes.ATTACK_SPEED).isEmpty();
            if (targetHasAttackSpeed) {
                for (AttributeModifier old : new ArrayList<>(
                        event.getModifiers().get(Attributes.ATTACK_SPEED))) {
                    event.removeModifier(Attributes.ATTACK_SPEED, old);
                }
            }
            for (var entry : targetModifiers.entries()) {
                Attribute attribute = entry.getKey();
                AttributeModifier original = entry.getValue();
                ResourceLocation attrId = ForgeRegistries.ATTRIBUTES.getKey(attribute);
                String key = "kogasa_mimic:" + targetId + ":" + attrId + ":" + original.getId();
                UUID uuid = UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
                event.addModifier(attribute, new AttributeModifier(
                        uuid, "Kogasa mimic " + targetId, original.getAmount(), original.getOperation()));
            }
        } finally {
            COLLECTING.remove();
        }
    }

    public static boolean isCollecting() {
        return COLLECTING.get();
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!EquipmentMimicData.isMimic(stack)) return;
        ItemStack target = EquipmentMimicData.getMimicStack(stack);
        if (target.isEmpty()) return;
        event.getToolTip().add(net.minecraft.network.chat.Component.translatable(
                        "tooltip.kogasa_addiction_compat.mimic",
                        target.getHoverName())
                .withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
    }
}
