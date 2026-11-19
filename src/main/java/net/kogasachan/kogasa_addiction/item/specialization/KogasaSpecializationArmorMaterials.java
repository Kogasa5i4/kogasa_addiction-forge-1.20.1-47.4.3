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
 * <p>注册物品时 Config 尚未加载，因此这里只能返回静态默认值；
 * 实际可配置数值由 {@code KogasaEquipmentHelper#buildArmorModifiers} 在属性计算时读取 Config。
 */
public final class KogasaSpecializationArmorMaterials {

    private KogasaSpecializationArmorMaterials() {
    }

    private static ArmorMaterial material(String name, ArmorItem.Type piece,
                                           int defense, float toughness, float knockback) {
        return new ArmorMaterial() {
            @Override
            public int getDurabilityForType(ArmorItem.Type type) {
                return switch (type) {
                    case HELMET -> 55;
                    case CHESTPLATE -> 80;
                    case LEGGINGS -> 75;
                    case BOOTS -> 65;
                };
            }

            @Override
            public int getDefenseForType(ArmorItem.Type type) {
                return type == piece ? defense : 0;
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
                return Ingredient.of(ModItems.KOGASA_INGOT.get());
            }

            @Override
            public @NotNull String getName() {
                return KogasaAddiction.MODID + ":" + name;
            }

            @Override
            public float getToughness() {
                return toughness;
            }

            @Override
            public float getKnockbackResistance() {
                return knockback;
            }
        };
    }

    public static final ArmorMaterial GOGGLES = material(
            "kogasa_goggles", ArmorItem.Type.HELMET, 3, 1.0F, 0.0F);
    public static final ArmorMaterial CLOAK = material(
            "marisa_cloak", ArmorItem.Type.CHESTPLATE, 3, 6.0F, 0.0F);
    public static final ArmorMaterial PANTS = material(
            "reimu_shrine_maiden_outfit", ArmorItem.Type.LEGGINGS, 7, 1.0F, 1.0F);
    public static final ArmorMaterial GETA = material(
            "aya_geta", ArmorItem.Type.BOOTS, 2, 1.0F, 0.0F);
}
