package net.kogasachan.kogasa_addiction.event.common;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 修复旧版小伞/恋恋结构战利品里那本“坏掉的附魔书”。
 *
 * <p>根因：战利品表对 {@code minecraft:enchanted_book} 用了 {@code enchant_randomly}。
 * 原版 {@code EnchantRandomlyFunction.enchantItem} 只在物品是普通 {@code minecraft:book} 时
 * 才转换成附魔书并写 {@code StoredEnchantments}；直接给附魔书会用 {@code ItemStack#enchant}
 * 写到普通物品的 {@code Enchantments} 标签。铁砧的 {@code EnchantmentHelper.getEnchantments}
 * 对附魔书只读 {@code StoredEnchantments}，所以这样的书完全不能用于铁砧。
 *
 * <p>新生成的战利品表已经改用 {@code minecraft:book}。本处理器把玩家背包/末影箱里已经
 * 存在的这种坏书就地搬到正确的 {@code StoredEnchantments} 标签，老存档不用重新找一本。
 */
@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class KogasaBrokenEnchantedBookFix {

    private KogasaBrokenEnchantedBookFix() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        // 每秒扫一次玩家自己的背包与末影箱（世界里的容器等玩家取出来后会自然被扫到）
        if (player.tickCount % 20 != 0) return;

        boolean changed = false;
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            changed |= fixBook(inventory.getItem(i));
        }
        var ender = player.getEnderChestInventory();
        for (int i = 0; i < ender.getContainerSize(); i++) {
            changed |= fixBook(ender.getItem(i));
        }
        if (changed) {
            inventory.setChanged();
            ender.setChanged();
        }
    }

    /**
     * 把错写在 {@code Enchantments} 上的附魔书转正：搬到 {@code StoredEnchantments}。
     * 只处理没有 StoredEnchantments 的附魔书，不会影响正常附魔书或普通附魔装备。
     */
    public static boolean fixBook(ItemStack stack) {
        if (!stack.is(Items.ENCHANTED_BOOK)) return false;
        CompoundTag tag = stack.getTag();
        if (tag == null) return false;
        if (tag.contains("StoredEnchantments", Tag.TAG_LIST)) return false;
        if (!tag.contains("Enchantments", Tag.TAG_LIST)) return false;
        ListTag list = tag.getList("Enchantments", Tag.TAG_COMPOUND);
        if (list.isEmpty()) return false;
        tag.put("StoredEnchantments", list.copy());
        tag.remove("Enchantments");
        return true;
    }
}
