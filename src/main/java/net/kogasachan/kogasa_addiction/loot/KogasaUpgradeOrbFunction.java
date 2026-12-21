package net.kogasachan.kogasa_addiction.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.kogasachan.kogasa_addiction.util.KogasaOrbs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.Set;

/**
 * 战利品函数 {@code kogasa_addiction:upgrade_orb}：把条目替换成一颗随机升级宝珠。
 * 战利品池只需给出 {@code minecraft:stick} 作为占位物品并挂上本函数。
 */
public class KogasaUpgradeOrbFunction implements LootItemFunction {

    public static final LootItemFunction.Builder BUILDER = KogasaUpgradeOrbFunction::new;

    @Override
    public ItemStack apply(ItemStack stack, LootContext context) {
        return KogasaOrbs.createOrbStack(context.getRandom());
    }

    @Override
    public @NotNull LootItemFunctionType getType() {
        return ModLootFunctions.UPGRADE_ORB.get();
    }

    @Override
    public @NotNull Set<LootContextParam<?>> getReferencedContextParams() {
        return Collections.emptySet();
    }

    public static class Serializer
            implements net.minecraft.world.level.storage.loot.Serializer<KogasaUpgradeOrbFunction> {

        @Override
        public void serialize(@NotNull JsonObject json, @NotNull KogasaUpgradeOrbFunction function,
                              @NotNull JsonSerializationContext context) {
            // 无参数
        }

        @Override
        public @NotNull KogasaUpgradeOrbFunction deserialize(@NotNull JsonObject json,
                                                              @NotNull JsonDeserializationContext context) {
            return new KogasaUpgradeOrbFunction();
        }
    }
}
