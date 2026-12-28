package net.kogasachan.kogasa_addiction.recipe;

import net.kogasachan.kogasa_addiction.Config;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 深寒冻炉的冰雪燃料。数值全部可在公共配置的 deepFreeze 段中调整。
 */
public final class DeepFreezeFuels {

    private DeepFreezeFuels() {
    }

    public static int getBurnTime(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        if (stack.is(Items.SNOWBALL)) return Config.DEEP_FREEZE_SNOWBALL_BURN_TIME.get();
        if (stack.is(Items.SNOW_BLOCK)) return Config.DEEP_FREEZE_SNOW_BLOCK_BURN_TIME.get();
        if (stack.is(Items.ICE)) return Config.DEEP_FREEZE_ICE_BURN_TIME.get();
        if (stack.is(Items.PACKED_ICE)) return Config.DEEP_FREEZE_PACKED_ICE_BURN_TIME.get();
        if (stack.is(Items.BLUE_ICE)) return Config.DEEP_FREEZE_BLUE_ICE_BURN_TIME.get();
        return 0;
    }

    public static boolean isFuel(ItemStack stack) {
        return getBurnTime(stack) > 0;
    }
}
