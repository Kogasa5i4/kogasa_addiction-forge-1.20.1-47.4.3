package net.kogasachan.kogasa_addiction.event.client;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.ability.KogasaAbility;
import net.kogasachan.kogasa_addiction.ability.KogasaAbilityHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 灵梦能力全套飞行：松开移动键时立即停住，模拟无惯性飞行。 */
@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID,
        bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class KogasaFlightClientHandler {

    private KogasaFlightClientHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || !player.getAbilities().flying) return;

        if (!KogasaAbilityHelper.hasFullAbilityArmor(player, KogasaAbility.REIMU)) return;

        boolean noInput = !minecraft.options.keyUp.isDown()
                && !minecraft.options.keyDown.isDown()
                && !minecraft.options.keyLeft.isDown()
                && !minecraft.options.keyRight.isDown()
                && !minecraft.options.keyJump.isDown()
                && !minecraft.options.keyShift.isDown();
        if (noInput) {
            player.setDeltaMovement(Vec3.ZERO);
        }
    }
}
