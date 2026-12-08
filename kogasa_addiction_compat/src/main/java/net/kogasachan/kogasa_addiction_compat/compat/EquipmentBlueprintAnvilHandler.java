package net.kogasachan.kogasa_addiction_compat.compat;

import com.mojang.logging.LogUtils;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecializations;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentHelper;
import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.kogasachan.kogasa_addiction_compat.compat.tacz.TaczCompat;
import net.kogasachan.kogasa_addiction_compat.compat.tacz.TaczMimicCompat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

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
    private static final Logger LOGGER = LogUtils.getLogger();

    private EquipmentBlueprintAnvilHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (left.isEmpty() || right.isEmpty()) return;

        // 空白蓝图在左、目标装备在右：写入目标注册名，不消耗目标。
        if (EquipmentMimicData.isBlankBlueprint(left)) {
            boolean accepted = isTargetEquipment(right);
            ResourceLocation targetId = ForgeRegistries.ITEMS.getKey(right.getItem());
            LOGGER.info("[KogasaBlueprint] write attempt target={} class={} accepted={} nativeKogasa={} maxDamage={} magic={}",
                    targetId,
                    right.getItem().getClass().getName(),
                    accepted,
                    right.getItem() instanceof net.kogasachan.kogasa_addiction.item.IKogasaEquipment,
                    right.getMaxDamage(),
                    MagicMimicCompat.isMagicEquipment(right));
            if (accepted) {
                ItemStack result = left.copy();
                result.setCount(1);
                EquipmentMimicData.setBlueprintTarget(result, right);
                event.setOutput(result);
                event.setCost(WRITE_COST);
                event.setMaterialCost(0);
                LOGGER.info("[KogasaBlueprint] wrote target={} to blueprint", targetId);
                return;
            }
        }

        if (isTargetEquipment(left) && EquipmentMimicData.isBlankBlueprint(right)) {
            LOGGER.info("[KogasaBlueprint] target is on the left ({}); put the blank blueprint on the left and the target on the right",
                    ForgeRegistries.ITEMS.getKey(left.getItem()));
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
        // 空白载体本身就是兼容装备，允许写入蓝图作为模仿目标。
        if (BlankEquipmentItems.isBlank(stack)) return true;
        // 已经用彩虹水晶标记过的外部装备仍然可以作为蓝图目标；只拒绝本模组原生装备。
        if (KogasaEquipmentHelper.isKogasaEquipment(stack)
                && stack.getItem() instanceof net.kogasachan.kogasa_addiction.item.IKogasaEquipment) {
            return false;
        }
        Item item = stack.getItem();
        if (item instanceof net.minecraft.world.item.BlockItem) return false;
        if (item instanceof ArmorItem || item instanceof TieredItem) {
            return true;
        }
        if (stack.getMaxDamage() > 0) return true;
        // 灾变等无耐久武器：以实际攻击属性作为“装备型”判据。
        if (KogasaEquipmentHelper.getAttributeAttackDamageBase(stack) != 0.0D
                || KogasaEquipmentHelper.getAttributeAttackSpeedBase(stack) != 0.0D) {
            return true;
        }
        if (ModList.get().isLoaded("tacz")
                && net.kogasachan.kogasa_addiction_compat.compat.tacz.TaczCompat.isGun(stack)) {
            return true;
        }
        return MagicMimicCompat.isMagicEquipment(stack);
    }
}
