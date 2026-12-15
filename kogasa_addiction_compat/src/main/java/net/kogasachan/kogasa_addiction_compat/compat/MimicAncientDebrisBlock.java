package net.kogasachan.kogasa_addiction_compat.compat;

import net.kogasachan.kogasa_addiction.item.ModItems;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 主世界“彩蛋”方块：外观/属性与远古残骸一致，名字带问号的斜体版本。
 *
 * <p>掉落不是远古残骸本体，而是 8 种能力锭 + 彩虹水晶共 9 种结果等概率抽取；
 * 抽取次数按钻石矿的时运公式（{@code ore_drops}）：时运 I/II/III 分别 1~2 / 1~3 / 1~4 份。
 * 精准采集只有 25% 概率掉本体，否则什么都不掉；经验按钻石矿 3~7 点。
 */
public class MimicAncientDebrisBlock extends DropExperienceBlock {

    private static final float SILK_TOUCH_DROP_CHANCE = 0.25F;

    public MimicAncientDebrisBlock(BlockBehaviour.Properties properties) {
        // 经验按钻石矿：3~7，精准采集时 DropExperienceBlock 不会给经验
        super(properties, UniformInt.of(3, 7));
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        ItemStack tool = params.getOptionalParameter(LootContextParams.TOOL);
        RandomSource random = params.getLevel().getRandom();

        if (tool != null && EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, tool) > 0) {
            // 彩蛋：精准采集只有 25% 概率掉本体，其余情况直接变空气
            return random.nextFloat() < SILK_TOUCH_DROP_CHANCE
                    ? List.of(new ItemStack(this))
                    : List.of();
        }

        int fortune = tool == null ? 0
                : EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, tool);

        // 与远古残骸/钻石矿相同的 ore_drops 公式
        int rolls = 1;
        if (fortune > 0) {
            int bonus = random.nextInt(fortune + 2) - 1;
            if (bonus < 0) bonus = 0;
            rolls = bonus + 1;
        }

        List<Item> pool = dropPool();
        Map<Item, Integer> counts = new LinkedHashMap<>();
        for (int i = 0; i < rolls; i++) {
            Item picked = pool.get(random.nextInt(pool.size()));
            counts.merge(picked, 1, Integer::sum);
        }

        List<ItemStack> drops = new ArrayList<>(counts.size());
        counts.forEach((item, count) -> drops.add(new ItemStack(item, count)));
        return drops;
    }

    /** 8 种能力锭 + 彩虹水晶；每份掉落独立地在这 9 种结果里等概率抽一个。 */
    private static List<Item> dropPool() {
        return List.of(
                ModItems.KOGASA_INGOT.get(),
                ModItems.AYA_INGOT.get(),
                ModItems.CIRNO_INGOT.get(),
                ModItems.KOISHI_INGOT.get(),
                ModItems.TENSHI_INGOT.get(),
                ModItems.SAKUYA_INGOT.get(),
                ModItems.REIMU_INGOT.get(),
                ModItems.MARISA_INGOT.get(),
                CompatRegistry.RAINBOW_CRYSTAL.get()
        );
    }
}
