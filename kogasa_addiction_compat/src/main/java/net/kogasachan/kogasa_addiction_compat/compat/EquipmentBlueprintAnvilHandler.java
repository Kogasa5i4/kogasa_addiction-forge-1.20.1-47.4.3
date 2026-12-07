package net.kogasachan.kogasa_addiction_compat.compat;

import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecializations;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentHelper;
import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.kogasachan.kogasa_addiction_compat.compat.tacz.TaczCompat;
import net.kogasachan.kogasa_addiction_compat.compat.tacz.TaczMimicCompat;
import net.kogasachan.kogasa_addiction_compat.compat.SlashBladeCompat;
import net.kogasachan.kogasa_addiction_compat.compat.SlashBladeMimicCompat;
import net.kogasachan.kogasa_addiction_compat.compat.MagicMimicCompat;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 蓝图写入与模仿合成：
 * <pre>
 * 空白蓝图 + 目标装备 → 写入目标 ID 的蓝图（目标不消耗）
 * 主模组非专业化装备 + 带 ID 蓝图 → 模仿装备（蓝图消耗）
 * </pre>
 */
@Mod.EventBusSubscriber(modid = KogasaCompatAddon.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class EquipmentBlueprintAnvilHandler {

    private static final int WRITE_COST = 1;
    private static final int APPLY_COST = 4;

    private EquipmentBlueprintAnvilHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (left.isEmpty() || right.isEmpty()) return;

        // 空白蓝图在左、目标装备在右：写入目标注册名，不消耗目标。
        if (EquipmentMimicData.isBlankBlueprint(left) && isTargetEquipment(right)) {
            ItemStack result = left.copy();
            result.setCount(1);
            EquipmentMimicData.setBlueprintTarget(result, right);
            event.setOutput(result);
            event.setCost(WRITE_COST);
            event.setMaterialCost(0);
            return;
        }

        // 主模组非专业化装备在左、带 ID 蓝图在右：写入模仿标记并消耗蓝图。
        if (KogasaEquipmentHelper.isKogasaEquipment(left)
                && KogasaSpecializations.specialization(left) == null
                && EquipmentMimicData.isBlueprint(right)
                && !EquipmentMimicData.getBlueprintId(right).isBlank()) {
            ResourceLocation targetId = ResourceLocation.tryParse(
                    EquipmentMimicData.getBlueprintId(right));
            if (targetId == null || targetId.equals(ForgeRegistries.ITEMS.getKey(left.getItem()))) {
                return;
            }
            ItemStack result = left.copy();
            ItemStack target = EquipmentMimicData.getBlueprintStack(right);
            if (target.isEmpty()) return;
            EquipmentMimicData.setMimicTarget(result, target);
            if (ModList.get().isLoaded("tacz") && TaczCompat.isGun(target)) {
                TaczMimicCompat.copyGunData(result, target);
            }
            if (ModList.get().isLoaded("slashblade") && SlashBladeCompat.isSlashBlade(target)) {
                SlashBladeMimicCompat.copyBladeData(result, target);
            }
            MagicMimicCompat.copyMagicData(result, target);
            event.setOutput(result);
            event.setCost(APPLY_COST);
            event.setMaterialCost(1);
        }
    }

    private static boolean isTargetEquipment(ItemStack stack) {
        if (stack.isEmpty() || EquipmentMimicData.isBlueprint(stack)) return false;
        if (KogasaEquipmentHelper.isKogasaEquipment(stack)) return false;
        Item item = stack.getItem();
        if (item instanceof ArmorItem || item instanceof SwordItem
                || item instanceof DiggerItem || item instanceof TieredItem) {
            return true;
        }
        if (stack.getMaxDamage() > 0) return true;
        if (ModList.get().isLoaded("tacz")
                && net.kogasachan.kogasa_addiction_compat.compat.tacz.TaczCompat.isGun(stack)) {
            return true;
        }
        return false;
    }
}
