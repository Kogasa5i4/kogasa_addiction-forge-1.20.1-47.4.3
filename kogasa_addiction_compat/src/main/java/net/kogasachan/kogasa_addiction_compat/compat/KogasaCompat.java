package net.kogasachan.kogasa_addiction_compat.compat;

import net.kogasachan.kogasa_addiction.ability.KogasaAbilityData;
import net.kogasachan.kogasa_addiction.item.IKogasaEquipment;
import net.kogasachan.kogasa_addiction.item.kind.KogasaEquipmentKinds;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentData;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentHelper;
import net.kogasachan.kogasa_addiction.util.KogasaIdListMatcher;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * 兼容层判定入口。
 *
 * <p>兼容物品的三种来源：
 * <ol>
 *   <li>本模组装备（{@link IKogasaEquipment}）；</li>
 *   <li>被彩虹水晶“结合”过、带标记 NBT 的物品；</li>
 *   <li>数据包里 {@code #kogasa_addiction_compat:compatible} 标签内的物品。</li>
 * </ol>
 * 外部物品还要求配置总开关开启（默认关闭）；本模组原生装备（含空白装备）不受此开关影响。
 */
public final class KogasaCompat {

    /**
     * 物品根标签上的兼容标记（boolean）
     */
    public static final String MARKER_KEY = "KogasaCompat";

    private KogasaCompat() {
    }

    /**
     * 兼容总开关。配置还没加载时（游戏启动早期、物品注册阶段）安全地返回 false，
     * 避免在 {@code ItemStack#getMaxDamage} 之类的早期调用里炸掉。
     */
    private static final List<Predicate<ItemStack>> EXTRA_COMPATIBILITY = new ArrayList<>();
    /**
     * 只允许彩虹水晶结合、但不自动兼容的装备（例如 TaCZ 枪械）。
     */
    private static final List<Predicate<ItemStack>> COMBINABLE_PREDICATES = new ArrayList<>();

    /**
     * 附属注册“可被彩虹水晶结合”的判定；不会自动变成兼容物品。
     */
    public static void registerCombinablePredicate(Predicate<ItemStack> predicate) {
        if (predicate != null) COMBINABLE_PREDICATES.add(predicate);
    }

    /** 附属注册额外的“自动兼容”判定（例如 SlashBlade 的 bladeState）。 */
    public static void registerCompatibilityPredicate(Predicate<ItemStack> predicate) {
        if (predicate != null) EXTRA_COMPATIBILITY.add(predicate);
    }

    public static boolean isEnabled() {
        try {
            return CompatConfig.SPEC.isLoaded() && CompatConfig.ENABLE_COMPAT.get();
        } catch (RuntimeException ex) {
            return false;
        }
    }

    /**
     * 是否应用本模组机制（本模组装备也返回 true，但总开关关闭时一律 false）
     */
    public static boolean isCompatible(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        // 本模组原生装备（包括条件注册的空白装备）不受兼容总开关影响。
        if (stack.getItem() instanceof IKogasaEquipment) {
            return true;
        }
        if (!isEnabled()) {
            return false;
        }
        for (Predicate<ItemStack> predicate : EXTRA_COMPATIBILITY) {
            try {
                if (predicate.test(stack)) return true;
            } catch (RuntimeException ignored) {
                // 可选模组状态异常时忽略
            }
        }
        return hasMarker(stack) || stack.is(CompatTags.COMPATIBLE);
    }

    /**
     * 是否需要“通用兼容”处理（即：兼容但不是 {@link IKogasaEquipment}）。
     * 属性/耐久事件只处理这一批，避免和本模组物品自身的重写重复。
     */
    public static boolean isCompatOnly(ItemStack stack) {
        return isCompatible(stack) && !(stack.getItem() instanceof IKogasaEquipment);
    }

    /**
     * 彩虹水晶可以结合的目标边界。
     *
     * <p>只接受“装备型”物品：原版武器/工具/弓弩、带攻击属性或挖掘速度的物品、
     * 有耐久的可损坏物品，或 genericEquipment 列表内明确放行的物品。
     * 水桶/方块/食物等没有耐久也没有装备属性的物品会被拒绝；护甲、Curios 以及
     * genericEquipment 列表中的装备可结合。
     */
    public static boolean canCombine(ItemStack stack) {
        if (stack.isEmpty() || !isEnabled()) {
            return false;
        }
        for (Predicate<ItemStack> predicate : COMBINABLE_PREDICATES) {
            try {
                if (predicate.test(stack)) return true;
            } catch (RuntimeException ignored) {
            }
        }

        if (stack.getItem() instanceof IKogasaEquipment || hasMarker(stack)) {
            return false;
        }
        // 能进护甲槽的物品（含非 ArmorItem 的自定义护甲）也允许结合
        if (KogasaEquipmentHelper.getArmorEquipmentSlot(stack) != null) {
            return true;
        }

        // 法术书/戒指等 Curios 装备没有耐久、没有攻击属性，必须单独放行。
        if (ModList.get().isLoaded("curios") && CuriosApi.getCurio(stack).isPresent()) {
            return true;
        }

        if (KogasaEquipmentKinds.of(stack) != null) {
            return true;
        }
        if (stack.getMaxDamage() > 0) {
            return true;
        }
        if (KogasaEquipmentHelper.getAttributeAttackDamageBase(stack) != 0.0D
                || KogasaEquipmentHelper.getAttributeAttackSpeedBase(stack) != 0.0D) {
            return true;
        }
        if (stack.getDestroySpeed(Blocks.STONE.defaultBlockState()) > 1.0F
                || stack.getDestroySpeed(Blocks.DIRT.defaultBlockState()) > 1.0F
                || stack.getDestroySpeed(Blocks.OAK_LOG.defaultBlockState()) > 1.0F) {
            return true;
        }

        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return KogasaIdListMatcher.matches(id, CompatConfig.GENERIC_EQUIPMENT.get());
    }

    public static boolean hasMarker(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(MARKER_KEY);
    }

    /**
     * 给物品打上兼容标记（彩虹水晶结合时调用）
     */
    public static void markCompatible(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        stack.getOrCreateTag().putBoolean(MARKER_KEY, true);
    }

    /**
     * 这件非本模组物品上是否有本模组添加的数据（标记/强化/成长/能力/弹药）。
     */
    public static boolean hasKogasaData(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return hasMarker(stack)
                || KogasaEquipmentData.hasData(stack)
                || KogasaAbilityData.hasData(stack);
    }

    /**
     * 删除本模组给非本模组物品添加的全部 NBT（恢复原始状态）。
     */
    public static void clearAddedData(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            tag.remove(MARKER_KEY);
            if (tag.isEmpty()) {
                stack.setTag(null);
            }
        }
        KogasaEquipmentData.clearAll(stack);
        KogasaAbilityData.clearAllData(stack);
    }
}
