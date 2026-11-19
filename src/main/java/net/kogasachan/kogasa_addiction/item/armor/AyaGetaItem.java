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

/** 木屐：K 键循环跳跃/台阶档位。 */
public class AyaGetaItem extends KogasaArmorItem implements SpecializedKogasaEquipment {

    public AyaGetaItem(ArmorMaterial material, Properties properties) {
        super(material, Type.BOOTS, properties);
    }

    @Override
    public KogasaSpecialization specialization() {
        return KogasaSpecialization.GETA;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        int stage = KogasaArmorSettings.getAyaGetaLevel(stack);
        tooltip.add(Component.translatable("tooltip.kogasa_addiction.aya_geta.level",
                stage == 0 ? Component.translatable("tooltip.kogasa_addiction.off")
                        : Component.literal(String.valueOf(stage))));
        double step = 1.0D + Config.AYA_GETA_STEP_PER_LEVEL.get() * stage;
        tooltip.add(Component.translatable("tooltip.kogasa_addiction.aya_geta.step",
                String.format("%.1f", step)));
        tooltip.add(Component.translatable("tooltip.kogasa_addiction.key.aya_geta"));
    }
}
