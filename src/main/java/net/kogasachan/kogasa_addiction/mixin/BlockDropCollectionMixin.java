package net.kogasachan.kogasa_addiction.mixin;

import net.kogasachan.kogasa_addiction.event.common.MarisaAbilityHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 魔理沙工具挖掘：直接接管 Block.popResource 的掉落物，背包满时掉在玩家脚下。 */
@Mixin(Block.class)
public abstract class BlockDropCollectionMixin {

    @Inject(method = "popResource", at = @At("HEAD"), cancellable = true)
    private static void kogasa$collectMinedDrop(Level level, BlockPos pos, ItemStack stack,
                                                CallbackInfo ci) {
        if (stack.isEmpty()) return;
        ServerPlayer player = MarisaAbilityHandler.getMiningPlayer(level);
        if (player == null) return;

        ItemStack remaining = stack.copy();
        player.getInventory().add(remaining);
        if (!remaining.isEmpty()) {
            Containers.dropItemStack(level, player.getX(), player.getY(), player.getZ(), remaining);
        }
        ci.cancel();
    }
}
