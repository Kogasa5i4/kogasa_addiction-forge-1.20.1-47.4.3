package net.kogasachan.kogasa_addiction.util;

import net.kogasachan.kogasa_addiction.Config;
import net.kogasachan.kogasa_addiction.ability.KogasaAbilityData;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.Supplier;

/**
 * 弓弩共用弹药：装载、判定、发射。
 */
public final class KogasaAmmoService {

    private KogasaAmmoService() {
    }

    /**
     * 铁砧装载：药水、烟花、妖归弹幕/激光/符卡。
     */
    public static boolean tryLoad(ItemStack left, ItemStack right, AnvilUpdateEvent event) {
        if (right.isEmpty()) return false;

        if (right.getItem() instanceof PotionItem) {
            ResourceLocation potionId = ForgeRegistries.POTIONS.getKey(PotionUtils.getPotion(right));
            if (potionId == null) return false;
            KogasaAbilityData.PotionKind kind = right.getItem() instanceof net.minecraft.world.item.LingeringPotionItem
                    ? KogasaAbilityData.PotionKind.LINGERING
                    : right.getItem() instanceof net.minecraft.world.item.SplashPotionItem
                    ? KogasaAbilityData.PotionKind.SPLASH
                    : KogasaAbilityData.PotionKind.REGULAR;
            ItemStack result = left.copy();
            KogasaAbilityData.setPotionAmmo(result, potionId, kind);
            accept(event, result);
            return true;
        }

        if (right.is(Items.FIREWORK_ROCKET)) {
            CompoundTag nbt = right.getTag();
            if (nbt == null || !nbt.contains("Fireworks")) return false;
            ItemStack result = left.copy();
            KogasaAbilityData.setFireworkAmmo(result, nbt.copy());
            accept(event, result);
            return true;
        }

        if (isSpellAmmo(right.getItem())) {
            ItemStack result = left.copy();
            KogasaAbilityData.setSpellAmmo(result, right, requiresTarget(right));
            accept(event, result);
            return true;
        }

        KogasaAbilityData.AmmoType type = yhAmmoType(right);
        if (type == null) return false;

        ItemStack result = left.copy();
        if (type == KogasaAbilityData.AmmoType.YH_SPELL) {
            KogasaAbilityData.setSpellAmmo(result, right, requiresTarget(right));
        } else {
            KogasaAbilityData.setYhAmmo(result, right, type, requiresTarget(right));
        }
        accept(event, result);
        return true;
    }

    /** danmaku_unified（及其 danmaku_api）的符卡物品类名。用反射识别，主模组不硬依赖它们。 */
    private static final String UNIFIED_CARD = "net.reimaden.danmakuunified.spell.SpellCardItem";
    private static final String UNIFIED_DELEGATING = "net.reimaden.danmakuunified.item.DelegatingSpellItem";
    private static final String API_SPELL = "dev.xkmc.danmakuapi.content.item.SpellItem";
    private static final String API_CUSTOM_SPELL = "dev.xkmc.danmakuapi.content.item.CustomSpellItem";

    /**
     * 妖归/情归（now danmaku_api 3.x）弹幕、激光和符卡分类；非此类物品返回 null。
     *
     * <p>danmaku_unified 接入后，YH 2.7.3 的 DanmakuItem / LaserItem / SpellItem
     * 已迁移到 danmaku_api 同名类，这里按类名判断，不再依赖旧 youkaishomecoming 类名。
     */
    public static KogasaAbilityData.AmmoType yhAmmoType(ItemStack stack) {
        if (stack.isEmpty()) return null;
        String className = stack.getItem().getClass().getName();
        if (className.endsWith("DanmakuItem")) {
            return KogasaAbilityData.AmmoType.YH_DANMAKU;
        }
        if (className.endsWith("LaserItem")) {
            return KogasaAbilityData.AmmoType.YH_LASER;
        }
        if (implementsSpell(stack.getItem()) || isUnifiedSpell(stack.getItem())) {
            return KogasaAbilityData.AmmoType.YH_SPELL;
        }
        return null;
    }

