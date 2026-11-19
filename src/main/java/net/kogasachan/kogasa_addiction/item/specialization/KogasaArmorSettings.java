package net.kogasachan.kogasa_addiction.item.specialization;

import net.kogasachan.kogasa_addiction.Config;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentData;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** 专业化护甲的可调参数。 */
public final class KogasaArmorSettings {

    private static final String ROOT = "KogasaSpecializedArmor";
    private static final String KOGASA_GOGGLES_EFFECT = "KogasaGogglesEffect";
    private static final String OUTFIT_FLIGHT = "ReimuShrineMaidenOutfitFlight";
    private static final String AYA_GETA_LEVEL = "AyaGetaLevel";

    private KogasaArmorSettings() {
    }

    public static int getKogasaGogglesEffect(ItemStack stack) {
        CompoundTag tag = tag(stack);
        int value = tag.getInt(KOGASA_GOGGLES_EFFECT);
        return Math.max(0, Math.min(5, value));
    }

    public static int cycleKogasaGogglesEffect(ItemStack stack) {
        int value = (getKogasaGogglesEffect(stack) + 1) % 6;
        setInt(stack, KOGASA_GOGGLES_EFFECT, value);
        return value;
    }

    public static String gogglesEffectKey(int index) {
        return switch (index) {
            case 1 -> "effect.minecraft.night_vision";
            case 2 -> "effect.minecraft.regeneration";
            case 3 -> "effect.minecraft.water_breathing";
            case 4 -> "effect.minecraft.luck";
            case 5 -> "effect.minecraft.strength";
            default -> "tooltip.kogasa_addiction.off";
        };
    }

    /** 斗篷最大生命：已使用强化槽 * 每槽生命；槽位满时额外加成，并受总上限限制。 */
    public static double cloakHealthBonus(ItemStack stack) {
        int usedSlots = KogasaEquipmentData.getReinforcements(stack);
        if (usedSlots <= 0) return 0.0D;

        int maxSlots = KogasaEquipmentHelper.getEffectiveMaxReinforcements(stack);
        double bonus = Math.min(usedSlots, maxSlots) * Config.MARISA_CLOAK_HEALTH_PER_SLOT.get();
        if (maxSlots > 0 && usedSlots >= maxSlots) {
            bonus += Config.MARISA_CLOAK_FULL_SLOT_BONUS.get();
        }
        return Math.min(bonus, Config.MARISA_CLOAK_MAX_HEALTH_BONUS.get());
    }

    public static boolean isOutfitFlight(ItemStack stack) {
        return tag(stack).getBoolean(OUTFIT_FLIGHT);
    }

    public static boolean toggleOutfitFlight(ItemStack stack) {
        CompoundTag root = stack.getOrCreateTag();
        CompoundTag tag = root.contains(ROOT, net.minecraft.nbt.Tag.TAG_COMPOUND)
                ? root.getCompound(ROOT) : new CompoundTag();
        boolean value = !tag.getBoolean(OUTFIT_FLIGHT);
        tag.putBoolean(OUTFIT_FLIGHT, value);
        root.put(ROOT, tag);
        stack.setTag(root);
        return value;
    }

    public static int getAyaGetaLevel(ItemStack stack) {
        CompoundTag tag = tag(stack);
        return Math.max(0, Math.min(3, tag.getInt(AYA_GETA_LEVEL)));
    }

    public static int cycleAyaGetaLevel(ItemStack stack) {
        int value = (getAyaGetaLevel(stack) + 1) % 4;
        setInt(stack, AYA_GETA_LEVEL, value);
        return value;
    }

    private static CompoundTag tag(ItemStack stack) {
        CompoundTag root = stack.getTag();
        return root == null ? new CompoundTag() : root.getCompound(ROOT);
    }

    private static void setInt(ItemStack stack, String key, int value) {
        CompoundTag root = stack.getOrCreateTag();
        CompoundTag tag = root.contains(ROOT, net.minecraft.nbt.Tag.TAG_COMPOUND)
                ? root.getCompound(ROOT) : new CompoundTag();
        tag.putInt(key, value);
        root.put(ROOT, tag);
        stack.setTag(root);
    }
}
