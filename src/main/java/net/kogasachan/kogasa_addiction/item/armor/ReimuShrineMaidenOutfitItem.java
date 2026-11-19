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

/** 长裤：J 键开关飞行。 */
public class ReimuShrineMaidenOutfitItem extends KogasaArmorItem implements SpecializedKogasaEquipment {

    public ReimuShrineMaidenOutfitItem(ArmorMaterial material, Properties properties) {
        super(material, Type.LEGGINGS, properties);
    }

    @Override
    public KogasaSpecialization specialization() {
        return KogasaSpecialization.PANTS;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.kogasa_addiction.reimu_shrine_maiden_outfit.flight",
                Component.translatable(KogasaArmorSettings.isOutfitFlight(stack)
                        ? "tooltip.kogasa_addiction.on" : "tooltip.kogasa_addiction.off")));
        tooltip.add(Component.translatable("tooltip.kogasa_addiction.key.reimu_shrine_maiden_outfit"));
    }
}
