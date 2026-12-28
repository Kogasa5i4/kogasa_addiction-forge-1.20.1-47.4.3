package net.kogasachan.kogasa_addiction.block;

import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * 工匠铁砧。本轮只继承原版铁砧作为占位，后续再实现“不损耗铁砧层数”等专属逻辑。
 */
public class ArtisanAnvilBlock extends AnvilBlock {
    public ArtisanAnvilBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }
}
