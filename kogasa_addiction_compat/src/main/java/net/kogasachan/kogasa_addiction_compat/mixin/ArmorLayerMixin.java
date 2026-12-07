package net.kogasachan.kogasa_addiction_compat.mixin;

import net.kogasachan.kogasa_addiction_compat.compat.EquipmentMimicData;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Locale;

/** 模仿护甲穿戴时使用目标护甲的材质纹理。 */
@Mixin(HumanoidArmorLayer.class)
public abstract class ArmorLayerMixin {

    @Inject(method = "getArmorResource", at = @At("HEAD"), cancellable = true, remap = false)
    private void kogasa$mimicArmorTexture(Entity entity, ItemStack stack, EquipmentSlot slot,
                                          String type, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!EquipmentMimicData.isMimic(stack)) return;
        ItemStack target = EquipmentMimicData.getMimicStack(stack);
        if (!(target.getItem() instanceof ArmorItem armor)) return;

        String texture = armor.getMaterial().getName();
        String domain = "minecraft";
        int colon = texture.indexOf(':');
        if (colon >= 0) {
            domain = texture.substring(0, colon);
            texture = texture.substring(colon + 1);
        }
        int layer = slot == EquipmentSlot.LEGS ? 2 : 1;
        String suffix = type == null ? "" : "_" + type;
        cir.setReturnValue(ResourceLocation.fromNamespaceAndPath(domain,
                String.format(Locale.ROOT, "textures/models/armor/%s_layer_%d%s.png",
                        texture, layer, suffix)));
    }
}
