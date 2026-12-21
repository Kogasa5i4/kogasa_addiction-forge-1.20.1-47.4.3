package net.kogasachan.kogasa_addiction_compat.compat;

import net.kogasachan.kogasa_addiction.util.KogasaOrbs;
import net.kogasachan.kogasa_addiction.util.KogasaOrbs.AppliedOrb;
import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.WeakHashMap;

/**
 * Runtime behavior of potion-bearing upgrade orbs:
 * <ul>
 *   <li>Attacking with a main-hand item: applies the orb effects to the victim.</li>
 *   <li>Breaking a block with a digging tool: applies the orb effects to the player.</li>
 *   <li>Armor: when a worn piece carries the orb, keeps its non-instant effects active by
 *       refreshing them at their low-duration threshold.</li>
 * </ul>
 * Every activation consumes durability according to {@link OrbPotionData#durabilityCost};
 * multi-target hits in one tick share a single charge. Creative mode follows vanilla
 * {@code hurtAndBreak} behavior (no durability loss, effects still apply). Instant effects
 * cannot be maintained on armor and are skipped there.
 */
@Mod.EventBusSubscriber(modid = KogasaCompatAddon.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class OrbPotionHandler {

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    /** Durability is charged once per player per game tick; every swept victim still gets the effects. */
    private static final WeakHashMap<ServerPlayer, Integer> LAST_ATTACK_TICK = new WeakHashMap<>();

    private OrbPotionHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onAttack(LivingDamageEvent event) {
        if (event.isCanceled()) return;
        if (!(event.getSource().getDirectEntity() instanceof ServerPlayer attacker)) return;
        LivingEntity target = event.getEntity();
        ItemStack weapon = attacker.getMainHandItem();
        if (weapon.isEmpty() || KogasaOrbs.getAppliedOrbs(weapon).isEmpty()) return;

        int totalCost = 0;
        boolean anyApplied = false;
        for (AppliedOrb applied : KogasaOrbs.getAppliedOrbs(weapon)) {
            for (MobEffectInstance stored : OrbPotionData.effectsOf(applied.orb())) {
                MobEffect effect = stored.getEffect();
                if (effect == null) continue;

                if (effect.isInstantenous()) {
                    effect.applyInstantenousEffect(attacker, attacker, target,
                            stored.getAmplifier(), 0.5D);
                    totalCost += OrbPotionData.durabilityCost(stored);
                    anyApplied = true;
                } else if (stored.isInfiniteDuration() || stored.getDuration() > 0) {
                    if (target.addEffect(new MobEffectInstance(stored))) {
                        totalCost += OrbPotionData.durabilityCost(stored);
                        anyApplied = true;
                    }
                }
            }
        }

        if (!anyApplied) return;
        // One durability charge per player tick, but every swept victim still receives the effect.
        Integer chargedTick = LAST_ATTACK_TICK.get(attacker);
        if (chargedTick != null && chargedTick == attacker.tickCount) return;
        LAST_ATTACK_TICK.put(attacker, attacker.tickCount);
        weapon.hurtAndBreak(totalCost, attacker,
                player -> player.broadcastBreakEvent(EquipmentSlot.MAINHAND));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.isCanceled()) return;
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        ItemStack tool = player.getMainHandItem();
        if (tool.isEmpty() || !isDiggingTool(tool)) return;
        if (KogasaOrbs.getAppliedOrbs(tool).isEmpty()) return;

        int totalCost = 0;
        for (AppliedOrb applied : KogasaOrbs.getAppliedOrbs(tool)) {
            for (MobEffectInstance stored : OrbPotionData.effectsOf(applied.orb())) {
                MobEffect effect = stored.getEffect();
                if (effect == null) continue;

                if (effect.isInstantenous()) {
                    effect.applyInstantenousEffect(player, player, player,
                            stored.getAmplifier(), 0.5D);
                    totalCost += OrbPotionData.durabilityCost(stored);
                } else if (stored.isInfiniteDuration() || stored.getDuration() > 0) {
                    if (player.addEffect(new MobEffectInstance(stored))) {
                        totalCost += OrbPotionData.durabilityCost(stored);
                    }
                }
            }
        }

        if (totalCost > 0) {
            tool.hurtAndBreak(totalCost, player,
                    p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player) || !player.isAlive()) return;

        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack armor = player.getItemBySlot(slot);
            if (armor.isEmpty()) continue;
            List<AppliedOrb> appliedOrbs = KogasaOrbs.getAppliedOrbs(armor);
            if (appliedOrbs.isEmpty()) continue;

            boolean broken = false;
            for (AppliedOrb applied : appliedOrbs) {
                for (MobEffectInstance stored : OrbPotionData.effectsOf(applied.orb())) {
                    MobEffect effect = stored.getEffect();
                    if (effect == null || effect.isInstantenous()) continue;
                    if (!stored.isInfiniteDuration() && stored.getDuration() <= 0) continue;

                    MobEffectInstance current = player.getEffect(effect);
                    if (current != null) {
                        if (current.isInfiniteDuration()) continue;
                        if (current.getDuration() >= OrbPotionData.maintenanceThreshold(stored)) {
                            continue;
                        }
                    }

                    if (player.addEffect(new MobEffectInstance(stored))) {
                        armor.hurtAndBreak(OrbPotionData.durabilityCost(stored), player,
                                p -> p.broadcastBreakEvent(slot));
                        if (armor.isEmpty()) {
                            broken = true;
                            break;
                        }
                    }
                }
                if (broken) break;
            }
            if (broken) continue;
        }
    }

    private static boolean isDiggingTool(ItemStack stack) {
        return stack.getItem() instanceof DiggerItem || stack.getItem() instanceof ShearsItem;
    }
}
