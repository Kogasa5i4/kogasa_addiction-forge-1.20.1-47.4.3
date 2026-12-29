package net.kogasachan.kogasa_addiction.mixin;

import net.kogasachan.kogasa_addiction.util.KogasaIngotProduction;
import net.kogasachan.kogasa_addiction.util.ModConfigCache;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractFurnaceBlockEntity.class)
public class BlastFurnaceMixin {

    /**
     * @author Kogasa Chan
     * @reason 高炉燃烧时概率产出小伞锭，优先输出到相邻容器
     */
    @Inject(method = "serverTick", at = @At("HEAD"))
    private static void kogasa$produceIngot(Level pLevel, BlockPos pPos, BlockState pState,
                                            AbstractFurnaceBlockEntity pBlockEntity,
                                            CallbackInfo ci) {
        if (pLevel.isClientSide) return;
        if (!(pBlockEntity instanceof BlastFurnaceBlockEntity)) return;
        if (!pBlockEntity.isLit()) return;
        KogasaIngotProduction.tryProduce(pLevel, pPos, pState, ModConfigCache.kogasaIngotChance);
    }
}