    /**
     * 三种命名空间的符卡都要认：
     * 旧妖归 {@code dev.xkmc.youkaishomecoming.content.item.danmaku.*}、
     * 新妖归 {@code dev.xkmc.danmakuapi.content.item.*}、
     * 以及 unified 魔改 {@code net.reimaden.danmakuunified.*}。
     * 按类层级里的全名判断，子类/委托子类也算。
     */
    private static boolean hasClassInHierarchy(Class<?> type, String... names) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (String name : names) {
                if (c.getName().equals(name)) return true;
            }
        }
        return false;
    }

    private static boolean isUnifiedSpell(Item item) {
        return hasClassInHierarchy(item.getClass(),
                UNIFIED_CARD, UNIFIED_DELEGATING, API_SPELL, API_CUSTOM_SPELL);
    }

    private static boolean isUnifiedPatternCard(Item item) {
        return hasClassInHierarchy(item.getClass(), UNIFIED_CARD);
    }

    private static boolean isIssScroll(Item item) {
        return item.getClass().getName().equals("io.redspace.ironsspellbooks.item.Scroll")
                || item.getClass().getName().endsWith(".Scroll");
    }

    private static boolean isGoetyFocus(Item item) {
        for (Class<?> c = item.getClass(); c != null; c = c.getSuperclass()) {
            for (Class<?> i : c.getInterfaces()) {
                if (i.getName().equals("com.Polarice3.Goety.api.items.magic.IFocus")) return true;
            }
        }
        return false;
    }

    private static boolean isArsSpell(Item item) {
        String n = item.getClass().getName();
        return n.equals("com.hollingsworth.arsnouveau.common.items.SpellParchment")
                || n.endsWith(".SpellParchment");
    }

    /** 供兼容附属的“模仿法术物品”直接触发卷轴/聚晶/羊皮纸施法。 */
    public static boolean castMagicItem(ItemStack ammo, ServerPlayer player) {
        if (ammo.isEmpty() || player == null || !isSpellAmmo(ammo.getItem())) return false;
        return castSpellAmmo(ammo, player);
    }

    public static boolean isSpellAmmo(Item item) {
        return isIssScroll(item) || isGoetyFocus(item) || isArsSpell(item) || isUnifiedSpell(item);
    }

    private static void accept(AnvilUpdateEvent event, ItemStack result) {
        event.setOutput(result);
        event.setCost(Config.AMMO_INFUSION_COST.get());
        event.setMaterialCost(1);
    }

    public static boolean hasYhAmmo(ItemStack stack) {
        KogasaAbilityData.AmmoType type = KogasaAbilityData.getAmmoType(stack);
        return type == KogasaAbilityData.AmmoType.YH_DANMAKU
                || type == KogasaAbilityData.AmmoType.YH_LASER
                || type == KogasaAbilityData.AmmoType.YH_SPELL
                || type == KogasaAbilityData.AmmoType.SPELL;
    }

    /**
     * 符卡固定单发；弹幕/激光按弓弩多发数。
     */
    public static int shotCount(ItemStack weapon) {
        KogasaAbilityData.AmmoType type = KogasaAbilityData.getAmmoType(weapon);
        return type == KogasaAbilityData.AmmoType.YH_SPELL
                || type == KogasaAbilityData.AmmoType.SPELL
                ? 1
                : KogasaEquipmentHelper.getBowArrowCount(weapon);
    }

    /** 模拟一次“右键使用弹药物品”，临时把主手换成弹药，用完立即换回。 */
    private static boolean useTemporarily(ServerPlayer player, ItemStack ammo, float yawOffset) {
        ItemStack original = player.getMainHandItem();
        float oldYaw = player.getYRot();
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, ammo.copy());
            if (yawOffset != 0.0F) player.setYRot(oldYaw + yawOffset);
            InteractionResultHolder<ItemStack> result = player.getItemInHand(InteractionHand.MAIN_HAND)
                    .getItem().use(player.level(), player, InteractionHand.MAIN_HAND);
            return result.getResult().consumesAction();
        } catch (RuntimeException ignored) {
            return false;
        } finally {
            player.setItemInHand(InteractionHand.MAIN_HAND, original);
            if (yawOffset != 0.0F) player.setYRot(oldYaw);
        }
    }

    private static boolean spawnDanmaku(ServerPlayer player, ItemStack ammo,
                                        KogasaAbilityData.AmmoType type, float yawOffset) {
        // danmaku_unified 后，弹幕/激光物品由 danmaku_api 提供并带自己的右键释放逻辑
        //（生成实体、伤害、寿命、音效、冷却由物品自己决定）。这里直接模拟一次右键使用。
        return useTemporarily(player, ammo, yawOffset);
    }

    private static boolean implementsSpell(Item item) {
        for (Class<?> type = item.getClass(); type != null; type = type.getSuperclass()) {
            for (Class<?> iface : type.getInterfaces()) {
                if ("ISpellItem".equals(iface.getSimpleName())) return true;
            }
        }
        // 某些符卡可能通过父类实现，方法存在即可。
        try {
            item.getClass().getMethod("castSpell", ItemStack.class,
                    net.minecraft.world.entity.player.Player.class, boolean.class, boolean.class);
            return true;
        } catch (NoSuchMethodException ignored) {
            return false;
        }
    }

    public enum FireResult {IMMEDIATE, PROJECTILE, FAIL}

    public static FireResult fireAmmo(ItemStack weapon, ServerPlayer player) {
        KogasaAbilityData.AmmoType type = KogasaAbilityData.getAmmoType(weapon);
        if (type == null) return FireResult.FAIL;
        ItemStack ammo = KogasaAbilityData.getYhAmmo(weapon);
        if (ammo.isEmpty()) return FireResult.FAIL;

        if (type == KogasaAbilityData.AmmoType.YH_SPELL) {
            if (KogasaAbilityData.spellRequiresTarget(weapon)) return FireResult.PROJECTILE;
            return castYhSpell(ammo, player) ? FireResult.IMMEDIATE : FireResult.FAIL;
        }
        if (type == KogasaAbilityData.AmmoType.SPELL) {
            boolean target = KogasaAbilityData.spellRequiresTarget(weapon) || requiresTarget(ammo);
            if (target) return FireResult.PROJECTILE;
            if (isUnifiedPatternCard(ammo.getItem())) {
                return fireUnifiedPatternCard(ammo, player) ? FireResult.IMMEDIATE : FireResult.FAIL;
            }
            return castSpellAmmo(ammo, player) ? FireResult.IMMEDIATE : FireResult.FAIL;
        }
        if (type != KogasaAbilityData.AmmoType.YH_DANMAKU
                && type != KogasaAbilityData.AmmoType.YH_LASER) {
            return FireResult.FAIL;
        }
        if (KogasaAbilityData.spellRequiresTarget(weapon)) return FireResult.PROJECTILE;

        int count = Math.max(1, shotCount(weapon));
        float spread = 3.0F;
        for (int i = 0; i < count; i++) {
            float yawOffset = count == 1 ? 0.0F : (i - (count - 1) / 2.0F) * spread;
            if (!spawnDanmaku(player, ammo, type, yawOffset)) return FireResult.FAIL;
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5F, 0.8F);
        return FireResult.IMMEDIATE;
    }

    /**
     * danmaku_unified 的纯符卡（SpellCardItem）作为弓弩弹药时直接释放它的弹幕形态。
     *
     * <p>不能调用 {@code SpellCardItem.use()}：它会把耐久写进物品，耗尽后还会扣 BattleResource.POWER；
     * 而塞进弓弩里的弹药是 NBT 副本，玩家根本无法修复它。作为弹药应当无限使用，只消耗箭矢与弓弩耐久。
     * 这里复刻 use() 的释放部分（SpellContainer.castSpell + 每次新建 PatternSpell），
     * 不碰物品耐久、冷却与 Power。</p>
     */
    private static boolean fireUnifiedPatternCard(ItemStack ammo, ServerPlayer player) {
        try {
            Object item = ammo.getItem();
            Object definition = item.getClass().getMethod("definition").invoke(item);
            Class<?> definitionType = Class.forName(
                    "net.reimaden.danmakuunified.spell.SpellCardDefinition");
            Class<?> patternType = Class.forName("net.reimaden.danmakuunified.spell.PatternSpell");
            var ctor = patternType.getConstructor(definitionType);
            Supplier<?> supplier = () -> {
                try {
                    return ctor.newInstance(definition);
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException(e);
                }
            };
            Class.forName("dev.xkmc.danmakuapi.content.spell.item.SpellContainer")
                    .getMethod("castSpell", ServerPlayer.class, Supplier.class,
                            net.minecraft.world.entity.LivingEntity.class)
                    .invoke(null, player, supplier, null);
            // 与 SpellCardItem.use() 相同的施放反馈（动作栏提示 + 音效），不涉及消耗。
            if (definition != null) {
                Object key = definition.getClass().getMethod("translationKey").invoke(definition);
                if (key instanceof String s) {
                    player.displayClientMessage(
                            net.minecraft.network.chat.Component.translatable(s), true);
                }
            }
            player.level().playSound(null, player.blockPosition(),
                    SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    /**
     * 兼容旧调用：只有立即释放才算 true。
     */
    public static boolean fireYh(ItemStack weapon, ServerPlayer player) {
        return fireAmmo(weapon, player) == FireResult.IMMEDIATE;
    }

    public static void markProjectile(AbstractArrow arrow, ItemStack weapon) {
        ItemStack ammo = KogasaAbilityData.getYhAmmo(weapon);
        KogasaAbilityData.AmmoType type = KogasaAbilityData.getAmmoType(weapon);
        if (ammo.isEmpty() || type == null) return;
        CompoundTag data = new CompoundTag();
        data.putString("Type", type.name());
        data.putBoolean("RequiresTarget", KogasaAbilityData.spellRequiresTarget(weapon));
        data.putBoolean("YhSpell", isYhSpellItem(ammo.getItem()));
        data.put("Ammo", ammo.copyWithCount(1).save(new CompoundTag()));
        arrow.getPersistentData().put("KogasaSpellAmmo", data);
    }

    public static boolean castOnImpact(AbstractArrow arrow, HitResult hit, ServerPlayer player) {
        if (!arrow.getPersistentData().contains("KogasaSpellAmmo", 10)) return false;
        CompoundTag payload = arrow.getPersistentData().getCompound("KogasaSpellAmmo");
        ItemStack ammo = ItemStack.of(payload.getCompound("Ammo"));
        KogasaAbilityData.AmmoType type;
        try {
            type = KogasaAbilityData.AmmoType.valueOf(payload.getString("Type"));
        } catch (RuntimeException ignored) {
            type = null;
        }
        if (ammo.isEmpty() || type == null) return false;

        // 需要瞄准的法术打在方块上时没有目标，直接保留普通箭矢作为退化。
        boolean requiresTarget = payload.getBoolean("RequiresTarget");
        boolean yhSpell = payload.getBoolean("YhSpell");
        if (type == KogasaAbilityData.AmmoType.SPELL
                && hit.getType() == HitResult.Type.BLOCK) {
            if (requiresTarget && yhSpell) showTargetRequired(player);
            arrow.getPersistentData().remove("KogasaSpellAmmo");
            return false;
        }

        // YH 的 requireTarget 会优先读 GrazeHelper 的会话目标；命中实体时补一次，
        // 避免玩家瞄准了目标但 serverGetTarget 仍未命中的情况。
        if (hit instanceof net.minecraft.world.phys.EntityHitResult entityHit
                && entityHit.getEntity() instanceof net.minecraft.world.entity.LivingEntity target) {
            try {
                Class<?> graze = Class.forName("dev.xkmc.youkaishomecoming.content.capability.GrazeHelper");
                graze.getMethod("addSession", net.minecraft.world.entity.player.Player.class,
                        net.minecraft.world.entity.LivingEntity.class).invoke(null, player, target);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }

        float oldYaw = player.getYRot();
        float oldPitch = player.getXRot();
        aimAt(player, hit.getLocation());
        boolean ok;
        try {
            if (type == KogasaAbilityData.AmmoType.YH_DANMAKU
                    || type == KogasaAbilityData.AmmoType.YH_LASER) {
                ok = spawnDanmaku(player, ammo, type, 0.0F);
            } else if (hit instanceof net.minecraft.world.phys.EntityHitResult entityHit
                    && entityHit.getEntity() instanceof net.minecraft.world.entity.LivingEntity target
                    && isYhSpellItem(ammo.getItem())) {
                // YH 的普通生物目标不能通过 Graze 校验，直接把命中实体交给 SpellContainer。
                ok = castYhAtTarget(ammo, player, target);
            } else {
                ok = castSpellAmmo(ammo, player);
            }
        } finally {
            player.setYRot(oldYaw);
            player.setXRot(oldPitch);
        }
        if (!ok && requiresTarget && yhSpell) showTargetRequired(player);
        arrow.getPersistentData().remove("KogasaSpellAmmo");
        return ok;
    }

    private static void showSoulInsufficient(ServerPlayer player) {
        // 复用 Goety 本体的提示文案（仪式与聚晶共用同一句“没有足够的灵魂能量”）。
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                        "info.goety.ritual.noSouls.fail")
                .withStyle(net.minecraft.ChatFormatting.RED), true);
    }

    private static void showTargetRequired(ServerPlayer player) {
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                        "message.kogasa_addiction.spell.requires_target")
                .withStyle(net.minecraft.ChatFormatting.RED), true);
    }

    private static void aimAt(ServerPlayer player, Vec3 target) {
        Vec3 eye = player.getEyePosition();
        Vec3 d = target.subtract(eye);
        double horizontal = Math.sqrt(d.x * d.x + d.z * d.z);
        float yaw = (float) (Math.toDegrees(Math.atan2(-d.x, d.z)));
        float pitch = (float) (-Math.toDegrees(Math.atan2(d.y, horizontal)));
        player.setYRot(yaw);
        player.setXRot(pitch);
    }

    private static boolean isYhSpellItem(Item item) {
        // 旧妖归是 ISpellItem/castSpell，新妖归与 unified 魔改是 isUnifiedSpell。
        return isUnifiedSpell(item) || implementsSpell(item);
    }

    /**
     * 从符卡物品的实例字段提取 ItemSpell 的 Supplier。
     * danmaku_api（新妖归）和旧妖归的字段布局相同：SpellItem 是 spell，CustomSpellItem 是 def。
     */
    private static Supplier<?> readSpellSupplier(Item item) {
        try {
            for (Class<?> type = item.getClass(); type != null; type = type.getSuperclass()) {
                try {
                    Field field = type.getDeclaredField("spell");
                    field.setAccessible(true);
                    Object value = field.get(item);
                    if (value instanceof Supplier<?> supplier) return supplier;
                } catch (NoSuchFieldException ignored) {
                }
                try {
                    Field field = type.getDeclaredField("def");
                    field.setAccessible(true);
                    Object data = field.get(item);
                    if (data != null) {
                        Method create = data.getClass().getMethod("createInstance");
                        return () -> {
                            try {
                                return create.invoke(data);
                            } catch (ReflectiveOperationException e) {
                                throw new RuntimeException(e);
                            }
                        };
                    }
                } catch (NoSuchFieldException ignored) {
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
        return null;
    }

    /**
     * 新妖归 danmaku_api 与 unified 魔改的委托符卡。
     * DelegatingSpellItem 自己继承 SpellItem 的 spell 字段是占位（返回 null），必须先拆回 delegate。
     */
    private static Supplier<?> unifiedSpellSupplier(Item item) {
        if (hasClassInHierarchy(item.getClass(), UNIFIED_DELEGATING)) {
            try {
                Object delegate = item.getClass().getMethod("delegateItem").invoke(item);
                if (delegate instanceof Item original && original != item) {
                    return unifiedSpellSupplier(original);
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
            return null;
        }
        return readSpellSupplier(item);
    }

    private static boolean castUnifiedSpell(ItemStack ammo, ServerPlayer player,
                                            net.minecraft.world.entity.LivingEntity target) {
        try {
            Supplier<?> supplier = unifiedSpellSupplier(ammo.getItem());
            if (supplier == null) return false;
            Class.forName("dev.xkmc.danmakuapi.content.spell.item.SpellContainer")
                    .getMethod("castSpell", ServerPlayer.class, Supplier.class,
                            net.minecraft.world.entity.LivingEntity.class)
                    .invoke(null, player, supplier, target);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    /** 旧妖归（youkaishomecoming 旧命名空间）：它自己的 castSpell，不消耗 Power。 */
    private static boolean castLegacyYhSpell(ItemStack ammo, ServerPlayer player) {
        try {
            Method method = ammo.getItem().getClass().getMethod("castSpell",
                    ItemStack.class, net.minecraft.world.entity.player.Player.class,
                    boolean.class, boolean.class);
            Object result = method.invoke(ammo.getItem(), ammo, player, false, false);
            return !(result instanceof Boolean b) || b;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    /** 旧妖归（youkaishomecoming 旧命名空间）的命中后指定目标释放。 */
    private static boolean castLegacyYhAtTarget(ItemStack ammo, ServerPlayer player,
                                                net.minecraft.world.entity.LivingEntity target) {
        try {
            Supplier<?> supplier = readSpellSupplier(ammo.getItem());
            if (supplier == null) return false;
            Class.forName("dev.xkmc.youkaishomecoming.content.spell.item.SpellContainer")
                    .getMethod("castSpell", ServerPlayer.class, Supplier.class,
                            net.minecraft.world.entity.LivingEntity.class)
                    .invoke(null, player, supplier, target);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    private static boolean castYhSpell(ItemStack ammo, ServerPlayer player) {
        if (isUnifiedSpell(ammo.getItem())) return castUnifiedSpell(ammo, player, null);
        return castLegacyYhSpell(ammo, player);
    }

    private static boolean castYhAtTarget(ItemStack ammo, ServerPlayer player,
                                          net.minecraft.world.entity.LivingEntity target) {
        if (isUnifiedSpell(ammo.getItem())) return castUnifiedSpell(ammo, player, target);
        return castLegacyYhAtTarget(ammo, player, target);
    }

    private static boolean castSpellAmmo(ItemStack ammo, ServerPlayer player) {
        try {
            if (isIssScroll(ammo.getItem())) return castIss(ammo, player);
            if (isGoetyFocus(ammo.getItem())) return castGoety(ammo, player);
            if (isArsSpell(ammo.getItem())) return castArs(ammo, player);
            if (isUnifiedSpell(ammo.getItem())) return castUnifiedSpell(ammo, player, null);
            if (implementsSpell(ammo.getItem())) return castLegacyYhSpell(ammo, player);
            return false;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    private static boolean castIss(ItemStack ammo, ServerPlayer player) throws ReflectiveOperationException {
        Class<?> containerType = Class.forName("io.redspace.ironsspellbooks.api.spells.ISpellContainer");
        Object container = containerType.getMethod("get", ItemStack.class).invoke(null, ammo);
        Object data = container.getClass().getMethod("getSpellAtIndex", int.class).invoke(container, 0);
        Object spell = data.getClass().getMethod("getSpell").invoke(data);
        int level = (int) data.getClass().getMethod("getLevel").invoke(data);
        Class<?> sourceType = Class.forName("io.redspace.ironsspellbooks.api.spells.CastSource");
        Object source = Enum.valueOf((Class) sourceType, player.isCreative() ? "SCROLL" : "SPELLBOOK");

        // 必须走 attemptInitiateCast：直接 castSpell 只会进入内部状态，不会真正执行
        // onCast/onServerCastComplete，所以会出现“扣了蓝但没效果”。
        boolean ok = (boolean) spell.getClass().getMethod("attemptInitiateCast",
                        ItemStack.class, int.class, Level.class,
                        net.minecraft.world.entity.player.Player.class,
                        sourceType, boolean.class, String.class)
                .invoke(spell, ammo, level, player.level(), player, source, false, "");
        return ok;
    }

    private static boolean castGoety(ItemStack ammo, ServerPlayer player) throws ReflectiveOperationException {
        Object spell = ammo.getItem().getClass().getMethod("getSpell").invoke(ammo.getItem());
        if (!player.isCreative()) {
            int cost = (int) spell.getClass().getMethod("soulCost",
                            net.minecraft.world.entity.LivingEntity.class, ItemStack.class)
                    .invoke(spell, player, ammo);
            Class<?> se = Class.forName("com.Polarice3.Goety.utils.SEHelper");
            int souls = (int) se.getMethod("getSESouls", net.minecraft.world.entity.player.Player.class)
                    .invoke(null, player);
            if (cost > 0) {
                if (souls < cost) {
                    showSoulInsufficient(player);
                    return false;
                }
                se.getMethod("decreaseSouls", net.minecraft.world.entity.player.Player.class, int.class)
                        .invoke(null, player, cost);
            }
        }
        Object stats = spell.getClass().getMethod("defaultStats").invoke(spell);
        Class<?> statType = Class.forName("com.Polarice3.Goety.common.magic.SpellStat");
        spell.getClass().getMethod("SpellResult", net.minecraft.server.level.ServerLevel.class,
                        net.minecraft.world.entity.LivingEntity.class, ItemStack.class, statType)
                .invoke(spell, player.level(), player, ammo, stats);
        return true;
    }

    private static boolean castArs(ItemStack ammo, ServerPlayer player) throws ReflectiveOperationException {
        Object caster = ammo.getItem().getClass().getMethod("getSpellCaster", ItemStack.class)
                .invoke(ammo.getItem(), ammo);
        Object result = caster.getClass().getMethod("castSpell", Level.class,
                        net.minecraft.world.entity.LivingEntity.class,
                        net.minecraft.world.InteractionHand.class,
                        net.minecraft.network.chat.Component.class)
                .invoke(caster, player.level(), player,
                        net.minecraft.world.InteractionHand.MAIN_HAND,
                        net.minecraft.network.chat.Component.empty());
        boolean ok = !(result instanceof net.minecraft.world.InteractionResultHolder<?> h)
                || h.getResult().consumesAction();
        return ok;
    }

    private static final TagKey<Item> REQUIRES_TARGET =
            TagKey.create(Registries.ITEM,
                    ResourceLocation.fromNamespaceAndPath("kogasa_addiction", "requires_target_spell_ammo"));

    public static boolean requiresTargetFor(ItemStack ammo) {
        return requiresTarget(ammo);
    }

    private static boolean requiresTarget(ItemStack ammo) {
        if (ammo.is(REQUIRES_TARGET)) return true;
        Item item = ammo.getItem();
        // danmaku_unified 的委托符卡自身 requireTarget 恒为 true（占位），要读被委托的原始物品。
        if (item.getClass().getName().equals(UNIFIED_DELEGATING)) {
            try {
                Object delegate = item.getClass().getMethod("delegateItem").invoke(item);
                if (delegate instanceof Item original) item = original;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }
        for (Class<?> type = item.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var field = type.getDeclaredField("requireTarget");
                field.setAccessible(true);
                return field.getBoolean(item);
            } catch (ReflectiveOperationException ignored) {
            }
        }
        if (isGoetyFocus(item)) {
            try {
                Object spell = item.getClass().getMethod("getSpell").invoke(item);
                for (Class<?> i : spell.getClass().getInterfaces()) {
                    if (i.getName().equals("com.Polarice3.Goety.api.magic.ITouchSpell")) return true;
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return false;
    }


}
