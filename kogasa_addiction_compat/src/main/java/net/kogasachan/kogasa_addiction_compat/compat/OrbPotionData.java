package net.kogasachan.kogasa_addiction_compat.compat;

import net.kogasachan.kogasa_addiction.util.KogasaOrbs;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Potion payload for upgrade orbs, stored inside {@link KogasaOrbs.OrbData#extra()}.
 *
 * <p>Durations are always stored as the lingering-potion values (one quarter of the
 * original brewing duration). A potion orb accumulates effects on hit, on mining,
 * and via armor upkeep. The payload is deliberately part of the generic orb extra
 * compound so it survives anvil application, copy/creative placement and equipment
 * attribute recalculation without touching the main mod's orb format.</p>
 */
public final class OrbPotionData {

    /** Key inside {@code KogasaOrb.Extra}; vanilla MobEffectInstance compound list. */
    public static final String NBT_POTION_EFFECTS = KogasaOrbs.NBT_POTION_EFFECTS;

    /** Ten seconds, in ticks. */
    private static final int TEN_SECONDS = 200;

    private OrbPotionData() {
    }

    /**
     * Returns the lingering-potion form of the supplied potion stack. Vanilla's area
     * effect cloud applies {@code mapDuration(duration / 4)} to every effect, so we do
     * the same here. Instant effects naturally end up with a zero duration and are
     * applied through {@code applyInstantenousEffect} later.
     */
    public static List<MobEffectInstance> lingeringEffects(ItemStack potionStack) {
        List<MobEffectInstance> result = new ArrayList<>();
        for (MobEffectInstance effect : PotionUtils.getMobEffects(potionStack)) {
            if (effect == null || effect.getEffect() == null) continue;
            int duration = effect.mapDuration(value -> value / 4);
            result.add(new MobEffectInstance(effect.getEffect(), duration, effect.getAmplifier(),
                    effect.isAmbient(), effect.isVisible(), effect.showIcon()));
        }
        return List.copyOf(result);
    }

    /** Reads the lingering effects carried by an orb, in vanilla serialized form. */
    public static List<MobEffectInstance> effectsOf(KogasaOrbs.OrbData orb) {
        return KogasaOrbs.getPotionEffects(orb);
    }

    public static List<MobEffectInstance> effectsOf(ItemStack orbStack) {
        return KogasaOrbs.readOrb(orbStack).map(OrbPotionData::effectsOf).orElse(List.of());
    }

    /** Returns a copy of the supplied orb with the lingering potion effects attached. */
    public static KogasaOrbs.OrbData withEffects(KogasaOrbs.OrbData base,
                                                   List<MobEffectInstance> effects) {
        CompoundTag extra = base.extra().copy();
        ListTag list = new ListTag();
        for (MobEffectInstance effect : effects) {
            if (effect == null || effect.getEffect() == null) continue;
            list.add(effect.save(new CompoundTag()));
        }
        if (list.isEmpty()) {
            extra.remove(NBT_POTION_EFFECTS);
        } else {
            extra.put(NBT_POTION_EFFECTS, list);
        }
        return new KogasaOrbs.OrbData(base.attribute(), base.rarity(), base.percent(), extra);
    }

    /**
     * Creates an effect-only orb: no attribute bonus, no percent roll and the common rarity.
     * The caller must supply at least one valid effect.
     */
    public static KogasaOrbs.OrbData effectOnly(List<MobEffectInstance> effects) {
        CompoundTag extra = new CompoundTag();
        ListTag list = new ListTag();
        for (MobEffectInstance effect : effects) {
            if (effect == null || effect.getEffect() == null) continue;
            list.add(effect.save(new CompoundTag()));
        }
        if (list.isEmpty()) {
            throw new IllegalArgumentException("effect-only orb requires at least one effect");
        }
        extra.put(NBT_POTION_EFFECTS, list);
        return new KogasaOrbs.OrbData(null, KogasaOrbs.Rarity.COMMON, 0.0D, extra);
    }

    /** True for the three vanilla potion item forms. */
    public static boolean isPotion(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(net.minecraft.world.item.Items.POTION)
                || stack.is(net.minecraft.world.item.Items.SPLASH_POTION)
                || stack.is(net.minecraft.world.item.Items.LINGERING_POTION));
    }

    /**
     * Durability spent for one effect activation. Formula: ceil(durationSeconds / 10),
     * minimum 1. In ticks that is ceil(duration / 200). Instant effects consume 1.
     */
    public static int durabilityCost(MobEffectInstance effect) {
        int duration = effect.getDuration();
        if (effect.getEffect() != null && effect.getEffect().isInstantenous()) return 1;
        if (duration <= 0) return 1;
        return Math.max(1, (int) Math.ceil(duration / (double) TEN_SECONDS));
    }

    /**
     * Remaining-duration threshold at which armor refreshes an effect. Normally that
     * is ten seconds. Effects whose full lingering duration is at most ten seconds
     * would otherwise be below the threshold immediately after every refresh (and
     * would drain durability every tick), so they refresh at half their duration.
     */
    public static int maintenanceThreshold(MobEffectInstance effect) {
        int duration = effect.getDuration();
        if (duration <= 0) return 1;
        if (duration > TEN_SECONDS) return TEN_SECONDS;
        return Math.max(1, duration / 2);
    }
}
