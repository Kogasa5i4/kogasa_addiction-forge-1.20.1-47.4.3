package net.kogasachan.kogasa_addiction_compat.compat;

import net.kogasachan.kogasa_addiction.item.IKogasaEquipment;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * 兼容层判定入口。
 *
 * <p>兼容物品的来源：
 * <ol>
 *   <li>本模组装备（{@link IKogasaEquipment}）；</li>
 *   <li>带 {@link #MARKER_KEY} 标记的物品——现在由蓝图模仿产出时写入，
 *       不受兼容总开关控制；</li>
 *   <li>数据包里 {@code #kogasa_addiction_compat:compatible} 标签内的物品，
 *       以及附属注册的额外判定（例如 SlashBlade 的 bladeState）。</li>
 * </ol>
 * 外部物品（标签/额外判定）仍要求配置总开关开启（默认关闭）。
 */
public final class KogasaCompat {

    /**
     * 物品根标签上的兼容标记（boolean）。模仿产物一定会带。
     */
    public static final String MARKER_KEY = "KogasaCompat";

    private KogasaCompat() {
    }

    /**
     * 附属注册额外的“自动兼容”判定（例如 SlashBlade 的 bladeState）。
     */
    private static final List<Predicate<ItemStack>> EXTRA_COMPATIBILITY = new ArrayList<>();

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
     * 是否应用本模组机制（本模组装备也返回 true）。
     *
     * <p>模仿产物（带兼容标记）始终生效，不受兼容总开关影响——它是铁砧上
     * 明确制作出来的装备，不应该因为默认关闭的开关而失效。
     */
    public static boolean isCompatible(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        // 本模组原生装备（包括条件注册的空白装备）不受兼容总开关影响。
        if (stack.getItem() instanceof IKogasaEquipment) {
            return true;
        }
        // 蓝图模仿产物：标记即生效。
        if (hasMarker(stack)) {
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
        return stack.is(CompatTags.COMPATIBLE);
    }

    /**
     * 是否需要“通用兼容”处理（即：兼容但不是 {@link IKogasaEquipment}）。
     * 属性/耐久事件只处理这一批，避免和本模组物品自身的重写重复。
     */
    public static boolean isCompatOnly(ItemStack stack) {
        return isCompatible(stack) && !(stack.getItem() instanceof IKogasaEquipment);
    }

    public static boolean hasMarker(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(MARKER_KEY);
    }

    /**
     * 给物品打上兼容标记（模仿产出时调用）。
     */
    public static void markCompatible(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        stack.getOrCreateTag().putBoolean(MARKER_KEY, true);
    }
}
