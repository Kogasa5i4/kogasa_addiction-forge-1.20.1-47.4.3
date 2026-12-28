package net.kogasachan.kogasa_addiction.item;

import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 桃子汽水：以神龟药水酿造。保留了神龟药水的等级与时长，
 * 但把其中的缓慢效果替换为同等级、同时长的力量。
 */
public class PeachSodaItem extends Item {

    private static final int USE_DURATION = 32;

    public PeachSodaItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack) {
        return USE_DURATION;
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player,
                                                           @NotNull InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level,
                                              @NotNull LivingEntity entity) {
        // 参考原版 PotionItem：普通玩家饮用后消耗一瓶并返还玻璃瓶，创造模式不消耗。
        Player player = entity instanceof Player p ? p : null;
        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
        }
        if (!level.isClientSide) {
            for (MobEffectInstance effect : getSodaEffects(stack)) {
                entity.addEffect(new MobEffectInstance(effect));
            }
        }
        if (player != null) {
            player.awardStat(Stats.ITEM_USED.get(this));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        if (player == null || !player.getAbilities().instabuild) {
            if (stack.isEmpty()) {
                return new ItemStack(Items.GLASS_BOTTLE);
            }
        }
        return stack;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.kogasa_addiction.peach_soda.effect")
                .withStyle(ChatFormatting.GRAY));
        PotionUtils.addPotionTooltip(getSodaEffects(stack), tooltip, 1.0F);
    }

    /**
     * 返回用于显示和实际施加的效果：与原药水一致的效果列表，但所有缓慢
     * 都被替换成同等级、同时长的力量。
     */
    public static List<MobEffectInstance> getSodaEffects(ItemStack stack) {
        List<MobEffectInstance> result = new ArrayList<>();
        for (MobEffectInstance effect : PotionUtils.getPotion(stack).getEffects()) {
            result.add(convertEffect(effect));
        }
        for (MobEffectInstance effect : PotionUtils.getCustomEffects(stack)) {
            result.add(convertEffect(effect));
        }
        return result;
    }

    private static MobEffectInstance convertEffect(MobEffectInstance source) {
        if (source.getEffect() == MobEffects.MOVEMENT_SLOWDOWN) {
            return new MobEffectInstance(MobEffects.DAMAGE_BOOST, source.getDuration(), source.getAmplifier(),
                    source.isAmbient(), source.isVisible(), source.showIcon());
        }
        return new MobEffectInstance(source);
    }
}
