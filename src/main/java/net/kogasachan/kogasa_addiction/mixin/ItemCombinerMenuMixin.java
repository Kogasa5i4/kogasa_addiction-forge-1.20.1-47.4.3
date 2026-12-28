package net.kogasachan.kogasa_addiction.mixin;

import net.kogasachan.kogasa_addiction.block.entity.ArtisanAnvilBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.BiConsumer;

/**
 * 工匠铁砧关闭界面时不清空输入格：物品已经保存在方块实体里，
 * 下次打开时由 ArtisanAnvilBlock#getMenuProvider 重新放回菜单。
 * <p>
 * 这里只拦截原版 {@code removed} 最后那句 {@code access.execute(clearContainer)}，
 * 不能直接取消整个 {@code removed}，否则会跳过 {@code AbstractContainerMenu.removed}
 * 对玩家鼠标上携带物品的归还处理。
 */
@Mixin(ItemCombinerMenu.class)
public abstract class ItemCombinerMenuMixin {

    @Shadow
    protected Container inputSlots;

    @Redirect(
            method = "removed",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/ContainerLevelAccess;execute(Ljava/util/function/BiConsumer;)V"
            )
    )
    private void kogasa$keepArtisanAnvilInputs(ContainerLevelAccess access, BiConsumer<Level, BlockPos> action) {
        if (ArtisanAnvilBlockEntity.isArtisanAnvil(access)) {
            ArtisanAnvilBlockEntity.saveInputs(access, this.inputSlots);
        } else {
            access.execute(action);
        }
    }
}
