package net.kogasachan.kogasa_addiction.item.armor;

import net.kogasachan.kogasa_addiction.Config;
import net.kogasachan.kogasa_addiction.item.KogasaArmorItem;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaArmorSettings;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecialization;
import net.kogasachan.kogasa_addiction.item.specialization.SpecializedKogasaEquipment;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;

/** 斗篷：低护甲、高韧性，提供法强属性。 */
public class MarisaCloakItem extends KogasaArmorItem implements SpecializedKogasaEquipment {

    public MarisaCloakItem(ArmorMaterial material, Properties properties) {
        super(material, Type.CHESTPLATE, properties);
    }

    @Override
    public KogasaSpecialization specialization() {
        return KogasaSpecialization.CLOAK;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.kogasa_addiction.marisa_cloak.spell",
                String.format("%.0f%%", Config.MARISA_CLOAK_SPELL_POWER.get() * 100.0D)));
        double health = KogasaArmorSettings.cloakHealthBonus(stack);
        tooltip.add(Component.translatable("tooltip.kogasa_addiction.marisa_cloak.health",
                String.format("%.1f", health)));
    }
}
