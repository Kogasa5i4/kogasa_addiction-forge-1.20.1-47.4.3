package net.kogasachan.kogasa_addiction.event.common;

import net.kogasachan.kogasa_addiction.Config;
import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.ability.KogasaAbility;
import net.kogasachan.kogasa_addiction.ability.KogasaAbilityData;
import net.kogasachan.kogasa_addiction.item.ModItems;
import net.kogasachan.kogasa_addiction.util.KogasaAdvancementHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class FirstJoinRewardHandler {

    public static final String NBT_KEY = "KogasaFirstJoinReward";

    private static final List<Supplier<Item>> EQUIPMENT_POOL = List.of(
            ModItems.KOGASA_SWORD,
            ModItems.KOGASA_PICKAXE,
            ModItems.KOGASA_AXE,
            ModItems.KOGASA_SHOVEL,
            ModItems.KOGASA_HOE,
            ModItems.TENSHI_HELMET,
            ModItems.TENSHI_CHESTPLATE,
            ModItems.TENSHI_LEGGINGS,
            ModItems.TENSHI_BOOTS,
            ModItems.AYA_BOW,
            ModItems.AYA_CROSSBOW,
            ModItems.SAKUYA_KNIFE
    );

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!Config.ENABLE_FIRST_JOIN_REWARD.get()) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.level().isClientSide) return;

        CompoundTag data = player.getPersistentData();
        if (data.getBoolean(NBT_KEY)) return;

        ItemStack stack = giveRandomEquipment(player);

        // ===== 2. 标记已领取与反馈 =====
        data.putBoolean(NBT_KEY, true);

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7F, 1.4F);

        player.displayClientMessage(
                Component.translatable("message.kogasa_addiction.first_join_reward")
                        .withStyle(ChatFormatting.LIGHT_PURPLE),
                true);

        KogasaAddiction.LOGGER.info("First join reward given to {}: {}",
                player.getName().getString(), stack);
    }

    /**
     * 发放物品，背包满则掉落在玩家脚下
     */
    private static void giveItemToPlayer(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            ItemEntity drop = new ItemEntity(player.level(),
                    player.getX(), player.getY() + 0.5, player.getZ(), stack);
            drop.setPickUpDelay(0);
            player.level().addFreshEntity(drop);
        }
    }

    /**
     * 发放一件随机本模组装备（带随机能力），并结算相关成就。
     */
    public static ItemStack giveRandomEquipment(ServerPlayer player) {
        Supplier<Item> chosenSupplier =
                EQUIPMENT_POOL.get(player.getRandom().nextInt(EQUIPMENT_POOL.size()));
        Item chosen = chosenSupplier.get();
        ItemStack stack = new ItemStack(chosen);

        KogasaAbility[] abilities = KogasaAbility.values();
        KogasaAbility ability = abilities[player.getRandom().nextInt(abilities.length)];
        KogasaAbilityData.addAbility(stack, ability);

        // Inventory#add 会把传入的 ItemStack 数量扣到 0；发放用副本，返回原堆栈给命令显示名称。
        giveItemToPlayer(player, stack.copy());
        KogasaAdvancementHelper.checkAndGrant(player, stack);
        KogasaAdvancementHelper.scanInventoryAndGrant(player);
        return stack;
    }
}
