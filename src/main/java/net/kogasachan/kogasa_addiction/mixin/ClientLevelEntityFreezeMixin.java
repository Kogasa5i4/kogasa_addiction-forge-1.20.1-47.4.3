package net.kogasachan.kogasa_addiction.mixin;

import net.kogasachan.kogasa_addiction.client.ClientTimestopState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 时停期间冻结**客户端**实体。
 *
 * <p>{@code ServerLevelEntityFreezeMixin} 只取消服务端 tick：服务端位置不再变化，但客户端仍在
 * 本地推进这些实体（弹幕/箭矢/掉落物都会自己 {@code tick()} 移动），随后服务端周期性的位置包
 * 把它们拉回原位，于是出现「碰撞箱不动、贴图来回抖动」的往复现象。
 *
 * <p>在 {@code ClientLevel#tickNonPassenger} 头部取消客户端 tick，并把插值起点
 * （{@code xo/yo/zo}）对齐到当前位置，渲染就会完全静止。
 *
 * <p>判定使用 {@link ClientTimestopState#shouldFreeze(Entity)}：服务端会把**所有**时停会话
 * （维度 + 拥有者坐标 + 半径）同步下来，因此别人发动时停时本地视觉也会一起冻结。
 */
@Mixin(ClientLevel.class)
public class ClientLevelEntityFreezeMixin {

    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void kogasa$freezeTimestoppedEntity(Entity entity, CallbackInfo ci) {
        if (entity instanceof Player) return;
        if (!ClientTimestopState.shouldFreeze(entity)) return;

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        // 载具的 tickNonPassenger 会顺带 tick 乘客；冻结玩家的载具会连带把玩家自己冻住
        if (entity.hasIndirectPassenger(player)) return;

        entity.setDeltaMovement(Vec3.ZERO);
        entity.xo = entity.getX();
        entity.yo = entity.getY();
        entity.zo = entity.getZ();
        ci.cancel();
    }
}
