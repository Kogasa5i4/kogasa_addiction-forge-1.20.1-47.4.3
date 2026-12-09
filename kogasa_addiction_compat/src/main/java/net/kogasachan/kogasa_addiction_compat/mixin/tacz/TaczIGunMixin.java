package net.kogasachan.kogasa_addiction_compat.mixin.tacz;

import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.FireMode;
import net.kogasachan.kogasa_addiction_compat.compat.EquipmentMimicData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import javax.annotation.Nullable;

/** 让保留 Kogasa ID 的模仿装备也能被 TACZ 当作枪械处理。 */
@Mixin(IGun.class)
public interface TaczIGunMixin {

    /**
     * @author Kogasa
     * @reason 让保留 Kogasa ID 的模仿装备也能被 TACZ 当作枪械处理。
     */
    @Nullable
    @Overwrite(remap = false)
    static IGun getIGunOrNull(ItemStack stack) {
        if (stack == null) return null;
        if (EquipmentMimicData.isMimic(stack)) {
            ItemStack target = EquipmentMimicData.getMimicStack(stack);
            if (!target.isEmpty()) {
                Item item = target.getItem();
                if (item instanceof IGun gun) return gun;
            }
        }
        Item item = stack.getItem();
        return item instanceof IGun gun ? gun : null;
    }

    /** @deprecated 兼容 TACZ 的旧命名；用 IGun 查询判断模仿枪械。
     * @author Kogasa
     * @reason 让保留 Kogasa ID 的模仿装备也能被 TACZ 当作枪械处理。
     */
    @Deprecated
    @Overwrite(remap = false)
    static boolean mainhandHoldGun(LivingEntity entity) {
        return getIGunOrNull(entity.getMainHandItem()) != null;
    }

    /** @deprecated 兼容 TACZ 的旧命名；用 IGun 查询判断模仿枪械。
     * @author Kogasa
     * @reason 让保留 Kogasa ID 的模仿装备也能被 TACZ 当作枪械处理。
     */
    @Deprecated
    @Overwrite(remap = false)
    static boolean mainHandHoldGun(LivingEntity entity) {
        return getIGunOrNull(entity.getMainHandItem()) != null;
    }

    /** 模仿枪械的射击模式由目标枪械实现读取。
     * @author Kogasa
     * @reason 让保留 Kogasa ID 的模仿装备也能被 TACZ 当作枪械处理。
     */
    @Deprecated
    @Overwrite(remap = false)
    static FireMode getMainhandFireMode(LivingEntity entity) {
        ItemStack stack = entity.getMainHandItem();
        IGun gun = getIGunOrNull(stack);
        return gun == null ? FireMode.UNKNOWN : gun.getFireMode(stack);
    }

    /** 兼容 TACZ 的旧命名。
     * @author Kogasa
     * @reason 让保留 Kogasa ID 的模仿装备也能被 TACZ 当作枪械处理。
     */
    @Deprecated
    @Overwrite(remap = false)
    static FireMode getMainHandFireMode(LivingEntity entity) {
        return getMainhandFireMode(entity);
    }
}
