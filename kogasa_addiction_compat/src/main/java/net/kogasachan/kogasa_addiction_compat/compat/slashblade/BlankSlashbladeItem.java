package net.kogasachan.kogasa_addiction_compat.compat.slashblade;

import com.google.common.collect.Multimap;
import mods.flammpfeil.slashblade.capability.slashblade.NamedBladeStateCapabilityProvider;
import mods.flammpfeil.slashblade.init.SBItems;
import mods.flammpfeil.slashblade.item.ItemSlashBlade;
import net.kogasachan.kogasa_addiction.item.IKogasaEquipment;
import net.kogasachan.kogasa_addiction_compat.compat.BlankEquipmentAttributes;
import net.kogasachan.kogasa_addiction_compat.compat.EquipmentMimicData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.jetbrains.annotations.NotNull;

/**
 * 空白之刀：直接继承 SlashBlade 的 ItemSlashBlade，默认复制“无铭「无名」”的默认状态。
 * 这样拔刀剑的模型、刀状态、攻击、SA/SE、耐久和交互逻辑都走原生实现。
 */
public class BlankSlashbladeItem extends ItemSlashBlade implements IKogasaEquipment {

    /**
     * 与 SlashBlade 本体 SBItems.SLASHBLADE 的写法一致：不强行写入 bladeState，
     * 由 ItemSlashBlade 的 capability/默认状态决定“无铭「无名」”的渲染与基础属性。
     */
    public BlankSlashbladeItem() {
        super(Tiers.WOOD, 3, -2.4F, new Item.Properties());
    }

    @Override
    public @NotNull ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        ensureNamelessState(stack);
        return stack;
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slot, boolean selected) {
        ensureNamelessState(stack);
        super.inventoryTick(stack, level, entity, slot, selected);
    }

    @Override
    public void onCraftedBy(@NotNull ItemStack stack, @NotNull Level level, @NotNull Player player) {
        ensureNamelessState(stack);
        super.onCraftedBy(stack, level, player);
    }

    private static void ensureNamelessState(ItemStack stack) {
        if (stack.isEmpty() || SBItems.slashblade == null) return;
        if (EquipmentMimicData.isMimic(stack)) return;
        ItemStack template = new ItemStack(SBItems.slashblade);
        template.getCapability(ItemSlashBlade.BLADESTATE).ifPresent(source -> {
            CompoundTag serialized = source.serializeNBT();
            // 和 FantasyEndingBlade 一样同时写回 capability 与 NBT。
            // stackDefaultModel / SwordType 等渲染路径读取的是 bladeState 标签。
            stack.getOrCreateTag().put("bladeState", serialized.copy());
            stack.getCapability(ItemSlashBlade.BLADESTATE).ifPresent(target ->
                    target.deserializeNBT(serialized));
        });
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, CompoundTag nbt) {
        return new NamedBladeStateCapabilityProvider(stack);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(
            EquipmentSlot slot, ItemStack stack) {
        return BlankEquipmentAttributes.merge(this, slot, stack,
                super.getAttributeModifiers(slot, stack));
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return Component.translatable("item.kogasa_addiction_compat.blank_slashblade");
    }
}
