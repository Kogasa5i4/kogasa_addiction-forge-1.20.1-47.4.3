package net.kogasachan.kogasa_addiction_compat.compat.tacz;

import com.google.common.collect.Multimap;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.FireMode;
import com.tacz.guns.item.ModernKineticGunItem;
import net.kogasachan.kogasa_addiction.item.IKogasaEquipment;
import net.kogasachan.kogasa_addiction_compat.compat.BlankEquipmentAttributes;
import net.kogasachan.kogasa_addiction_compat.compat.EquipmentMimicData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

/**
 * 空白之枪：直接继承 TACZ 的真实枪械物品类，默认使用格洛克 17 的 GunId。
 * 因此 TACZ 的模型、渲染、射击、换弹、附件与近战逻辑都按原版枪械运行。
 */
public class BlankGunItem extends ModernKineticGunItem implements IKogasaEquipment {

    private static final ResourceLocation GLOCK_17 =
            ResourceLocation.fromNamespaceAndPath("tacz", "glock_17");

    public BlankGunItem() {
        super();
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(
            EquipmentSlot slot, ItemStack stack) {
        return BlankEquipmentAttributes.merge(this, slot, stack,
                super.getAttributeModifiers(slot, stack));
    }

    @Override
    public @NotNull Component getName(ItemStack stack) {
        return Component.translatable(stack.getDescriptionId()).withStyle(ChatFormatting.GOLD);
    }

    @Override
    public @NotNull ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        ensureGlockData(stack);
        return stack;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        ensureGlockData(stack);
        super.inventoryTick(stack, level, entity, slot, selected);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ensureGlockData(stack);
        return super.use(level, player, hand);
    }

    private static void ensureGlockData(ItemStack stack) {
        if (stack.isEmpty()) return;
        // 模仿装备必须保留蓝图目标枪械的 GunId/弹种/数据，不能再被默认格洛克覆盖。
        if (EquipmentMimicData.isMimic(stack)) return;
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun == null) return;
        if (!GLOCK_17.equals(gun.getGunId(stack))) {
            gun.setGunId(stack, GLOCK_17);
            gun.setGunDisplayId(stack, GLOCK_17);
            gun.setFireMode(stack, FireMode.SEMI);
            gun.setCurrentAmmoCount(stack, 17);
            gun.setBulletInBarrel(stack, true);
        }
    }
}
