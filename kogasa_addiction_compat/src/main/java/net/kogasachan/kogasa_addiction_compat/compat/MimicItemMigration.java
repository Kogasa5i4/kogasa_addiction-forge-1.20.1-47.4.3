package net.kogasachan.kogasa_addiction_compat.compat;

import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/**
 * 旧存档迁移：把旧格式的“模仿装备”（本模组物品 ID + {@code KogasaMimic.EquipmentId/EquipmentStack}）
 * 转换成新格式（目标物品 ID + 源装备 NBT 快照 + 兼容标记）。
 *
 * <p>在玩家登录与拾取物品时扫描背包；旧物品放在箱子里时，被玩家拿到后同样会被转换。
 */
@Mod.EventBusSubscriber(modid = KogasaCompatAddon.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MimicItemMigration {

    private MimicItemMigration() {
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            migrateInventory(player.getInventory());
        }
    }

    @SubscribeEvent
    public static void onPickup(PlayerEvent.ItemPickupEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            migrateInventory(player.getInventory());
        }
    }

    private static void migrateInventory(Inventory inventory) {
        migrateList(inventory.items);
        migrateList(inventory.armor);
        migrateList(inventory.offhand);
    }

    private static void migrateList(List<ItemStack> stacks) {
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack original = stacks.get(i);
            if (!EquipmentMimicData.isLegacyMimic(original)) {
                continue;
            }
            ItemStack migrated = migrate(original);
            if (migrated != original) {
                stacks.set(i, migrated);
            }
        }
    }

    /**
     * 把单个旧模仿物品转换为新格式；无法转换时返回原堆叠（仅清理旧模仿数据）。
     */
    public static ItemStack migrate(ItemStack stack) {
        if (!EquipmentMimicData.isLegacyMimic(stack)) {
            return stack;
        }
        ItemStack target = EquipmentMimicData.getLegacyMimicStack(stack);
        ResourceLocation sourceId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (sourceId == null) {
            return stack;
        }

        CompoundTag sourceTag = stack.getTag() == null ? new CompoundTag() : stack.getTag().copy();
        sourceTag.remove("KogasaMimic");
        sourceTag.remove(KogasaCompat.MARKER_KEY);

        if (target.isEmpty()) {
            // 目标丢失：只清掉旧模仿数据，保留装备本身的 Kogasa 数据。
            ItemStack cleared = stack.copy();
            CompoundTag tag = cleared.getTag();
            if (tag != null) {
                tag.remove("KogasaMimic");
                tag.remove(KogasaCompat.MARKER_KEY);
                if (tag.isEmpty()) {
                    cleared.setTag(null);
                }
            }
            return cleared;
        }

        ItemStack result = target.copy();
        result.setCount(stack.getCount());
        EquipmentMimicData.applyMimic(result, sourceId, sourceTag);
        return result;
    }
}
