package net.kogasachan.kogasa_addiction_compat.mixin.bosstweaks;

import net.kogasachan.kogasa_addiction_compat.bosstweaks.BossTweaks;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = {
        "dev.xkmc.youkaishomecoming.content.entity.reimu.ReimuEntity",
        "dev.xkmc.youkaishomecoming.content.entity.boss.YukariEntity"
})
public abstract class YhDanmakuSetHealthMixin {

    @Redirect(method = "onDanmakuImmune",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;setHealth(F)V",
                    remap = true),
            require = 0, remap = false)
    private void kogasa$replaceDanmakuSetHealth(LivingEntity target, float pHealth) {
        if (!BossTweaks.replaceYhDanmakuSetHealth()) {
            target.setHealth(pHealth);
            return;
        }
        if (!(target instanceof Player)) {
            target.setHealth(pHealth);
            return;
        }
        float damage = target.getHealth() - pHealth;
        if (damage <= 0.0F) {
            target.setHealth(pHealth);
            return;
        }
        target.hurt(target.level().damageSources().genericKill(), damage);
    }
}
