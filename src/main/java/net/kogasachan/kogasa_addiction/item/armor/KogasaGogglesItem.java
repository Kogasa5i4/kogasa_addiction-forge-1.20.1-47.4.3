package net.kogasachan.kogasa_addiction.item.armor;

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

/** 护目镜：H 键切换永久效果。 */
public class KogasaGogglesItem extends KogasaArmorItem implements SpecializedKogasaEquipment {

    public KogasaGogglesItem(ArmorMaterial material, Properties properties) {
        super(material, Type.HELMET, properties);
    }

    @Override
    public KogasaSpecialization specialization() {
        return KogasaSpecialization.GOGGLES;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.kogasa_addiction.kogasa_goggles.effect",
                Component.translatable(KogasaArmorSettings.gogglesEffectKey(
                        KogasaArmorSettings.getKogasaGogglesEffect(stack)))));
        tooltip.add(Component.translatable("tooltip.kogasa_addiction.key.kogasa_goggles"));
    }
}
