package net.kogasachan.kogasa_addiction.event.common;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.ability.KogasaAbility;
import net.kogasachan.kogasa_addiction.ability.KogasaAbilityData;
import net.kogasachan.kogasa_addiction.ability.KogasaAbilityHelper;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentData;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** 魔理沙：创造飞行、成长增伤、暴击翻倍、范围伤害与秒破。 */
@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MarisaAbilityHandler {

    private static final ThreadLocal<Boolean> CLEAVING = ThreadLocal.withInitial(() -> false);
    /** 当前正在被魔理沙工具破坏、等待接管掉落物的玩家。 */
    private static final ThreadLocal<ServerPlayer> MINING_PLAYER = new ThreadLocal<>();

    private MarisaAbilityHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        boolean fullSet = KogasaAbilityHelper.hasFullAbilityArmor(player, KogasaAbility.MARISA);
        if (fullSet) {
            if (!player.getAbilities().mayfly) {
                player.getAbilities().mayfly = true;
                player.getPersistentData().putBoolean("KogasaMarisaFlight", true);
            }
        } else if (player.getPersistentData().getBoolean("KogasaMarisaFlight")
                && !player.getAbilities().instabuild) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.getPersistentData().remove("KogasaMarisaFlight");
        }
        if (!player.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.onUpdateAbilities();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.isCanceled()) return;
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        ItemStack held = player.getMainHandItem();
        if (!KogasaEquipmentHelper.isKogasaEquipment(held)
                || !KogasaAbilityData.hasAbility(held, KogasaAbility.MARISA)) {
            return;
        }
        if (!(held.getItem() instanceof DiggerItem)
                || !player.hasCorrectToolForDrops(event.getState())) {
            return;
        }
        // 只标记本次工具挖掘；真正的掉落物由 Block.popResource 注入拦截。
        MINING_PLAYER.set(player);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            MINING_PLAYER.remove();
        }
    }

    /** 供 BlockDropCollectionMixin 读取当前工具挖掘者；非同一世界返回 null。 */
    public static ServerPlayer getMiningPlayer(Level level) {
        ServerPlayer player = MINING_PLAYER.get();
        return player != null && player.level() == level && player.isAlive() ? player : null;
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();
        if (!KogasaEquipmentHelper.isKogasaEquipment(held)
                || !KogasaAbilityData.hasAbility(held, KogasaAbility.MARISA)) {
            return;
        }
        if (player.hasCorrectToolForDrops(event.getState())) {
            // 硬度视为 1；速度给足，约等于瞬间破坏。
            event.setNewSpeed(30.0F);
        }
    }

    @SubscribeEvent
    public static void onCritical(CriticalHitEvent event) {
        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();
        if (!KogasaEquipmentHelper.isKogasaEquipment(held)
                || !KogasaAbilityData.hasAbility(held, KogasaAbility.MARISA)) {
            return;
        }
        event.setDamageModifier(event.getDamageModifier() * 2.0F);
    }

    /**
     * 参考天子/恋恋：接管箭矢命中，免疫弹射物的实体也能吃到魔理沙远程增伤。
     */
    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof AbstractArrow arrow)) return;
        if (!(event.getRayTraceResult() instanceof EntityHitResult hitResult)) return;
        if (!(hitResult.getEntity() instanceof LivingEntity target)) return;
        if (!(arrow.getOwner() instanceof ServerPlayer player)) return;
        if (arrow.getPersistentData().getBoolean(KogasaAbilityData.PROJECTILE_KOISHI)
                || arrow.getPersistentData().getBoolean(KogasaAbilityData.PROJECTILE_TENSHI)) return;

        ItemStack held = player.getMainHandItem();
        if (!KogasaEquipmentHelper.isKogasaEquipment(held)
                || !KogasaAbilityData.hasAbility(held, KogasaAbility.MARISA)) return;

        event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
        double growth = Math.max(0.0D, KogasaEquipmentData.getGrowth(held));
        float damage = (float) (arrow.getDeltaMovement().length() * arrow.getBaseDamage());
        if (arrow.isCritArrow()) damage *= 1.5F;
        boolean immune = target instanceof EnderMan
                || (target instanceof WitherBoss wither && wither.isPowered())
                || target instanceof EnderDragon;
        damage *= (float) (immune ? 10.0D : 1.0D + Math.max(growth, 2.0D));
        target.hurt(createKoishiSource(player), damage);

        if (arrow.getKnockback() > 0) {
            var vec = arrow.getDeltaMovement().normalize().scale(arrow.getKnockback() * 0.6D);
            target.push(vec.x, 0.1D, vec.z);
        }
        if (arrow.isOnFire()) target.setSecondsOnFire(5);
        arrow.discard();
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (event.getSource().is(KoishiRangedAbilityHandler.KOISHI_RANGED)) return;

        ItemStack held = player.getMainHandItem();
        boolean marisaWeapon = KogasaEquipmentHelper.isKogasaEquipment(held)
                && KogasaAbilityData.hasAbility(held, KogasaAbility.MARISA);
        boolean marisaArmor = KogasaAbilityHelper.hasFullAbilityArmor(player, KogasaAbility.MARISA);
        if (!marisaWeapon && !marisaArmor) return;

        double growth = Math.max(0.0D, KogasaEquipmentData.getGrowth(held));
        boolean projectile = event.getSource().getDirectEntity() instanceof Projectile;

        if (marisaWeapon) {
            double multiplier = projectile
                    ? 1.0D + Math.max(growth, 2.0D)
                    : 1.0D + Math.max(growth, 0.25D);
            event.setAmount((float) (event.getAmount() * multiplier));
        }

        // 任意伤害触发：按成长值概率消耗一次耐久，再增伤成长值数额。
        if (marisaArmor && growth > 0.0D
                && player.getRandom().nextDouble() < Math.min(1.0D, growth)) {
            consumeMarisaDurability(player);
            event.setAmount((float) (event.getAmount() * (1.0D + growth)));
        }

        // 远程零伤害：切到与恋恋一致的穿甲伤害类型，总增伤 1000%。
        if (projectile && event.getAmount() <= 0.0F) {
            event.setCanceled(true);
            target.hurt(createKoishiSource(player),
                    (float) Math.max(1.0D, growth * 10.0D));
            return;
        }

        // 3 格内同类非自身、非自己宠物，受一半伤害。
        if (!CLEAVING.get()) {
            CLEAVING.set(true);
            try {
                List<LivingEntity> nearby = target.level().getEntitiesOfClass(
                        LivingEntity.class, target.getBoundingBox().inflate(3.0D),
                        e -> e != target && e.isAlive() && e.getType() == target.getType()
                                && !(e instanceof OwnableEntity ownable
                                && player.getUUID().equals(ownable.getOwnerUUID())));
                for (LivingEntity other : nearby) {
                    other.hurt(player.damageSources().playerAttack(player), event.getAmount() * 0.5F);
                }
            } finally {
                CLEAVING.set(false);
            }
        }
    }

    private static DamageSource createKoishiSource(ServerPlayer player) {
        return new DamageSource(
                player.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(KoishiRangedAbilityHandler.KOISHI_RANGED),
                player, player);
    }

    private static void consumeMarisaDurability(ServerPlayer player) {
        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = player.getItemBySlot(slot);
            if (KogasaEquipmentHelper.isKogasaEquipment(stack)
                    && KogasaAbilityData.hasAbility(stack, KogasaAbility.MARISA)) {
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(slot));
                return;
            }
        }
    }
}
