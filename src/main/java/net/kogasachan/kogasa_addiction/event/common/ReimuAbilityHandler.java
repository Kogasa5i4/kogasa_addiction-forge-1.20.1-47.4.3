package net.kogasachan.kogasa_addiction.event.common;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.ability.KogasaAbility;
import net.kogasachan.kogasa_addiction.ability.KogasaAbilityData;
import net.kogasachan.kogasa_addiction.ability.KogasaAbilityHelper;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** 灵梦：无惯性飞行、耐久减免、破甲近战、追踪远程。 */
@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ReimuAbilityHandler {

    public static final ResourceKey<DamageType> REIMU_MELEE = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(KogasaAddiction.MODID, "reimu_melee"));

    private ReimuAbilityHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;

        boolean fullSet = KogasaAbilityHelper.hasFullAbilityArmor(player, KogasaAbility.REIMU);
        CompoundTag data = player.getPersistentData();
        if (fullSet) {
            if (!player.getAbilities().mayfly) {
                player.getAbilities().mayfly = true;
                data.putBoolean("KogasaReimuFlight", true);
            }
        } else if (data.getBoolean("KogasaReimuFlight") && !player.getAbilities().instabuild) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            data.remove("KogasaReimuFlight");
        }

        if (!player.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.onUpdateAbilities();
        }
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        ItemStack held = event.getEntity().getMainHandItem();
        if (!KogasaEquipmentHelper.isKogasaEquipment(held)
                || !KogasaAbilityData.hasAbility(held, KogasaAbility.REIMU)) {
            return;
        }
        if (event.getEntity().hasCorrectToolForDrops(event.getState())) {
            event.setNewSpeed(event.getNewSpeed() * 2.0F);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (event.getSource().is(REIMU_MELEE)) return;

        ItemStack held = player.getMainHandItem();
        if (!KogasaEquipmentHelper.isKogasaEquipment(held)
                || !KogasaAbilityData.hasAbility(held, KogasaAbility.REIMU)) {
            return;
        }

        if (!(event.getSource().getDirectEntity() instanceof Projectile projectile)) {
            // 近战：不做 re-hurt（会在事件内再次触发受击/无敌帧导致 0 伤害），
            // 直接按目标护甲值反推，把护甲减免的部分补回来。
            LivingEntity target = event.getEntity();
            float amount = event.getAmount();
            float armor = target.getArmorValue();
            float toughness = (float) target.getAttributeValue(
                    net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS);
            float afterArmor = net.minecraft.world.damagesource.CombatRules
                    .getDamageAfterAbsorb(amount, armor, toughness);
            if (afterArmor > 0.0F && afterArmor < amount) {
                event.setAmount(amount * (amount / afterArmor));
            }
            return;
        }

        // 远程：非激光弹幕按成长值增伤；激光只保留基础伤害。
        if (!isLaser(projectile)) {
            double growth = Math.max(0.0D, net.kogasachan.kogasa_addiction.util.KogasaEquipmentData
                    .getGrowth(held));
            event.setAmount((float) (event.getAmount() * (1.0D + growth)));
        }
    }

    /**
     * 每 tick 让灵梦玩家的弹射物轻微转向准星方向最近的目标。
     */
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = event.getServer();
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (!(entity instanceof Projectile projectile) || !projectile.isAlive()) continue;
                if (!(projectile.getOwner() instanceof ServerPlayer player)) continue;

                ItemStack held = player.getMainHandItem();
                if (!KogasaEquipmentHelper.isKogasaEquipment(held)
                        || !KogasaAbilityData.hasAbility(held, KogasaAbility.REIMU)) {
                    continue;
                }

                LivingEntity target = findAimTarget(player, projectile);
                if (target == null) continue;

                Vec3 motion = projectile.getDeltaMovement();
                double speed = motion.length();
                if (speed < 0.05D) continue;
                Vec3 desired = target.getEyePosition().subtract(projectile.position()).normalize().scale(speed);
                projectile.setDeltaMovement(motion.scale(0.35D).add(desired.scale(0.65D)));
            }
        }
    }

    private static LivingEntity findAimTarget(ServerPlayer player, Projectile projectile) {
        Vec3 look = player.getLookAngle().normalize();
        List<LivingEntity> candidates = player.level().getEntitiesOfClass(
                LivingEntity.class,
                new AABB(projectile.position(), projectile.position()).inflate(50.0D),
                e -> e != player && e.isAlive() && !(e instanceof OwnableEntity ownable
                        && player.getUUID().equals(ownable.getOwnerUUID())));
        LivingEntity best = null;
        double bestDot = 0.2D;
        for (LivingEntity candidate : candidates) {
            Vec3 to = candidate.getEyePosition().subtract(player.getEyePosition()).normalize();
            double dot = look.dot(to);
            if (dot > bestDot) {
                bestDot = dot;
                best = candidate;
            }
        }
        return best;
    }

    public static DamageSource createReimuSource(ServerPlayer player, Entity direct) {
        return new DamageSource(
                player.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(REIMU_MELEE),
                direct, player);
    }

    private static boolean isLaser(Projectile projectile) {
        String name = projectile.getClass().getSimpleName().toLowerCase();
        return name.contains("laser") || name.contains("beam");
    }
}
