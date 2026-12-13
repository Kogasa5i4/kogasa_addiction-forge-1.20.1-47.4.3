package net.kogasachan.kogasa_addiction_compat.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

/**
 * 装备蓝图与“模仿装备”的 NBT 数据。
 *
 * <p>新方案：模仿产物直接是蓝图目标物品（自定义物品 ID 即目标物品），
 * 只把本模组装备的 NBT 合并进去（目标自身已有的键优先，例如 TaCZ 的
 * GunId、拔刀剑的 bladeState），并打上 {@link KogasaCompat#MARKER_KEY} 兼容标记。
 * 源装备的原始 NBT 另存一份快照（{@code KogasaMimic.SourceTag}），
 * 这样“模仿物品 + 新蓝图”换目标时可以用快照重建，而不会把旧目标的原生 NBT 带过去。
 */
public final class EquipmentMimicData {

    // ---------------- 蓝图 ----------------

    public static final String BLUEPRINT_ID = "BlueprintEquipmentId";
    private static final String BLUEPRINT_STACK = "BlueprintEquipmentStack";

    // ---------------- 模仿（新格式） ----------------

    private static final String MIMIC_ROOT = "KogasaMimic";
    private static final String MIMIC_ID = "SourceId";
    private static final String MIMIC_TAG = "SourceTag";

    // ---------------- 模仿（旧格式，仅用于旧存档迁移） ----------------

    private static final String LEGACY_ID = "EquipmentId";
    private static final String LEGACY_STACK = "EquipmentStack";

    private EquipmentMimicData() {
    }

    // ---------------- 蓝图 ----------------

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
        if (tag != null && tag.contains(BLUEPRINT_STACK, Tag.TAG_COMPOUND)) {
            return ItemStack.of(tag.getCompound(BLUEPRINT_STACK));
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

    public static Item getBlueprintItem(ItemStack blueprint) {
        String id = getBlueprintId(blueprint);
        if (id.isBlank()) return null;
        return ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(id));
    }

    // ---------------- 模仿（新格式） ----------------

    /**
     * 把源装备的数据应用到目标物品上：目标为底，源 NBT 只补充目标没有的键，
     * 然后写入兼容标记与源数据快照。
     *
     * @param target    蓝图目标物品堆叠（会被就地修改）
     * @param sourceId  源装备的物品 ID（用于 tooltip 显示“模仿物品：xxx”）
     * @param sourceTag 源装备的原始 NBT 快照（可为 null）
     */
    public static void applyMimic(ItemStack target, @Nullable ResourceLocation sourceId,
                                  @Nullable CompoundTag sourceTag) {
        CompoundTag base = target.getTag() == null ? new CompoundTag() : target.getTag().copy();
        if (sourceTag != null) {
            for (String key : sourceTag.getAllKeys()) {
                // 模仿元数据与兼容标记不进入根 NBT（标记在最后统一写）
                if (MIMIC_ROOT.equals(key) || KogasaCompat.MARKER_KEY.equals(key)) {
                    continue;
                }
                // 目标自身已有的键优先（GunId、bladeState、spell_container 等）
                if (base.contains(key)) {
                    continue;
                }
                Tag value = sourceTag.get(key);
                if (value != null) {
                    base.put(key, value.copy());
                }
            }
        }
        base.putBoolean(KogasaCompat.MARKER_KEY, true);

        CompoundTag meta = new CompoundTag();
        meta.putString(MIMIC_ID, sourceId == null ? "" : sourceId.toString());
        CompoundTag snapshot = sourceTag == null ? new CompoundTag() : sourceTag.copy();
        snapshot.remove(MIMIC_ROOT);
        snapshot.remove(KogasaCompat.MARKER_KEY);
        meta.put(MIMIC_TAG, snapshot);
        base.put(MIMIC_ROOT, meta);

        target.setTag(base);
    }

    public static boolean hasMimicSource(ItemStack stack) {
        return !getMimicSourceIdString(stack).isBlank();
    }

    @Nullable
    public static ResourceLocation getMimicSourceId(ItemStack stack) {
        String id = getMimicSourceIdString(stack);
        return id.isBlank() ? null : ResourceLocation.tryParse(id);
    }

    private static String getMimicSourceIdString(ItemStack stack) {
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains(MIMIC_ROOT, Tag.TAG_COMPOUND)) return "";
        return root.getCompound(MIMIC_ROOT).getString(MIMIC_ID);
    }

    /**
     * 源装备的 NBT 快照（副本）。
     */
    public static CompoundTag getMimicSourceTag(ItemStack stack) {
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains(MIMIC_ROOT, Tag.TAG_COMPOUND)) return new CompoundTag();
        CompoundTag data = root.getCompound(MIMIC_ROOT);
        return data.contains(MIMIC_TAG, Tag.TAG_COMPOUND)
                ? data.getCompound(MIMIC_TAG).copy() : new CompoundTag();
    }

    /**
     * 源装备的物品堆叠（用于 tooltip；带源快照，自定义名称也能显示）。
     */
    public static ItemStack getMimicSourceStack(ItemStack stack) {
        ResourceLocation id = getMimicSourceId(stack);
        if (id == null) return ItemStack.EMPTY;
        Item item = ForgeRegistries.ITEMS.getValue(id);
        if (item == null) return ItemStack.EMPTY;
        ItemStack source = new ItemStack(item);
        CompoundTag snapshot = getMimicSourceTag(stack);
        if (!snapshot.isEmpty()) {
            source.setTag(snapshot);
        }
        return source;
    }

    public static void clearMimic(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) return;
        tag.remove(MIMIC_ROOT);
        tag.remove(KogasaCompat.MARKER_KEY);
        if (tag.isEmpty()) stack.setTag(null);
    }

    // ---------------- 旧格式迁移 ----------------

    public static boolean isLegacyMimic(ItemStack stack) {
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains(MIMIC_ROOT, Tag.TAG_COMPOUND)) return false;
        return root.getCompound(MIMIC_ROOT).contains(LEGACY_STACK, Tag.TAG_COMPOUND);
    }

    public static String getLegacyMimicId(ItemStack stack) {
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains(MIMIC_ROOT, Tag.TAG_COMPOUND)) return "";
        return root.getCompound(MIMIC_ROOT).getString(LEGACY_ID);
    }

    public static ItemStack getLegacyMimicStack(ItemStack stack) {
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains(MIMIC_ROOT, Tag.TAG_COMPOUND)) return ItemStack.EMPTY;
        CompoundTag data = root.getCompound(MIMIC_ROOT);
        if (!data.contains(LEGACY_STACK, Tag.TAG_COMPOUND)) return ItemStack.EMPTY;
        return ItemStack.of(data.getCompound(LEGACY_STACK));
    }
}
