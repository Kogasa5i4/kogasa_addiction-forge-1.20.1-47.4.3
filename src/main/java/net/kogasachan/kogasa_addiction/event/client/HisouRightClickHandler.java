package net.kogasachan.kogasa_addiction.event.client;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.event.common.KogasaHisouHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 绯想天持续期间，客户端侧也吞掉右键。
 *
 * <p>服务端取消 {@code RightClickItem} 只能阻止服务端动作；客户端的
 * {@code MultiPlayerGameMode#useItem} 会先跑客户端预测，若物品本身有使用动作，
 * 按住右键时仍会播使用/挥臂动画。这里在预测阶段就取消，动画就不会出现。
 *
 * <p>只在「四件套齐全 + 主手是绯想天发动载体」时拦截，避免发动期间连食物/药水都用不了。
 */
@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID,
        bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class HisouRightClickHandler {

    private HisouRightClickHandler() {
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof LocalPlayer player)) {
            return;
        }
        if (HisouClientData.awakeningTicks <= 0) {
            return;
        }
        if (!KogasaHisouHandler.isFullSet(player)
                || !KogasaHisouHandler.isAwakeningCatalyst(player)) {
            return;
        }
        // PASS 不会触发挥臂 / 使用动画
        event.setCancellationResult(InteractionResult.PASS);
        event.setCanceled(true);
    }
}
