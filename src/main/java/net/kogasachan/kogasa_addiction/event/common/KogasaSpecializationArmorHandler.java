package net.kogasachan.kogasa_addiction.event.common;

import net.kogasachan.kogasa_addiction.Config;
import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaArmorSettings;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecialization;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecializations;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.UUID;

/** 四件专业化护甲的被动/可调行为。 */
@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class KogasaSpecializationArmorHandler {

    private static final UUID CLOAK_SPELL_POWER = UUID.fromString("5b7c8d9e-1f2a-4b3c-8d4e-6f708192a3b4");
    private static final UUID CLOAK_MAX_HEALTH = UUID.fromString("6c8d9e0f-2a3b-4c5d-9e6f-708192a3b4c5");
    private static final UUID GETA_SPEED = UUID.fromString("7c8d9e0f-2a3b-4c5d-9e6f-708192a3b4c5");
    private static final UUID GETA_ATTACK_SPEED = UUID.fromString("8d9e0f1a-3b4c-5d6e-af70-8192a3b4c5d6");
    private static final UUID GETA_STEP = UUID.fromString("9e0f1a2b-4c5d-6e7f-8091-a2b3c4d5e6f7");

    private static final MobEffect[] KOGASA_GOGGLES_EFFECTS = {
            null,
            MobEffects.NIGHT_VISION,
            MobEffects.REGENERATION,
            MobEffects.WATER_BREATHING,
            MobEffects.LUCK,
            MobEffects.DAMAGE_BOOST
    };

    private KogasaSpecializationArmorHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;

        ItemStack goggles = player.getItemBySlot(EquipmentSlot.HEAD);
        if (is(goggles, KogasaSpecialization.GOGGLES)) {
            if (!player.level().isClientSide) {
                int index = KogasaArmorSettings.getKogasaGogglesEffect(goggles);
                int applied = player.getPersistentData().getInt("KogasaGogglesEffectApplied");
                if (applied != index) {
                    MobEffect old = applied >= 0 && applied < KOGASA_GOGGLES_EFFECTS.length
                            ? KOGASA_GOGGLES_EFFECTS[applied] : null;
                    if (old != null) player.removeEffect(old);
                    player.getPersistentData().putInt("KogasaGogglesEffectApplied", index);
                }
                if (player.tickCount % 20 == 0) {
                    MobEffect effect = KOGASA_GOGGLES_EFFECTS[index];
                    if (effect != null) {
                        int duration = index == 1
                                ? Config.KOGASA_GOGGLES_NIGHT_VISION_DURATION.get()
                                : Config.KOGASA_GOGGLES_EFFECT_DURATION.get();
                        player.addEffect(new MobEffectInstance(effect, duration, 0, true, false, false));
                    }
                }
            }
        } else if (!player.level().isClientSide) {
            int applied = player.getPersistentData().getInt("KogasaGogglesEffectApplied");
            if (applied >= 0 && applied < KOGASA_GOGGLES_EFFECTS.length && KOGASA_GOGGLES_EFFECTS[applied] != null) {
                player.removeEffect(KOGASA_GOGGLES_EFFECTS[applied]);
            }
            player.getPersistentData().putInt("KogasaGogglesEffectApplied", -1);
        }

        ItemStack pants = player.getItemBySlot(EquipmentSlot.LEGS);
        if (is(pants, KogasaSpecialization.PANTS)) {
            // 状态免疫在长裤上；同时清掉客户端火焰/冰冻视觉。
            player.clearFire();
            player.setTicksFrozen(0);
            boolean fullGrowth = KogasaEquipmentData.getGrowth(pants) >= Config.MAX_GROWTH.get();
            boolean enabled = KogasaArmorSettings.isOutfitFlight(pants) && fullGrowth;
            if (enabled) {
                if (!player.getAbilities().mayfly) {
                    player.getAbilities().mayfly = true;
                    player.getPersistentData().putBoolean("KogasaOutfitFlightGranted", true);
                }
            } else if (player.getPersistentData().getBoolean("KogasaOutfitFlightGranted")
                    && !player.getAbilities().instabuild) {
                player.getAbilities().mayfly = false;
                player.getAbilities().flying = false;
                player.getPersistentData().remove("KogasaOutfitFlightGranted");
            }
        } else if (player.getPersistentData().getBoolean("KogasaOutfitFlightGranted")
                && !player.getAbilities().instabuild) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.getPersistentData().remove("KogasaOutfitFlightGranted");
        }

        if (!player.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.onUpdateAbilities();
        }
    }

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ItemStack geta = player.getItemBySlot(EquipmentSlot.FEET);
        if (!is(geta, KogasaSpecialization.GETA)) return;
        int level = KogasaArmorSettings.getAyaGetaLevel(geta);
        if (level <= 0) return;
        var motion = player.getDeltaMovement();
        player.setDeltaMovement(motion.x,
                motion.y + Config.AYA_GETA_JUMP_PER_LEVEL.get() * level, motion.z);
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ItemStack geta = player.getItemBySlot(EquipmentSlot.FEET);
        if (!is(geta, KogasaSpecialization.GETA)) return;
        int level = KogasaArmorSettings.getAyaGetaLevel(geta);
        double reduction = Math.min(Config.AYA_GETA_FALL_REDUCTION_CAP.get(),
                Config.AYA_GETA_FALL_REDUCTION_PER_LEVEL.get() * level);
        event.setDamageMultiplier((float) Math.max(0.0D, 1.0D - reduction));
    }

    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ItemStack pants = player.getItemBySlot(EquipmentSlot.LEGS);
        if (!is(pants, KogasaSpecialization.PANTS)) return;
        MobEffect effect = event.getEffectInstance().getEffect();
        if (effect == MobEffects.POISON || effect == MobEffects.WITHER
                || effect == MobEffects.HUNGER || effect == MobEffects.CONFUSION) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ItemStack pants = player.getItemBySlot(EquipmentSlot.LEGS);
        if (!is(pants, KogasaSpecialization.PANTS)) return;
        if (event.getSource().is(DamageTypeTags.IS_FIRE)
                || event.getSource().is(DamageTypeTags.IS_FREEZING)) {
            event.setCanceled(true);
            player.clearFire();
            player.setTicksFrozen(0);
        }
    }

    @SubscribeEvent
    public static void onAttributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (event.getSlotType() != EquipmentSlot.CHEST
                || !is(stack, KogasaSpecialization.CLOAK)) {
            if (event.getSlotType() == EquipmentSlot.FEET && is(stack, KogasaSpecialization.GETA)) {
                event.addModifier(Attributes.MOVEMENT_SPEED,
                        new AttributeModifier(GETA_SPEED, "Kogasa geta speed", Config.AYA_GETA_SPEED.get(),
                                AttributeModifier.Operation.ADDITION));
                event.addModifier(Attributes.ATTACK_SPEED,
                        new AttributeModifier(GETA_ATTACK_SPEED, "Kogasa geta attack speed",
                                Config.AYA_GETA_ATTACK_SPEED.get(),
                                AttributeModifier.Operation.ADDITION));
                int level = KogasaArmorSettings.getAyaGetaLevel(stack);
                if (level > 0) {
                    event.addModifier(ForgeMod.STEP_HEIGHT_ADDITION.get(),
                            new AttributeModifier(GETA_STEP, "Kogasa geta step",
                                    Config.AYA_GETA_STEP_PER_LEVEL.get() * level,
                                    AttributeModifier.Operation.ADDITION));
                }
            }
            return;
        }

        double healthBonus = KogasaArmorSettings.cloakHealthBonus(stack);
        if (healthBonus > 0.0D) {
            event.addModifier(Attributes.MAX_HEALTH,
                    new AttributeModifier(CLOAK_MAX_HEALTH, "Kogasa cloak max health", healthBonus,
                            AttributeModifier.Operation.ADDITION));
        }

        double amount = Config.MARISA_CLOAK_SPELL_POWER.get();
        // 通过注册表扫描，兼容 ISS / Ars / Goety 以及其它使用同类属性名的魔法模组。
        for (ResourceLocation id : ForgeRegistries.ATTRIBUTES.getKeys()) {
            String path = id.getPath().toLowerCase();
            if (!path.contains("spell_power") && !path.contains("magic_power")
                    && !path.contains("spell_damage")) {
                continue;
            }
            // Iron's Spells 只加通用法强，流派法强会与通用法强重复且让 Tooltip 过长。
            if ("irons_spellbooks".equals(id.getNamespace())
                    && !"spell_power".equals(path)) {
                continue;
            }
            Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(id);
            if (attribute != null) {
                event.addModifier(attribute, new AttributeModifier(
                        CLOAK_SPELL_POWER, "Kogasa cloak spell power", amount,
                        AttributeModifier.Operation.ADDITION));
            }
        }
    }

    private static boolean is(ItemStack stack, KogasaSpecialization specialization) {
        return !stack.isEmpty() && KogasaSpecializations.specialization(stack) == specialization;
    }
}
