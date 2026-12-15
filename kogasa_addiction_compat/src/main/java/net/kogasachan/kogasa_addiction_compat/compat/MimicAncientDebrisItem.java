package net.kogasachan.kogasa_addiction_compat.compat;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * 彩蛋方块的物品形态：名字“远古残骸（？）”并且斜体。
 *
 * <p>方块本身沿用 {@code block.kogasa_addiction_compat.ancient_debris_mimic} 的普通名字
 * “远古残骸”，这样 Jade 等信息显示模组读取方块名时会看到原版远古残骸的名字。
 */
public class MimicAncientDebrisItem extends BlockItem {

    public MimicAncientDebrisItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.kogasa_addiction_compat.ancient_debris_mimic")
                .withStyle(ChatFormatting.ITALIC);
    }
}
