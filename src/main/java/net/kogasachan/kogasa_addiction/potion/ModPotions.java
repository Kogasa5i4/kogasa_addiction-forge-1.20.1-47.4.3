package net.kogasachan.kogasa_addiction.potion;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 桃子汽水系列药水：保留神龟药水的抗性提升，并把缓慢换成同时间、同等级的力量。
 */
public final class ModPotions {

    public static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(ForgeRegistries.POTIONS, KogasaAddiction.MODID);

    public static final RegistryObject<Potion> PEACH_SODA = POTIONS.register("peach_soda",
            () -> new Potion("peach_soda",
                    new MobEffectInstance(MobEffects.DAMAGE_BOOST, 400, 3),
                    new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 400, 2)));

    public static final RegistryObject<Potion> LONG_PEACH_SODA = POTIONS.register("long_peach_soda",
            () -> new Potion("peach_soda",
                    new MobEffectInstance(MobEffects.DAMAGE_BOOST, 800, 3),
                    new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 800, 2)));

    public static final RegistryObject<Potion> STRONG_PEACH_SODA = POTIONS.register("strong_peach_soda",
            () -> new Potion("peach_soda",
                    new MobEffectInstance(MobEffects.DAMAGE_BOOST, 400, 5),
                    new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 400, 3)));

    private ModPotions() {
    }
}
