package net.kogasachan.kogasa_addiction.event.common;

import net.kogasachan.kogasa_addiction.Config;
import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.ability.KogasaAbility;
import net.kogasachan.kogasa_addiction.ability.KogasaAbilityHelper;
import net.kogasachan.kogasa_addiction.item.armor.HisouArmorItem;
import net.kogasachan.kogasa_addiction.item.kind.KogasaEquipmentKind;
import net.kogasachan.kogasa_addiction.item.kind.KogasaEquipmentKinds;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecialization;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecializations;
import net.kogasachan.kogasa_addiction.network.HisouSyncPacket;
import net.kogasachan.kogasa_addiction.network.PacketHandler;
import net.kogasachan.kogasa_addiction.util.KogasaAdvancementHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 绯想天衣：气质、单件效果、绯想天与绯想剑联动。
 */
@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class KogasaHisouHandler {

    private static final String TEMPERAMENT = "KogasaHisouTemperament";
    private static final String LAST_GAIN = "KogasaHisouLastGain";
    private static final String LAST_DECAY = "KogasaHisouLastDecay";
    private static final String LAST_HURT = "KogasaHisouLastHurt";
    private static final String LAST_SLAM = "KogasaHisouLastSlam";
    private static final String AWAKENING_UNTIL = "KogasaHisouAwakeningUntil";
    private static final String COOLDOWN_UNTIL = "KogasaHisouCooldownUntil";
    private static final String LAST_SYNC = "KogasaHisouLastSync";
    private static final String SYNC_VISIBLE = "KogasaHisouSyncVisible";
    private static final String LAST_ACTIVATION_HINT = "KogasaHisouLastActivationHint";

    /** 按住右键时原版每 4 tick 就会再触发一次 RightClickItem，提示按这个间隔节流 */
    private static final long HINT_INTERVAL = 20L;

    private static final UUID SET_ARMOR = UUID.fromString("a1b2c3d4-1111-4a2b-8c3d-5e6f708192a3");
    private static final UUID SET_TOUGHNESS = UUID.fromString("a1b2c3d4-2222-4a2b-8c3d-5e6f708192a3");
    private static final UUID SET_KNOCKBACK = UUID.fromString("a1b2c3d4-3333-4a2b-8c3d-5e6f708192a3");
    private static final UUID AWAKENING_DAMAGE = UUID.fromString("a1b2c3d4-4444-4a2b-8c3d-5e6f708192a3");
    private static final UUID AWAKENING_SPEED = UUID.fromString("a1b2c3d4-5555-4a2b-8c3d-5e6f708192a3");
    private static final UUID BOOTS_STEP = UUID.fromString("a1b2c3d4-6666-4a2b-8c3d-5e6f708192a3");

    private static final ThreadLocal<Boolean> SHOCKWAVE = ThreadLocal.withInitial(() -> false);
    private static final Map<UUID, Float> LAST_FALL_DISTANCE = new HashMap<>();

    private KogasaHisouHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.level().isClientSide) return;

        long now = player.level().getGameTime();
        trackFall(player);
        boolean enabled = Config.HISOU_RAIMENT_ENABLED.get();
        boolean full = enabled && isFullSet(player);
        long awakeningUntil = player.getPersistentData().getLong(AWAKENING_UNTIL);
        boolean awakening = full && awakeningUntil > now;
        int temperament = getTemperament(player);

        sync(player, Attributes.ARMOR, SET_ARMOR, "Hisou raiment armor",
                full ? Config.HISOU_SET_ARMOR_BONUS.get() : 0.0D,
                AttributeModifier.Operation.MULTIPLY_TOTAL);
        sync(player, Attributes.ARMOR_TOUGHNESS, SET_TOUGHNESS, "Hisou raiment toughness",
                full ? Config.HISOU_SET_TOUGHNESS_BONUS.get() : 0.0D,
                AttributeModifier.Operation.MULTIPLY_TOTAL);
        sync(player, Attributes.KNOCKBACK_RESISTANCE, SET_KNOCKBACK, "Hisou raiment knockback",
                full ? Config.HISOU_SET_KNOCKBACK_BONUS.get() : 0.0D,
                AttributeModifier.Operation.ADDITION);
        sync(player, Attributes.ATTACK_DAMAGE, AWAKENING_DAMAGE, "Hisou awakening damage",
                awakening ? Config.HISOU_AWAKENING_DAMAGE.get() : 0.0D,
                AttributeModifier.Operation.MULTIPLY_TOTAL);
        sync(player, Attributes.ATTACK_SPEED, AWAKENING_SPEED, "Hisou awakening speed",
                awakening ? Config.HISOU_AWAKENING_SPEED.get() : 0.0D,
                AttributeModifier.Operation.MULTIPLY_TOTAL);

        if (awakeningUntil > 0L && awakeningUntil <= now) {
            player.getPersistentData().putLong(AWAKENING_UNTIL, 0L);
            message(player, "message.kogasa_addiction.hisou.awakening_end");
        }

        if (!full) {
            if (temperament > 0 && now - player.getPersistentData().getLong(LAST_DECAY)
                    >= Config.HISOU_DECAY_INTERVAL.get()) {
                temperament = Math.max(0, temperament - 1);
                player.getPersistentData().putInt(TEMPERAMENT, temperament);
                player.getPersistentData().putLong(LAST_DECAY, now);
            }
            syncHud(player, false, temperament, 0, now);
            return;
        }

        if (now - player.getPersistentData().getLong(LAST_GAIN) >= 20L) {
            int gain = 0;
            boolean sky = player.getY() >= 120.0D
                    && player.level().canSeeSky(player.blockPosition())
                    && player.getDeltaMovement().horizontalDistanceSqr() > 0.0025D;
            if (sky) {
                gain += Config.HISOU_SKY_GAIN.get();
                gain += Config.HISOU_HELMET_GAIN.get();
            }
            if (sky && player.level().isThundering()) {
                gain += Config.HISOU_THUNDER_GAIN.get();
            }
            if (isHoldingHisouSword(player)) {
                gain += Config.HISOU_SWORD_GAIN.get();
            }
            if (gain > 0) {
                gain = (int) Math.ceil(gain * tenshiGainMultiplier(player));
                temperament = Math.min(Config.HISOU_TEMPERAMENT_MAX.get(), temperament + gain);
                player.getPersistentData().putInt(TEMPERAMENT, temperament);
                player.getPersistentData().putLong(LAST_GAIN, now);
            }
        }

        if ((player.getY() < 60.0D || player.isInWater())
                && now - player.getPersistentData().getLong(LAST_DECAY)
                >= Config.HISOU_DECAY_INTERVAL.get()) {
            temperament = Math.max(0, temperament - 1);
            player.getPersistentData().putInt(TEMPERAMENT, temperament);
            player.getPersistentData().putLong(LAST_DECAY, now);
        }

        syncHud(player, full, temperament, (int) Math.max(0L, awakeningUntil - now), now);
    }

    @SubscribeEvent
    public static void onAttribute(ItemAttributeModifierEvent event) {
        if (!Config.HISOU_RAIMENT_ENABLED.get()) return;
        // 注意：原版 tooltip 会对所有 EquipmentSlot 依次调用 getAttributeModifiers，
        // 头盔/胸甲/护腿在“脚部”这一轮也会触发 ItemAttributeModifierEvent。
        // 必须同时确认这件护甲本身就是靴子，否则它们也会显示（且只在错误的脚部槽位显示）台阶属性。
        if (event.getSlotType() == EquipmentSlot.FEET
                && event.getItemStack().getItem() instanceof HisouArmorItem armor
                && armor.getEquipmentSlot() == EquipmentSlot.FEET) {
            double step = Config.HISOU_BOOTS_STEP.get();
            if (step > 0.0D) {
                event.addModifier(ForgeMod.STEP_HEIGHT_ADDITION.get(),
                        new AttributeModifier(BOOTS_STEP, "Hisou boots step", step,
                                AttributeModifier.Operation.ADDITION));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!Config.HISOU_RAIMENT_ENABLED.get() || player.level().isClientSide) return;

        if (trySlam(player, event.getDistance(), event)) return;

        if (isPiece(player, EquipmentSlot.FEET) && getTemperament(player) >= 25) {
            event.setDamageMultiplier(event.getDamageMultiplier()
                    * Config.HISOU_BOOTS_FALL_REDUCTION.get().floatValue());
        }
    }

    /**
     * 创造模式不会触发 LivingFallEvent，因此每 tick 记录下落高度，并在落地时补一次判定。
     */
    private static void trackFall(ServerPlayer player) {
        UUID uuid = player.getUUID();
        float previous = LAST_FALL_DISTANCE.getOrDefault(uuid, 0.0F);
        if (player.onGround()) {
            if (previous >= 3.0F) {
                trySlam(player, previous, null);
            }
            LAST_FALL_DISTANCE.put(uuid, 0.0F);
        } else {
            LAST_FALL_DISTANCE.put(uuid, player.fallDistance);
        }
    }

    private static boolean trySlam(ServerPlayer player, float distance, LivingFallEvent event) {
        if (distance < 3.0F
                || !player.isShiftKeyDown()
                || !isPiece(player, EquipmentSlot.LEGS)) {
            return false;
        }

        long now = player.level().getGameTime();
        int temperament = getTemperament(player);
        long lastSlam = player.getPersistentData().getLong(LAST_SLAM);
        boolean ready = lastSlam == 0L
                || now - lastSlam >= Config.HISOU_SLAM_COOLDOWN.get();

        if (temperament < Config.HISOU_SLAM_COST.get()) {
            message(player, "message.kogasa_addiction.hisou.slam_charge",
                    Config.HISOU_SLAM_COST.get());
            return false;
        }
        if (!ready) {
            message(player, "message.kogasa_addiction.hisou.slam_cooldown");
            return false;
        }

        player.getPersistentData().putInt(TEMPERAMENT, temperament - Config.HISOU_SLAM_COST.get());
        player.getPersistentData().putLong(LAST_SLAM, now);
        LAST_FALL_DISTANCE.put(player.getUUID(), 0.0F);
        if (event != null) event.setDamageMultiplier(0.0F);

        double radius = Config.HISOU_SLAM_RADIUS.get();
        float damage = Config.HISOU_SLAM_DAMAGE.get().floatValue();
        ServerLevel level = (ServerLevel) player.level();
        int killed = 0;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(radius),
                target -> target != player && target.isAlive() && !isFriendly(player, target))) {
            if (target.hurt(player.damageSources().playerAttack(player), damage)) {
                if (!target.isAlive()) killed++;
                target.knockback(0.5D, player.getX() - target.getX(), player.getZ() - target.getZ());
            }
        }
        if (killed >= 5 && isFullSet(player)) {
            KogasaAdvancementHelper.grant(player, "all_people_fly_to_sky");
        }
        level.sendParticles(ParticleTypes.CRIT, player.getX(), player.getY() + 0.2D, player.getZ(),
                36, radius * 0.25D, 0.2D, radius * 0.25D, 0.05D);
        message(player, "message.kogasa_addiction.hisou.slam");
        return true;
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!Config.HISOU_RAIMENT_ENABLED.get()) return;

        if (event.getEntity() instanceof ServerPlayer player && event.getAmount() > 0.0F) {
            int temperament = getTemperament(player);
            long now = player.level().getGameTime();

            if (isPiece(player, EquipmentSlot.CHEST)
                    && temperament >= 50
                    && event.getSource().is(DamageTypeTags.IS_FIRE)) {
                event.setAmount(event.getAmount()
                        * Config.HISOU_CHEST_FIRE_REDUCTION.get().floatValue());
            }

            if (isPiece(player, EquipmentSlot.CHEST)
                    && temperament >= 80
                    && event.getSource().getEntity() instanceof LivingEntity attacker
                    && attacker != player) {
                attacker.setSecondsOnFire(2);
            }

            if (isFullSet(player)
                    && now - player.getPersistentData().getLong(LAST_HURT) >= 10L) {
                player.getPersistentData().putLong(LAST_HURT, now);
                addTemperament(player, Config.HISOU_HURT_GAIN.get());
            }
            return;
        }

        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (!isFullSet(player) || !isHoldingHisouSword(player)) return;

        if (!SHOCKWAVE.get()) {
            addTemperament(player, 2);
        }

        long awakeningUntil = player.getPersistentData().getLong(AWAKENING_UNTIL);
        if (awakeningUntil <= player.level().getGameTime() || SHOCKWAVE.get()) return;
        if (event.isCanceled() || event.getAmount() <= 0.0F) return;

        SHOCKWAVE.set(true);
        try {
            ServerLevel level = (ServerLevel) player.level();
            double radius = Config.HISOU_SHOCKWAVE_RADIUS.get();
            float damage = event.getAmount() * Config.HISOU_SHOCKWAVE_RATIO.get().floatValue();
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(radius),
                    target -> target != player && target != event.getEntity()
                            && target.isAlive() && !isFriendly(player, target))) {
                target.hurt(player.damageSources().playerAttack(player), damage);
            }
            level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1.0D, player.getZ(),
                    24, radius * 0.2D, 0.2D, radius * 0.2D, 0.02D);
        } finally {
            SHOCKWAVE.set(false);
        }
    }

    @SubscribeEvent
    public static void onUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!Config.HISOU_RAIMENT_ENABLED.get() || !isFullSet(player)) return;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(event.getItem().getItem());
        if (id != null && "arcadiandream".equals(id.getNamespace())
                && "heavenly_peach".equals(id.getPath())) {
            addTemperament(player, Config.HISOU_PEACH_GAIN.get());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClick(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!Config.HISOU_RAIMENT_ENABLED.get() || !player.isShiftKeyDown()) return;
        if (!isFullSet(player) || !isAwakeningCatalyst(player)) return;

        long now = player.level().getGameTime();
        int temperament = getTemperament(player);
        int max = Config.HISOU_TEMPERAMENT_MAX.get();

        // 绯想天持续期间不再拦截右键：外模组绯想剑（如幻想乡遗物的两种绯想剑）
        // 有自己独特的右键 / 潜行右键攻击，事件必须继续传递下去。
        // 这里只静默返回，避免按住右键时每 4 tick 重复提示“需要满气质”。
        if (player.getPersistentData().getLong(AWAKENING_UNTIL) > now) {
            return;
        }

        if (temperament < max) {
            hint(player, now, "message.kogasa_addiction.hisou.awakening_charge",
                    temperament, max);
            return;
        }
        long cooldownUntil = player.getPersistentData().getLong(COOLDOWN_UNTIL);
        if (now < cooldownUntil) {
            long seconds = Math.max(1L, (cooldownUntil - now + 19L) / 20L);
            hint(player, now, "message.kogasa_addiction.hisou.awakening_cooldown", seconds);
            return;
        }

        player.getPersistentData().putInt(TEMPERAMENT, 0);
        player.getPersistentData().putLong(AWAKENING_UNTIL,
                now + Config.HISOU_AWAKENING_DURATION.get());
        player.getPersistentData().putLong(COOLDOWN_UNTIL,
                now + Config.HISOU_AWAKENING_COOLDOWN.get());

        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        message(player, "message.kogasa_addiction.hisou.awakening_start");
        syncHud(player, true, 0, Config.HISOU_AWAKENING_DURATION.get(), now);
        ServerLevel level = (ServerLevel) player.level();
        level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1.0D, player.getZ(),
                48, 0.8D, 0.8D, 0.8D, 0.08D);
        level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0D, player.getZ(),
                24, 0.6D, 0.6D, 0.6D, 0.03D);
    }

    private static void sync(Player player, Attribute attribute, UUID id, String name,
                             double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        AttributeModifier existing = instance.getModifier(id);
        if (amount <= 0.0001D) {
            if (existing != null) instance.removeModifier(id);
            return;
        }
        if (existing == null
                || existing.getOperation() != operation
                || Math.abs(existing.getAmount() - amount) > 0.0001D) {
            if (existing != null) instance.removeModifier(id);
            instance.addTransientModifier(new AttributeModifier(id, name, amount, operation));
        }
    }

    private static boolean isPiece(Player player, EquipmentSlot slot) {
        return KogasaSpecializations.specialization(player.getItemBySlot(slot))
                == KogasaSpecialization.HISOU;
    }

    public static boolean isFullSet(Player player) {
        return isPiece(player, EquipmentSlot.HEAD)
                && isPiece(player, EquipmentSlot.CHEST)
                && isPiece(player, EquipmentSlot.LEGS)
                && isPiece(player, EquipmentSlot.FEET);
    }

    private static boolean isHoldingHisouSword(Player player) {
        return isHisouSword(player.getMainHandItem());
    }

    public static boolean isAwakeningCatalyst(Player player) {
        ItemStack held = player.getMainHandItem();
        if (isHisouSword(held)) return true;
        if (!KogasaAbilityHelper.isEquipmentWithAbility(held, KogasaAbility.TENSHI)) return false;
        KogasaEquipmentKind kind = KogasaEquipmentKinds.of(held);
        return kind == KogasaEquipmentKind.SWORD
                || kind == KogasaEquipmentKind.KNIFE
                || kind == KogasaEquipmentKind.AXE
                || kind == KogasaEquipmentKind.FUMO;
    }

    private static double tenshiGainMultiplier(Player player) {
        int pieces = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (KogasaAbilityHelper.hasAbilityInSlot(player, slot, KogasaAbility.TENSHI)) {
                pieces++;
            }
        }
        double multiplier = 1.0D
                + pieces * Config.HISOU_TENSHI_ARMOR_GAIN_BONUS.get();
        if (pieces >= 4) {
            multiplier += Config.HISOU_TENSHI_FULL_GAIN_BONUS.get();
        }
        return multiplier;
    }

    /**
     * 视为“绯想之剑”的物品：
     * 本家 Arcadian Dream，以及 Kaguya（绯想之剑）与 Gensokyo Relics（绯想之剑 / 绯想之剑·改）。
     * 这些物品不一定是本模组装备，但都可以作为绯想天的发动载体。
     */
    private static final Set<ResourceLocation> HISOU_SWORD_IDS = Set.of(
            ResourceLocation.fromNamespaceAndPath("arcadiandream", "hisou_sword"),
            ResourceLocation.fromNamespaceAndPath("kaguya", "hisou_sword"),
            ResourceLocation.fromNamespaceAndPath("gensokyo-relics", "hisou_sword"),
            ResourceLocation.fromNamespaceAndPath("gensokyo-relics", "hisou_sword_revised"));

    private static boolean isHisouSword(ItemStack stack) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id != null && HISOU_SWORD_IDS.contains(id);
    }

    private static boolean isFriendly(Player player, LivingEntity target) {
        if (target == player) return true;
        if (target instanceof Player other) {
            return !((ServerLevel) player.level()).getServer().isPvpAllowed()
                    || player.isAlliedTo(other);
        }
        if (player.isAlliedTo(target)) return true;
        return target instanceof OwnableEntity ownable
                && player.getUUID().equals(ownable.getOwnerUUID());
    }

    private static void syncHud(ServerPlayer player, boolean visible, int temperament,
                                int awakeningTicks, long now) {
        boolean wasVisible = player.getPersistentData().getBoolean(SYNC_VISIBLE);
        long lastSync = player.getPersistentData().getLong(LAST_SYNC);
        if (now - lastSync < 10L && wasVisible == visible) return;

        player.getPersistentData().putLong(LAST_SYNC, now);
        player.getPersistentData().putBoolean(SYNC_VISIBLE, visible);
        int cooldown = (int) Math.max(0L,
                player.getPersistentData().getLong(COOLDOWN_UNTIL) - now);
        PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player),
                new HisouSyncPacket(visible, temperament,
                        Config.HISOU_TEMPERAMENT_MAX.get(), awakeningTicks, cooldown));
    }

    public static int getTemperament(Player player) {
        return Math.max(0, Math.min(Config.HISOU_TEMPERAMENT_MAX.get(),
                player.getPersistentData().getInt(TEMPERAMENT)));
    }

    private static void addTemperament(ServerPlayer player, int amount) {
        if (amount <= 0) return;
        int next = Math.min(Config.HISOU_TEMPERAMENT_MAX.get(), getTemperament(player) + amount);
        player.getPersistentData().putInt(TEMPERAMENT, next);
    }

    public static void setTemperament(ServerPlayer player, int value) {
        int clamped = Math.max(0, Math.min(Config.HISOU_TEMPERAMENT_MAX.get(), value));
        player.getPersistentData().putInt(TEMPERAMENT, clamped);
    }

    private static void message(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(key, args), true);
    }

    /**
     * 带节流的发动提示：按住右键时 RightClickItem 会反复触发，同一提示每秒最多显示一次。
     */
    private static void hint(ServerPlayer player, long now, String key, Object... args) {
        CompoundTag data = player.getPersistentData();
        if (now - data.getLong(LAST_ACTIVATION_HINT) < HINT_INTERVAL) {
            return;
        }
        data.putLong(LAST_ACTIVATION_HINT, now);
        message(player, key, args);
    }
}
