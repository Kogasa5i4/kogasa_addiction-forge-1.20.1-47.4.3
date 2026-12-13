package net.kogasachan.kogasa_addiction.util;

import net.kogasachan.kogasa_addiction.Config;
import net.kogasachan.kogasa_addiction.item.ModItems;
import net.minecraft.world.item.ItemStack;

/**
 * 咲夜飞刀损坏判定的共用逻辑。
 *
 * <p>飞刀本身没有耐久，靠“损坏骰”来消耗：远程投掷在拾取时判定，
 * 近战命中时也使用同一套概率（基础概率减去强化/成长带来的减免）。
 */
public final class SakuyaKnifeBreakLogic {

    private SakuyaKnifeBreakLogic() {
    }

    /**
     * 当前这把飞刀的损坏概率：基础概率 - (强化次数 + 成长值) × 每次降低量。
     */
    public static double breakChance(ItemStack knife) {
        int reinforcements = KogasaEquipmentData.getReinforcements(knife);
        double growth = KogasaEquipmentData.getGrowth(knife);
        double base = Config.SAKUYA_KNIFE_BASE_BREAK_CHANCE.get();
        double reduction = Config.SAKUYA_KNIFE_BREAK_REDUCTION.get();
        return Math.max(0.0D, base - (reinforcements * reduction) - (growth * reduction));
    }

    /**
     * 复制成“损坏的咲夜飞刀”，保留原飞刀的全部 NBT（强化、成长、能力等）。
     */
    public static ItemStack toBroken(ItemStack knife) {
        ItemStack broken = new ItemStack(ModItems.BROKEN_SAKUYA_KNIFE.get());
        if (knife.hasTag()) {
            broken.setTag(knife.getTag().copy());
        }
        broken.setCount(1);
        return broken;
    }
}
