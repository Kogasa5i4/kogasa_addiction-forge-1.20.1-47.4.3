package net.kogasachan.kogasa_addiction.mixin;

import net.kogasachan.kogasa_addiction.ability.KogasaAbility;
import net.kogasachan.kogasa_addiction.ability.KogasaAbilityData;
import net.kogasachan.kogasa_addiction.ability.KogasaAbilityHelper;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Consumer;

/** 灵梦全护甲：本模组装备耐久消耗降低 10%；魔理沙：对应装备耐久消耗翻倍。 */
@Mixin(ItemStack.class)
public abstract class ItemStackDurabilityMixin {

    @ModifyVariable(method = "hurtAndBreak", at = @At("HEAD"), argsOnly = true)
    private <T extends LivingEntity> int kogasa$modifyDurabilityDamage(
            int value, int amount, T entity, Consumer<T> onBroken) {
        if (value <= 0 || !(entity instanceof Player player)) return value;
        ItemStack self = (ItemStack) (Object) this;
        if (!KogasaEquipmentHelper.isKogasaEquipment(self)) return amount;

        int result = value;
        if (KogasaAbilityHelper.hasFullAbilityArmor(player, KogasaAbility.REIMU)
                && player.getRandom().nextDouble() < 0.10D) {
            result--;
        }
        if (KogasaAbilityData.hasAbility(self, KogasaAbility.MARISA)) {
            result *= 2;
        }
        return Math.max(0, result);
    }
}
