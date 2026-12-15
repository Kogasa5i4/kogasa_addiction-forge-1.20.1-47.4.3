package net.kogasachan.kogasa_addiction_compat.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.runtime.IJeiRuntime;
import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.kogasachan.kogasa_addiction_compat.compat.CompatRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * 彩蛋方块不应该出现在 JEI 的物品列表里（也不在创造栏里）。
 *
 * <p>JEI 默认会从原版注册表补全不在创造栏里的物品，所以仅仅“不加进创造栏”并不够，
 * 需要在运行时把它的 ItemStack 从 ingredient 列表里移除。
 */
@JeiPlugin
public final class MimicAncientDebrisJeiHider implements IModPlugin {

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(KogasaCompatAddon.MODID, "hide_ancient_debris_mimic");

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void onRuntimeAvailable(@NotNull IJeiRuntime jeiRuntime) {
        jeiRuntime.getIngredientManager().removeIngredientsAtRuntime(
                VanillaTypes.ITEM_STACK,
                List.of(new ItemStack(CompatRegistry.ANCIENT_DEBRIS_MIMIC_ITEM.get())));
    }
}
