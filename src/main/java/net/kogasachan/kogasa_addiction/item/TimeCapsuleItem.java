package net.kogasachan.kogasa_addiction.item;

import net.kogasachan.kogasa_addiction.Config;
import net.kogasachan.kogasa_addiction.event.client.ClientConfigCache;
import net.kogasachan.kogasa_addiction.util.KogasaNumberFormatHelper;
import net.kogasachan.kogasa_addiction.util.TimeCapsuleSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 时间胶囊：对会进行随机刻的方块使用后，在配置的持续时间内提高该方块的随机刻速率。
 */
public class TimeCapsuleItem extends Item {

    public TimeCapsuleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);

        if (!state.isRandomlyTicking()) {
            Player player = context.getPlayer();
            if (!level.isClientSide && player != null) {
                player.displayClientMessage(
                        Component.translatable("message.kogasa_addiction.time_capsule.no_random_tick")
                                .withStyle(ChatFormatting.RED), true);
            }
            return InteractionResult.FAIL;
        }

        if (level instanceof ServerLevel serverLevel) {
            int minutes = Config.TIME_CAPSULE_DURATION_MINUTES.get();
            double multiplier = Config.TIME_CAPSULE_RANDOM_TICK_MULTIPLIER.get();
            TimeCapsuleSavedData.get(serverLevel).activate(pos, serverLevel.getGameTime(), minutes * 1200L);

            Player player = context.getPlayer();
            if (player != null) {
                if (!player.getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
                player.displayClientMessage(Component.translatable(
                        "message.kogasa_addiction.time_capsule.activated",
                        minutes,
                        KogasaNumberFormatHelper.formatTrimmed(multiplier, 2)), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        int minutes = ClientConfigCache.get(Config.TIME_CAPSULE_DURATION_MINUTES);
        double multiplier = ClientConfigCache.get(Config.TIME_CAPSULE_RANDOM_TICK_MULTIPLIER);
        tooltip.add(Component.translatable("tooltip.kogasa_addiction.time_capsule.effect",
                minutes, KogasaNumberFormatHelper.formatTrimmed(multiplier, 2)).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.kogasa_addiction.time_capsule.usage")
                .withStyle(ChatFormatting.GRAY));
    }
}
