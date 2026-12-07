package net.kogasachan.kogasa_addiction.item.specialization;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.item.ModItems;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.NotNull;

/**
 * 专业化护甲材质。
 *
 * <p>这里提供绯想天衣的静态基础值；后续套装机制与可配置数值在内容阶段接入。
 */
public final class KogasaSpecializationArmorMaterials {

    private KogasaSpecializationArmorMaterials() {
    }

    /**
     * 绯想天衣四件套。
     *
     * <p>头盔 3/2/330、胸甲 7/2/480、护腿 6/2/450、靴子 3/2/390；
     * 基础值略低于绯色金属，后续套装效果再补强度。
     */
    public static final ArmorMaterial HISOU = new ArmorMaterial() {
        @Override
        public int getDurabilityForType(ArmorItem.@NotNull Type type) {
            return switch (type) {
                case HELMET -> 330;
                case CHESTPLATE -> 480;
                case LEGGINGS -> 450;
                case BOOTS -> 390;
            };
        }

        @Override
        public int getDefenseForType(ArmorItem.@NotNull Type type) {
            return switch (type) {
                case HELMET -> 3;
                case CHESTPLATE -> 7;
                case LEGGINGS -> 6;
                case BOOTS -> 3;
            };
        }

        @Override
        public int getEnchantmentValue() {
            return 30;
        }

        @Override
        public @NotNull SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_DIAMOND;
        }

        @Override
        public @NotNull Ingredient getRepairIngredient() {
            return Ingredient.of(ModItems.TENSHI_INGOT.get());
        }

        @Override
        public @NotNull String getName() {
            return KogasaAddiction.MODID + ":hisou";
        }

        @Override
        public float getToughness() {
            return 2.0F;
        }

        @Override
        public float getKnockbackResistance() {
            return 0.1F;
        }
    };
}
