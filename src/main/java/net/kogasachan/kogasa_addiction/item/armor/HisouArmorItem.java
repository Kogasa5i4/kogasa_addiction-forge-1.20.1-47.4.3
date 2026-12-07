package net.kogasachan.kogasa_addiction.item.armor;

import net.kogasachan.kogasa_addiction.item.KogasaArmorItem;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecialization;
import net.kogasachan.kogasa_addiction.item.specialization.SpecializedKogasaEquipment;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Locale;

/** 绯想天衣：天子与绯色金属联动的专业化四件套。 */
public class HisouArmorItem extends KogasaArmorItem implements SpecializedKogasaEquipment {

    public HisouArmorItem(ArmorMaterial material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public KogasaSpecialization specialization() {
        return KogasaSpecialization.HISOU;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.kogasa_addiction.hisou."
                        + getType().name().toLowerCase(Locale.ROOT))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.kogasa_addiction.hisou.set")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
