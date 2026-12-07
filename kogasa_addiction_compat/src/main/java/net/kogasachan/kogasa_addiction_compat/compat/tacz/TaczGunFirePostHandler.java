package net.kogasachan.kogasa_addiction_compat.compat.tacz;

import com.tacz.guns.api.event.common.GunFirePostEvent;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentHelper;
import net.kogasachan.kogasa_addiction_compat.compat.KogasaCompat;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;

/**
 * 仅在新版 TaCZ（存在 GunFirePostEvent）时反射注册。
 * 旧版 1.1.8 没有该事件，直接引用会导致附属在构造阶段 NoClassDefFoundError。
 */
public final class TaczGunFirePostHandler {

    @SubscribeEvent
    public void onGunFirePost(GunFirePostEvent event) {
        if (event.getLogicalSide() != LogicalSide.SERVER) return;
        if (!(event.getShooter() instanceof ServerPlayer player)) return;
        ItemStack stack = event.getGunItemStack();
        if (!TaczCompat.isGun(stack) || !KogasaCompat.isCompatible(stack)) return;
        double chance = KogasaEquipmentHelper.getNoConsumeArrowChance(stack);
        if (chance <= 0.0D || player.getRandom().nextDouble() >= chance) return;
        TaczCompat.restoreOneAmmo(stack);
    }
}
