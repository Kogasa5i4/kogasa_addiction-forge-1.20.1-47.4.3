package net.kogasachan.kogasa_addiction_compat.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.kogasachan.kogasa_addiction_compat.compat.EquipmentMimicData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 模仿装备在物品栏/手持时使用目标装备的模型。 */
@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {

    @Unique
    private static final ThreadLocal<Boolean> kogasa_addiction_forge_1_20_1_47_4_3$RESOLVING = ThreadLocal.withInitial(() -> false);

    @Redirect(method = "render",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/BlockEntityWithoutLevelRenderer;renderByItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V"))
    private void kogasa$renderMimicCustom(BlockEntityWithoutLevelRenderer renderer,
                                                  ItemStack stack, ItemDisplayContext context, PoseStack pose,
                                                  MultiBufferSource buffer, int light, int overlay) {
        if (EquipmentMimicData.isMimic(stack)) {
            ItemStack target = EquipmentMimicData.getMimicStack(stack);
            if (!target.isEmpty() && target.getItem() != stack.getItem()) {
                IClientItemExtensions extension = IClientItemExtensions.of(target);
                BlockEntityWithoutLevelRenderer targetRenderer = extension.getCustomRenderer();
                if (targetRenderer != null) {
                    targetRenderer.renderByItem(target, context, pose, buffer, light, overlay);
                    return;
                }
            }
        }
        renderer.renderByItem(stack, context, pose, buffer, light, overlay);
    }

    @Inject(method = "getModel", at = @At("HEAD"), cancellable = true)
    private void kogasa$mimicModel(ItemStack stack, Level level, LivingEntity entity, int seed,
                                   CallbackInfoReturnable<BakedModel> cir) {
        if (kogasa_addiction_forge_1_20_1_47_4_3$RESOLVING.get()) return;
        ItemStack target = kogasa_addiction_forge_1_20_1_47_4_3$displayTarget(stack);
        if (target.isEmpty()) return;
        kogasa_addiction_forge_1_20_1_47_4_3$RESOLVING.set(true);
        try {
            BakedModel model = kogasa_addiction_forge_1_20_1_47_4_3$resolveModel(target, level, entity, seed);
            if (model != null) cir.setReturnValue(model);
        } finally {
            kogasa_addiction_forge_1_20_1_47_4_3$RESOLVING.remove();
        }
    }

    @Unique
    private static ItemStack kogasa_addiction_forge_1_20_1_47_4_3$displayTarget(ItemStack stack) {
        return EquipmentMimicData.getMimicStack(stack);
    }

    @Unique
    private BakedModel kogasa_addiction_forge_1_20_1_47_4_3$resolveModel(ItemStack target, Level level, LivingEntity entity, int seed) {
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
