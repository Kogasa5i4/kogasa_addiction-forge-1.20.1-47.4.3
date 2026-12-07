package net.kogasachan.kogasa_addiction.item.specialization;

/**
 * 装备专业化。
 *
 * <p>专业化与 {@code KogasaEquipmentKind} 解耦：kind 只决定基础工具/护甲类型
 * （影响材料匹配、强化与铁砧），专业化决定具体数值和玩法。
 */
public enum KogasaSpecialization {

    /** 匕首：高攻速、低伤害，基础行为与剑一致。 */
    DAGGER("dagger", new KogasaSpecializationProfile(-1.5D, -2.0D)),

    /** 战斧：更低攻速、更低挖掘速度、更高伤害。 */
    BATTLEAXE("battleaxe", new KogasaSpecializationProfile(2.0D, -3.6D, 0.65D, 0)),

    /** 采掘锤：范围挖掘，攻速略低。 */
    MINING_HAMMER("mining_hammer", new KogasaSpecializationProfile(2.0D, -3.0D, 0.8D, 0)),

    /** 采掘铲：范围挖掘，保留较快的挖掘速度。 */
    MINING_SHOVEL("mining_shovel", new KogasaSpecializationProfile(1.0D, -3.0D, 0.9D, 0)),

    /** 园艺镰：范围收割成熟作物并自动补种，额外作物产出。 */
    GARDEN_SCYTHE("garden_scythe", new KogasaSpecializationProfile(3.0D, -2.8D, 1.0D, 2)),

    /** 绯想天衣：由绯色金属重铸的天子专业化套装。 */
    HISOU("hisou", new KogasaSpecializationProfile(0.0D, 0.0D));

    private final String id;
    private final KogasaSpecializationProfile profile;

    KogasaSpecialization(String id, KogasaSpecializationProfile profile) {
        this.id = id;
        this.profile = profile;
    }

    public String id() {
        return id;
    }

    public KogasaSpecializationProfile profile() {
        return profile;
    }
}
