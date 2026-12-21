package net.kogasachan.kogasa_addiction.event.common;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.loot.KogasaUpgradeOrbFunction;
import net.kogasachan.kogasa_addiction.util.KogasaOrbs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

/**
 * 升级宝珠的世界获取：箱子 20%，钓鱼 5%，玩家击杀生物额外 5%。
 *
 * <p>箱子按 LootTableLoadEvent 对所有路径包含 chest/treasure 的战利品表追加一个独立池；
 * 原版钓鱼的 {@code gameplay/fishing} 表也追加独立池（不影响现有鱼获/垃圾池）；
 * 生物掉落直接向 LivingDropsEvent 的额外掉落集合添加 ItemEntity，不使用抢夺等级。
 */
@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class KogasaOrbLootHandler {

    private static final float CHEST_CHANCE = 0.20F;
    private static final float OTHER_CHANCE = 0.05F;
    private static final String CHEST_POOL = "kogasa_upgrade_orb_chest";
    private static final String FISHING_POOL = "kogasa_upgrade_orb_fishing";

    private KogasaOrbLootHandler() {
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        ResourceLocation name = event.getName();
        if (name == null) return;
        String path = name.getPath();
        String lower = path.toLowerCase(Locale.ROOT);

        if (lower.equals("gameplay/fishing")) {
            addOrbPool(event.getTable(), FISHING_POOL, OTHER_CHANCE);
        } else if (lower.contains("chest") || lower.contains("treasure")) {
            addOrbPool(event.getTable(), CHEST_POOL, CHEST_CHANCE);
        }
    }

    private static void addOrbPool(LootTable table, String poolName, float chance) {
        if (table.getPool(poolName) != null) return;

        LootPool.Builder pool = LootPool.lootPool()
                .name(poolName)
                .setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemRandomChanceCondition.randomChance(chance));
        // 条目物品只是占位，函数会把它替换成随机升级宝珠；原战利品池保持不变。
        pool.add(LootItem.lootTableItem(Items.STICK).apply(KogasaUpgradeOrbFunction.BUILDER));
        table.addPool(pool.build());
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim instanceof Mob)) return;
        if (victim.level().isClientSide()) return;
        // 仅玩家击杀：recentlyHit 即 lastHurtByPlayerTime > 0，再确认击杀归功于玩家类实体。
        if (!event.isRecentlyHit()) return;
        if (!(victim.getKillCredit() instanceof Player)) return;
        // 独立概率，不读取抢夺/looting 等级，也不受幸运等影响。
        if (victim.getRandom().nextFloat() >= OTHER_CHANCE) return;

        ItemStack orb = KogasaOrbs.createOrbStack(victim.getRandom());
        if (orb.isEmpty()) return;
        ItemEntity drop = new ItemEntity(victim.level(), victim.getX(), victim.getY() + 0.1D,
                victim.getZ(), orb);
        drop.setDefaultPickUpDelay();
        event.getDrops().add(drop);
    }
}
