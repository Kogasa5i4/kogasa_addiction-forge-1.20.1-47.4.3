package net.kogasachan.kogasa_addiction.util;

import net.kogasachan.kogasa_addiction.item.KogasaOrbItem;
import net.kogasachan.kogasa_addiction.item.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * 升级宝珠的物品数据与装备数据。
 *
 * <p>宝珠自身的数据放在物品根标签的 {@link #ITEM_ROOT} 下（Attribute/Rarity/Percent/Extra），
 * 不保存 UUID，这样词条完全相同的宝珠可以正常堆叠。宝珠被铁砧打入装备后，条目移到
 * {@code KogasaEquipment/UpgradeOrbs} 列表，每条才生成独立的 UUID；数值作为
 * {@link AttributeModifier.Operation#MULTIPLY_TOTAL} 与现有强化、成长、新闻倍率继续乘算。
 *
 * <p>这个类同时是预留给附属联动（砂轮祛魔、药水宝珠等）的公开数据入口：
 * {@link #getAppliedOrbs(ItemStack)}、{@link #removeOrb(ItemStack, UUID)}、
 * {@link #removeAllOrbs(ItemStack)}、{@link #readOrb(ItemStack)} 与
 * {@link #applyOrb(ItemStack, OrbData)}。{@link OrbData#extra()} 是原样保存/复制的
 * 扩展标签；主模组会读取其中的 {@link #NBT_POTION_EFFECTS 药水效果} 用于 tooltip 展示，
 * 药水效果的生成与触发由兼容附属实现。
 */
public final class KogasaOrbs {

    public static final String ITEM_ROOT = "KogasaOrb";

    /** {@code KogasaOrb.Extra} 内的药水效果列表；由附属写入，主模组用于 tooltip 展示。 */
    public static final String NBT_POTION_EFFECTS = "PotionEffects";

    private static final String NBT_ATTRIBUTE = "Attribute";
    private static final String NBT_RARITY = "Rarity";
    private static final String NBT_PERCENT = "Percent";
    private static final String NBT_EXTRA = "Extra";
    private static final String NBT_UUID = "Uuid";

    private static final double[] RARITY_WEIGHTS = {20.0D, 10.0D, 5.0D, 1.0D};

    private KogasaOrbs() {
    }

    /**
     * 稀有度只决定名字颜色与词条区间。权重固定为 20:10:5:1。
     */
    public enum Rarity {
        COMMON("common", 1, 3, net.minecraft.world.item.Rarity.COMMON),
        UNCOMMON("uncommon", 3, 6, net.minecraft.world.item.Rarity.UNCOMMON),
        RARE("rare", 6, 10, net.minecraft.world.item.Rarity.RARE),
        EPIC("epic", 10, 25, net.minecraft.world.item.Rarity.EPIC);

        private final String id;
        private final int minPercent;
        private final int maxPercent;
        private final net.minecraft.world.item.Rarity vanillaRarity;

        Rarity(String id, int minPercent, int maxPercent, net.minecraft.world.item.Rarity vanillaRarity) {
            this.id = id;
            this.minPercent = minPercent;
            this.maxPercent = maxPercent;
            this.vanillaRarity = vanillaRarity;
        }

        public String id() {
            return id;
        }

        public int minPercent() {
            return minPercent;
        }

        public int maxPercent() {
            return maxPercent;
        }

        public net.minecraft.world.item.Rarity vanillaRarity() {
            return vanillaRarity;
        }

        /** 生成该稀有度区间内的整数百分点（含两端），返回小数形式（0.01~0.25）。 */
        public double rollPercent(RandomSource random) {
            return Mth.nextInt(random, minPercent, maxPercent) / 100.0D;
        }

        public double maxPercentValue() {
            return maxPercent / 100.0D;
        }

        public static float weight(Rarity rarity) {
            return (float) RARITY_WEIGHTS[rarity.ordinal()];
        }

        @Nullable
        public static Rarity byId(String id) {
            for (Rarity rarity : values()) {
                if (rarity.id.equals(id)) return rarity;
            }
            return null;
        }
    }

    /**
     * 一条宝珠词条。{@code attribute} 为 null 表示仅携带附属效果、不提供属性加成的宝珠，
     * 此时 {@code percent} 必须为 0；{@code percent} 是小数形式（2.5% = 0.025），
     * {@code extra} 预留给附属效果，构造/读取时会复制。
     */
    public record OrbData(@Nullable ResourceLocation attribute, Rarity rarity, double percent, CompoundTag extra) {
        public OrbData {
            Objects.requireNonNull(rarity, "rarity");
            if (attribute == null) {
                if (percent != 0.0D) {
                    throw new IllegalArgumentException("percent must be 0 without attribute, got " + percent);
                }
            } else if (!Double.isFinite(percent) || percent <= 0.0D) {
                throw new IllegalArgumentException("percent must be > 0, got " + percent);
            }
            extra = extra == null ? new CompoundTag() : extra.copy();
        }

        public OrbData(@Nullable ResourceLocation attribute, Rarity rarity, double percent) {
            this(attribute, rarity, percent, new CompoundTag());
        }
    }

    /**
     * 已写入装备的宝珠条目。UUID 用于对应 Curios/AttributeModifier，移除时可精确定位。
     */
    public record AppliedOrb(UUID id, OrbData orb) {
    }

    // ==================== 宝珠物品 NBT ====================

    /**
     * 读取宝珠物品的词条；对非宝珠物品、无数据或数据不完整时返回空。
     */
    public static Optional<OrbData> readOrb(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof KogasaOrbItem)) return Optional.empty();
        CompoundTag root = stack.getTag();
        if (root == null) return Optional.empty();
        return readOrbData(root.getCompound(ITEM_ROOT));
    }

    /**
     * 读取容器式 NBT（{@code KogasaOrb} 根或已装备条目）中的词条字段。
     */
    public static Optional<OrbData> readOrbData(CompoundTag tag) {
        if (tag == null || tag.isEmpty()) return Optional.empty();

        CompoundTag extra = tag.contains(NBT_EXTRA, Tag.TAG_COMPOUND)
                ? tag.getCompound(NBT_EXTRA).copy() : new CompoundTag();
        // 旧版药水宝珠带着随机属性词条。现在统一按纯效果宝珠读取，旧物品和已装备条目都不再提供属性。
        if (hasPotionPayload(extra)) {
            return Optional.of(new OrbData(null, Rarity.COMMON, 0.0D, extra));
        }

        Rarity rarity = Rarity.byId(tag.getString(NBT_RARITY));
        if (rarity == null) return Optional.empty();

        String rawAttribute = tag.getString(NBT_ATTRIBUTE);
        if (rawAttribute.isEmpty()) {
            // 先预留给其它附属效果的纯效果宝珠：没有属性，但 Extra 非空。
            if (extra.isEmpty()) return Optional.empty();
            return Optional.of(new OrbData(null, rarity, 0.0D, extra));
        }
        ResourceLocation attribute = ResourceLocation.tryParse(rawAttribute);
        if (attribute == null) return Optional.empty();

        double percent = tag.getDouble(NBT_PERCENT);
        if (!Double.isFinite(percent) || percent <= 0.0D) return Optional.empty();
        return Optional.of(new OrbData(attribute, rarity, percent, extra));
    }

    private static boolean hasPotionPayload(CompoundTag extra) {
        return !extra.getList(NBT_POTION_EFFECTS, Tag.TAG_COMPOUND).isEmpty();
    }

    /**
     * 把词条写进宝珠物品。会覆盖旧的 {@code KogasaOrb} 标签。
     */
    public static void writeOrb(ItemStack stack, OrbData orb) {
        Objects.requireNonNull(orb, "orb");
        stack.getOrCreateTag().put(ITEM_ROOT, writeOrbFields(orb, new CompoundTag()));
    }

    public static boolean isOrb(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof KogasaOrbItem;
    }

    public static ItemStack makeOrbStack(OrbData orb) {
        ItemStack stack = new ItemStack(ModItems.UPGRADE_ORB.get());
        writeOrb(stack, orb);
        return stack;
    }

    /**
     * 随机生成一颗宝珠。玩家可用属性为空时返回空栈（正常情况下不会发生）。
     */
    public static ItemStack createOrbStack(RandomSource random) {
        Optional<OrbData> rolled = rollOrb(random);
        return rolled.map(KogasaOrbs::makeOrbStack).orElse(ItemStack.EMPTY);
    }

    public static Optional<OrbData> rollOrb(RandomSource random) {
        List<Attribute> attributes = getEligibleAttributes();
        if (attributes.isEmpty()) return Optional.empty();

        Attribute selected = attributes.get(random.nextInt(attributes.size()));
        ResourceLocation id = ForgeRegistries.ATTRIBUTES.getKey(selected);
        if (id == null) return Optional.empty();

        Rarity rarity = rollRarity(random);
        return Optional.of(new OrbData(id, rarity, rarity.rollPercent(random), new CompoundTag()));
    }

    public static Rarity rollRarity(RandomSource random) {
        Rarity[] rarities = Rarity.values();
        int total = 0;
        for (Rarity rarity : rarities) total += (int) Rarity.weight(rarity);
        int roll = random.nextInt(total);
        for (Rarity rarity : rarities) {
            roll -= (int) Rarity.weight(rarity);
            if (roll < 0) return rarity;
        }
        return Rarity.COMMON;
    }

    /**
     * 所有“玩家可获得”的属性：以玩家实体属性供应商为准，自动包含原版和模组注册的属性，
     * 并排除马跳等非玩家属性。按注册名排序，保证战利品随机池与创造栏顺序稳定。
     */
    public static List<Attribute> getEligibleAttributes() {
        AttributeSupplier playerAttributes = DefaultAttributes.getSupplier(EntityType.PLAYER);
        List<Attribute> attributes = new ArrayList<>();
        for (Attribute attribute : ForgeRegistries.ATTRIBUTES.getValues()) {
            if (playerAttributes.hasAttribute(attribute)) attributes.add(attribute);
        }
        attributes.sort(Comparator.comparing(attribute -> {
            ResourceLocation id = ForgeRegistries.ATTRIBUTES.getKey(attribute);
            return id == null ? "" : id.toString();
        }));
        return List.copyOf(attributes);
    }

    /** 填满专有创造栏：每个可获属性 × 四种稀有度（取该档最大百分点）。 */
    public static void fillCreativeTab(CreativeModeTab.Output output) {
        for (Attribute attribute : getEligibleAttributes()) {
            ResourceLocation id = ForgeRegistries.ATTRIBUTES.getKey(attribute);
            if (id == null) continue;
            for (Rarity rarity : Rarity.values()) {
                output.accept(makeOrbStack(new OrbData(id, rarity, rarity.maxPercentValue(), new CompoundTag())));
            }
        }
    }

    // ==================== 已装备宝珠 ====================

    /**
     * 读取装备上已吸收的全部宝珠（按写入顺序）。无效/缺少效果数据的条目会被跳过，
     * 但不会在读取时被移除，避免在属性构建阶段改动物品。
     */
    public static List<AppliedOrb> getAppliedOrbs(ItemStack stack) {
        if (stack.isEmpty()) return List.of();
        CompoundTag equipment = KogasaEquipmentData.getTag(stack);
        ListTag list = equipment.getList(KogasaEquipmentData.UPGRADE_ORBS, Tag.TAG_COMPOUND);
        if (list.isEmpty()) return List.of();

        List<AppliedOrb> result = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            UUID id = readUuid(entry);
            if (id == null) continue;
            Optional<OrbData> orb = readOrbData(entry);
            if (orb.isEmpty()) continue;
            result.add(new AppliedOrb(id, orb.get()));
        }
        return List.copyOf(result);
    }

    public static boolean hasAppliedOrbs(ItemStack stack) {
        if (stack.isEmpty()) return false;
        CompoundTag equipment = KogasaEquipmentData.getTag(stack);
        return !equipment.getList(KogasaEquipmentData.UPGRADE_ORBS, Tag.TAG_COMPOUND).isEmpty();
    }

    /**
     * 把一条宝珠写入装备，生成新的 UUID 并返回该条目；属性未注册或装备为空时返回 null。
     * 本方法不修改强化次数/已用材料——铁砧层负责占一个强化槽并消耗宝珠物品。
     */
    @Nullable
    public static AppliedOrb applyOrb(ItemStack equipment, OrbData orb) {
        Objects.requireNonNull(orb, "orb");
        if (equipment.isEmpty()) return null;
        if (orb.attribute() != null && ForgeRegistries.ATTRIBUTES.getValue(orb.attribute()) == null) return null;

        CompoundTag tag = KogasaEquipmentData.getTag(equipment);
        ListTag list = tag.getList(KogasaEquipmentData.UPGRADE_ORBS, Tag.TAG_COMPOUND);
        AppliedOrb applied = new AppliedOrb(UUID.randomUUID(), orb);
        list.add(writeAppliedOrb(applied));
        tag.put(KogasaEquipmentData.UPGRADE_ORBS, list);
        KogasaEquipmentData.saveTag(equipment, tag);
        return applied;
    }

    /**
     * 按 UUID 移除一条已装备宝珠并返回其词条，供未来的祛魔/砂轮联动使用。
     */
    public static Optional<OrbData> removeOrb(ItemStack stack, UUID id) {
        if (stack.isEmpty() || id == null) return Optional.empty();
        CompoundTag tag = KogasaEquipmentData.getTag(stack);
        ListTag list = tag.getList(KogasaEquipmentData.UPGRADE_ORBS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (!id.equals(readUuid(entry))) continue;
            Optional<OrbData> orb = readOrbData(entry);
            list.remove(i);
            if (list.isEmpty()) tag.remove(KogasaEquipmentData.UPGRADE_ORBS);
            else tag.put(KogasaEquipmentData.UPGRADE_ORBS, list);
            saveOrPrune(stack, tag);
            return orb;
        }
        return Optional.empty();
    }

    /**
     * 移除装备上的全部宝珠，返回移除的词条列表。不影响强化次数、已吸收材料等其它数据。
     */
    public static List<OrbData> removeAllOrbs(ItemStack stack) {
        List<AppliedOrb> applied = getAppliedOrbs(stack);
        if (applied.isEmpty()) return List.of();

        CompoundTag tag = KogasaEquipmentData.getTag(stack);
        tag.remove(KogasaEquipmentData.UPGRADE_ORBS);
        saveOrPrune(stack, tag);
        List<OrbData> result = new ArrayList<>(applied.size());
        for (AppliedOrb orb : applied) result.add(orb.orb());
        return List.copyOf(result);
    }

    // ==================== 属性 modifier 与展示 ====================

    /**
     * 把已装备宝珠追加成 MULTIPLY_TOTAL modifier。数值按现有成长倍率线性放大
     * （成长黑名单内的属性保持 1 倍），不受原有攻击/护甲/攻速上限逻辑阻断。
     */
    public static void appendAttributeModifiers(
            ItemStack stack,
            java.util.function.BiConsumer<Attribute, AttributeModifier> consumer) {
        for (AppliedOrb entry : getAppliedOrbs(stack)) {
            ResourceLocation id = entry.orb().attribute();
            if (id == null) continue;
            Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(id);
            if (attribute == null) continue;
            double amount = entry.orb().percent() * KogasaAttributeGrowth.multiplier(stack, id);
            if (!Double.isFinite(amount) || amount == 0.0D) continue;
            consumer.accept(attribute, new AttributeModifier(
                    entry.id(), "Kogasa orb " + id, amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    /** 属性的本地化显示名；未知/已卸载模组的属性退化为注册 ID。 */
    public static Component getAttributeName(ResourceLocation id) {
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(id);
        return attribute == null
                ? Component.literal(id.toString())
                : Component.translatable(attribute.getDescriptionId());
    }

    /**
     * 读取宝珠携带的药水效果（{@code Extra.PotionEffects}）。没有效果或数据损坏时返回空列表。
     */
    public static List<MobEffectInstance> getPotionEffects(OrbData orb) {
        if (orb == null) return List.of();
        ListTag list = orb.extra().getList(NBT_POTION_EFFECTS, Tag.TAG_COMPOUND);
        if (list.isEmpty()) return List.of();

        List<MobEffectInstance> effects = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            MobEffectInstance effect = MobEffectInstance.load(list.getCompound(i));
            if (effect != null && effect.getEffect() != null) effects.add(effect);
        }
        return List.copyOf(effects);
    }

    public static String formatPercent(double percent) {
        return String.format(Locale.ROOT, "%.1f", percent * 100.0D);
    }

    /**
     * 由属性注册 ID 唯一决定颜色（稳定、与稀有度无关）。返回不带 alpha 的 RGB。
     */
    public static int colorFor(ResourceLocation attributeId) {
        int hash = attributeId.toString().hashCode();
        float hue = Math.floorMod(hash, 360) / 360.0F;
        float saturation = 0.45F + Math.floorMod(hash >>> 9, 26) / 100.0F;
        float brightness = 0.86F + Math.floorMod(hash >>> 17, 15) / 100.0F;
        return Mth.hsvToRgb(hue, saturation, brightness) & 0xFFFFFF;
    }

    // ==================== 内部序列化 ====================

    private static CompoundTag writeOrbFields(OrbData orb, CompoundTag tag) {
        if (orb.attribute() == null) {
            tag.remove(NBT_ATTRIBUTE);
            tag.remove(NBT_PERCENT);
        } else {
            tag.putString(NBT_ATTRIBUTE, orb.attribute().toString());
            tag.putDouble(NBT_PERCENT, orb.percent());
        }
        tag.putString(NBT_RARITY, orb.rarity().id());
        tag.put(NBT_EXTRA, orb.extra().copy());
        return tag;
    }

    private static CompoundTag writeAppliedOrb(AppliedOrb applied) {
        CompoundTag tag = writeOrbFields(applied.orb(), new CompoundTag());
        tag.put(NBT_UUID, NbtUtils.createUUID(applied.id()));
        return tag;
    }

    @Nullable
    private static UUID readUuid(CompoundTag tag) {
        if (!tag.contains(NBT_UUID, Tag.TAG_INT_ARRAY)) return null;
        try {
            return NbtUtils.loadUUID(tag.get(NBT_UUID));
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static void saveOrPrune(ItemStack stack, CompoundTag tag) {
        // 与 KogasaEquipmentData.clearReinforcementData 的“空壳根”规则一致。
        if (tag.isEmpty() || (tag.size() == 1 && tag.contains("SchemaVersion"))) {
            CompoundTag root = stack.getTag();
            if (root != null) {
                root.remove(KogasaEquipmentData.ROOT);
                if (root.isEmpty()) stack.setTag(null);
            }
            return;
        }
        KogasaEquipmentData.saveTag(stack, tag);
    }
}
