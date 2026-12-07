package net.kogasachan.kogasa_addiction_compat.mixin;

import net.kogasachan.kogasa_addiction_compat.compat.EquipmentMimicData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 模仿装备在物品栏/手持时使用目标装备的模型。 */
@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {

    private static final ThreadLocal<Boolean> RESOLVING = ThreadLocal.withInitial(() -> false);

    @Inject(method = "getModel", at = @At("HEAD"), cancellable = true)
    private void kogasa$mimicModel(ItemStack stack, Level level, LivingEntity entity, int seed,
                                   CallbackInfoReturnable<BakedModel> cir) {
        if (RESOLVING.get()) return;
        ItemStack target = displayTarget(stack);
        if (target.isEmpty()) return;
        RESOLVING.set(true);
        try {
            BakedModel model = resolveModel(target, level, entity, seed);
            if (model != null) cir.setReturnValue(model);
        } finally {
            RESOLVING.remove();
        }
    }

    private static ItemStack displayTarget(ItemStack stack) {
        return EquipmentMimicData.getMimicStack(stack);
    }

    private BakedModel resolveModel(ItemStack target, Level level, LivingEntity entity, int seed) {
        ItemRenderer renderer = (ItemRenderer) (Object) this;
        BakedModel model = renderer.getModel(target, level, entity, seed);
        if (model != Minecraft.getInstance().getModelManager().getMissingModel()) {
            return model;
        }
        // 旧版/部分模组的嵌套目标堆栈没有完整模型数据；退回只按物品 ID 解析。
        ItemStack plain = new ItemStack(target.getItem());
        BakedModel fallback = renderer.getModel(plain, level, entity, seed);
        return fallback == null ? model : fallback;
    }

}
