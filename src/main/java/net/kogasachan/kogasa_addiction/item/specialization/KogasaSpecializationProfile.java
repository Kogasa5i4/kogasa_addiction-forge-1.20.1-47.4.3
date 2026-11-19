package net.kogasachan.kogasa_addiction.item.specialization;

/**
 * 专业化对基础数值的修正。
 *
 * <p>数值是相对于基础物品自身数值的修正；专业化身份固定在物品类上，
 * 可调参数以后放 NBT，不放这里。
 */
public record KogasaSpecializationProfile(
        double attackDamageBonus,
        double attackSpeedModifier,
        double miningSpeedMultiplier,
        int areaRadius
) {

    public KogasaSpecializationProfile(double attackDamageBonus, double attackSpeedModifier) {
        this(attackDamageBonus, attackSpeedModifier, 1.0D, 0);
    }
}
