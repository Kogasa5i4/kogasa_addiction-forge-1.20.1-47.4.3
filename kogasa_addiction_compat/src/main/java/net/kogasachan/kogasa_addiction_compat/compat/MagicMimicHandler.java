package net.kogasachan.kogasa_addiction_compat.compat;

import net.kogasachan.kogasa_addiction.util.KogasaAmmoService;
import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 模仿卷轴、Goety 聚晶、Ars 法术羊皮纸的右键施法。
 * 法术书/法杖仍走通用 use 委托；这里只接管已有反射施法器的消耗型法术物品。
 */
@Mod.EventBusSubscriber(modid = KogasaCompatAddon.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MagicMimicHandler {

    private MagicMimicHandler() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack held = event.getItemStack();
        if (!EquipmentMimicData.isMimic(held)) return;
        ItemStack target = EquipmentMimicData.getMimicStack(held);
        if (target.isEmpty() || !KogasaAmmoService.isSpellAmmo(target.getItem())) return;
        if (KogasaAmmoService.castMagicItem(target, player)) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }
}
