package net.kogasachan.kogasa_addiction_compat.mixin;

import net.kogasachan.kogasa_addiction.util.KogasaEquipmentHelper;
import net.kogasachan.kogasa_addiction_compat.compat.EquipmentMimicData;
import net.kogasachan.kogasa_addiction_compat.compat.KogasaCompat;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 兼容物品的耐久上限：强化/成长带来的最大耐久。
 *
 * <p>{@code ItemStack#getMaxDamage()} 是最终值来源，Forge 没有对应事件，只能 mixin。
 * 只对"兼容物品"生效（默认总开关关闭 → 完全不介入）。
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "getMaxDamage", at = @At("RETURN"), cancellable = true)
    private void kogasa$compatMaxDamage(CallbackInfoReturnable<Integer> cir) {
        try {
            ItemStack self = (ItemStack) (Object) this;
            if (EquipmentMimicData.isMimic(self)) {
                ItemStack target = EquipmentMimicData.getMimicStack(self);
                if (!target.isEmpty() && target.getMaxDamage() > 0
                        && target.getMaxDamage() != cir.getReturnValue()) {
                    cir.setReturnValue(target.getMaxDamage());
                }
                return;
            }
            if (!KogasaCompat.isCompatOnly(self)) {
                return;
            }
            int base = cir.getReturnValue();
            int modified = KogasaEquipmentHelper.getMaxDamage(self, base);
            if (modified != base) {
                cir.setReturnValue(modified);
            }
        } catch (RuntimeException ignored) {
            // 配置未加载 / 标签未绑定等早期情况：保持原版值
        }
    }

    @Inject(method = "getHoverName", at = @At("RETURN"), cancellable = true)
    private void kogasa$mimicName(CallbackInfoReturnable<net.minecraft.network.chat.Component> cir) {
        ItemStack self = (ItemStack) (Object) this;
        ItemStack target = EquipmentMimicData.getMimicStack(self);
        if (!target.isEmpty()) cir.setReturnValue(target.getHoverName());
    }

    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void kogasa$mimicDestroySpeed(BlockState state, CallbackInfoReturnable<Float> cir) {
        ItemStack self = (ItemStack) (Object) this;
        ItemStack target = EquipmentMimicData.getMimicStack(self);
        if (!target.isEmpty()) cir.setReturnValue(target.getDestroySpeed(state));
    }

    @Inject(method = "isCorrectToolForDrops", at = @At("RETURN"), cancellable = true)
    private void kogasa$mimicCorrectTool(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        ItemStack target = EquipmentMimicData.getMimicStack(self);
        if (!target.isEmpty()) cir.setReturnValue(target.isCorrectToolForDrops(state));
    }

    @Inject(method = "getUseDuration", at = @At("RETURN"), cancellable = true)
    private void kogasa$mimicUseDuration(CallbackInfoReturnable<Integer> cir) {
        ItemStack self = (ItemStack) (Object) this;
        ItemStack target = EquipmentMimicData.getMimicStack(self);
        if (!target.isEmpty()) cir.setReturnValue(target.getUseDuration());
    }

    @Inject(method = "getUseAnimation", at = @At("RETURN"), cancellable = true)
    private void kogasa$mimicUseAnimation(CallbackInfoReturnable<UseAnim> cir) {
        ItemStack self = (ItemStack) (Object) this;
        ItemStack target = EquipmentMimicData.getMimicStack(self);
        if (!target.isEmpty()) cir.setReturnValue(target.getUseAnimation());
    }

    @Inject(method = "useOnRelease", at = @At("RETURN"), cancellable = true)
    private void kogasa$mimicUseOnRelease(CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        ItemStack target = EquipmentMimicData.getMimicStack(self);
        if (!target.isEmpty()) cir.setReturnValue(target.useOnRelease());
    }


    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void kogasa$mimicUse(Level level, Player player, net.minecraft.world.InteractionHand hand,
                                  CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        ItemStack self = (ItemStack) (Object) this;
        ItemStack target = EquipmentMimicData.getMimicStack(self);
        if (target.isEmpty()) return;
        InteractionResultHolder<ItemStack> result = target.use(level, player, hand);
        ItemStack returned = result.getObject();
        ItemStack mirror = self.copy();
        if (!returned.isEmpty() && returned.getItem() == target.getItem()) {
            mirror.setDamageValue(returned.getDamageValue());
        }
        cir.setReturnValue(new InteractionResultHolder<>(result.getResult(), mirror));
    }

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void kogasa$mimicUseOn(UseOnContext context,
                                    CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack self = (ItemStack) (Object) this;
        ItemStack target = EquipmentMimicData.getMimicStack(self);
        if (target.isEmpty()) return;
        InteractionResult result = target.useOn(context);
        self.setDamageValue(target.getDamageValue());
        cir.setReturnValue(result);
    }

    @Inject(method = "onItemUseFirst", at = @At("HEAD"), cancellable = true, remap = false)
    private void kogasa$mimicItemUseFirst(UseOnContext context,
                                           CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack self = (ItemStack) (Object) this;
        ItemStack target = EquipmentMimicData.getMimicStack(self);
        if (target.isEmpty()) return;
        InteractionResult result = target.onItemUseFirst(context);
        self.setDamageValue(target.getDamageValue());
        cir.setReturnValue(result);
    }

    @Inject(method = "hurtEnemy", at = @At("HEAD"), cancellable = true)
    private void kogasa$mimicHurtEnemy(LivingEntity targetEntity, Player player,
                                        org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;
        ItemStack target = EquipmentMimicData.getMimicStack(self);
        if (target.isEmpty()) return;
        target.hurtEnemy(targetEntity, player);
        self.setDamageValue(target.getDamageValue());
        ci.cancel();
    }

    @Inject(method = "mineBlock", at = @At("HEAD"), cancellable = true)
    private void kogasa$mimicMineBlock(Level level, BlockState state, BlockPos pos, Player player,
                                        org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;
        ItemStack target = EquipmentMimicData.getMimicStack(self);
        if (target.isEmpty()) return;
        target.mineBlock(level, state, pos, player);
        self.setDamageValue(target.getDamageValue());
        ci.cancel();
    }

    @Inject(method = "finishUsingItem", at = @At("HEAD"), cancellable = true)
    private void kogasa$mimicFinishUsing(Level level, LivingEntity entity,
                                          CallbackInfoReturnable<ItemStack> cir) {
        ItemStack self = (ItemStack) (Object) this;
        ItemStack target = EquipmentMimicData.getMimicStack(self);
        if (target.isEmpty()) return;
        ItemStack result = target.finishUsingItem(level, entity);
        ItemStack mirror = self.copy();
        if (!result.isEmpty() && result.getItem() == target.getItem()) {
            mirror.setDamageValue(result.getDamageValue());
        }
        cir.setReturnValue(mirror);
    }

}
