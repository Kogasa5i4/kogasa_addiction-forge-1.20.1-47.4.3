package net.kogasachan.kogasa_addiction_compat.compat;

import com.mojang.logging.LogUtils;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecializations;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentHelper;
import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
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
 * 空白蓝图 + 目标装备 → 写入目标物品的蓝图（目标不消耗）
 * 本模组装备 + 带目标的蓝图 → 产出**目标物品本身**，合并源装备 NBT 并打兼容标记
 * </pre>
 *
 * <p>重复模仿：模仿物品 + 新蓝图 → 用源装备的 NBT 快照重建，只替换目标物品，
 * 不会把上一个目标的原生 NBT 带过去。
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

        // 空白蓝图在左、目标装备在右：写入目标，不消耗目标。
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
            return;
        }

        // 本模组装备（含兼容装备/模仿物品）在左、带目标的蓝图在右：产出目标物品。
        if (!KogasaEquipmentHelper.isKogasaEquipment(left)) return;
        if (KogasaSpecializations.specialization(left) != null) return;
        if (!EquipmentMimicData.isBlueprint(right)) return;
        if (EquipmentMimicData.getBlueprintId(right).isBlank()) return;

        ItemStack blueprintTarget = EquipmentMimicData.getBlueprintStack(right);
        if (blueprintTarget.isEmpty()) return;
        ItemStack result = blueprintTarget.copy();
        result.setCount(1);

        ResourceLocation targetId = ForgeRegistries.ITEMS.getKey(result.getItem());
        if (targetId == null) return;
        if (targetId.equals(ForgeRegistries.ITEMS.getKey(left.getItem()))) {
            return;
        }

        ResourceLocation sourceId;
        CompoundTag sourceTag;
        if (EquipmentMimicData.hasMimicSource(left)) {
            // 已经模仿过：沿用最初的源装备，而不是把当前目标物品当源
            sourceId = EquipmentMimicData.getMimicSourceId(left);
            sourceTag = EquipmentMimicData.getMimicSourceTag(left);
        } else {
            sourceId = ForgeRegistries.ITEMS.getKey(left.getItem());
            sourceTag = left.getTag() == null ? new CompoundTag() : left.getTag().copy();
        }
        if (sourceId == null) return;

        EquipmentMimicData.applyMimic(result, sourceId, sourceTag);
        event.setOutput(result);
        event.setCost(APPLY_COST);
        event.setMaterialCost(1);
    }

    private static boolean isTargetEquipment(ItemStack stack) {
        if (stack.isEmpty() || EquipmentMimicData.isBlueprint(stack)) return false;
        // 模仿产物/旧模仿物品不再作为蓝图目标，避免把源数据快照写进蓝图
        if (EquipmentMimicData.hasMimicSource(stack) || EquipmentMimicData.isLegacyMimic(stack)) {
            return false;
        }
        // 空白载体本身就是兼容装备，允许写入蓝图作为模仿目标。
        if (BlankEquipmentItems.isBlank(stack)) return true;
        // 只拒绝本模组原生装备（外部装备/兼容装备可以作为目标）。
        if (KogasaEquipmentHelper.isKogasaEquipment(stack)
                && stack.getItem() instanceof net.kogasachan.kogasa_addiction.item.IKogasaEquipment) {
            return false;
        }
        Item item = stack.getItem();
        if (item instanceof BlockItem) return false;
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
