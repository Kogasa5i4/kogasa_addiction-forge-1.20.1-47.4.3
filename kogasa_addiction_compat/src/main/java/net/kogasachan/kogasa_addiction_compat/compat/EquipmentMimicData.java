package net.kogasachan.kogasa_addiction_compat.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 装备蓝图与“模仿装备”的 NBT 数据。
 *
 * <p>蓝图只保存目标物品的注册 ID；主模组装备保留自己的物品 ID，
 * 额外保存目标 ID，由兼容层提供名称、属性、耐久、模型等代理。
 */
public final class EquipmentMimicData {

    public static final String BLUEPRINT_ID = "BlueprintEquipmentId";
    private static final String BLUEPRINT_STACK = "BlueprintEquipmentStack";
    private static final String MIMIC_ROOT = "KogasaMimic";
    private static final String MIMIC_ID = "EquipmentId";
    private static final String MIMIC_STACK = "EquipmentStack";

    private EquipmentMimicData() {
    }

    public static String getBlueprintId(ItemStack blueprint) {
        CompoundTag tag = blueprint.getTag();
        return tag == null ? "" : tag.getString(BLUEPRINT_ID);
    }

    public static void setBlueprintId(ItemStack blueprint, ResourceLocation id) {
        blueprint.getOrCreateTag().putString(BLUEPRINT_ID, id == null ? "" : id.toString());
    }

    public static void setBlueprintTarget(ItemStack blueprint, ItemStack target) {
        setBlueprintId(blueprint, ForgeRegistries.ITEMS.getKey(target.getItem()));
        CompoundTag tag = blueprint.getOrCreateTag();
        tag.put(BLUEPRINT_STACK, target.copy().save(new CompoundTag()));
    }

    public static ItemStack getBlueprintStack(ItemStack blueprint) {
        CompoundTag tag = blueprint.getTag();
        if (tag != null && tag.contains(BLUEPRINT_STACK, CompoundTag.TAG_COMPOUND)) {
            return ItemStack.of(tag.getCompound(BLUEPRINT_STACK)).copy();
        }
        Item item = getBlueprintItem(blueprint);
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    public static boolean isBlankBlueprint(ItemStack stack) {
        return stack.getItem() instanceof EquipmentBlueprintItem && getBlueprintId(stack).isBlank();
    }

    public static boolean isBlueprint(ItemStack stack) {
        return stack.getItem() instanceof EquipmentBlueprintItem;
    }

    public static String getMimicId(ItemStack stack) {
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains(MIMIC_ROOT, CompoundTag.TAG_COMPOUND)) return "";
        return root.getCompound(MIMIC_ROOT).getString(MIMIC_ID);
    }

    public static boolean isMimic(ItemStack stack) {
        return !getMimicId(stack).isBlank();
    }

    public static void setMimic(ItemStack stack, ResourceLocation id) {
        CompoundTag root = stack.getOrCreateTag();
        CompoundTag data = root.contains(MIMIC_ROOT, CompoundTag.TAG_COMPOUND)
                ? root.getCompound(MIMIC_ROOT) : new CompoundTag();
        data.putString(MIMIC_ID, id == null ? "" : id.toString());
        root.put(MIMIC_ROOT, data);
    }

    public static void setMimicTarget(ItemStack stack, ItemStack target) {
        setMimic(stack, ForgeRegistries.ITEMS.getKey(target.getItem()));
        CompoundTag root = stack.getOrCreateTag();
        CompoundTag data = root.contains(MIMIC_ROOT, CompoundTag.TAG_COMPOUND)
                ? root.getCompound(MIMIC_ROOT) : new CompoundTag();
        data.put(MIMIC_STACK, target.copy().save(new CompoundTag()));
        root.put(MIMIC_ROOT, data);
    }

    public static void clearMimic(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) return;
        tag.remove(MIMIC_ROOT);
    }

    public static Item getMimicItem(ItemStack stack) {
        String id = getMimicId(stack);
        if (id.isBlank()) return null;
        return ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(id));
    }

    public static Item getBlueprintItem(ItemStack blueprint) {
        String id = getBlueprintId(blueprint);
        if (id.isBlank()) return null;
        return ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(id));
    }

    public static ItemStack getMimicStack(ItemStack stack) {
        CompoundTag root = stack.getTag();
        if (root != null && root.contains(MIMIC_ROOT, CompoundTag.TAG_COMPOUND)) {
            CompoundTag data = root.getCompound(MIMIC_ROOT);
            if (data.contains(MIMIC_STACK, CompoundTag.TAG_COMPOUND)) {
                ItemStack stored = ItemStack.of(data.getCompound(MIMIC_STACK));
                if (!stored.isEmpty()) return stored.copy();
            }
        }
        Item item = getMimicItem(stack);
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }
}
