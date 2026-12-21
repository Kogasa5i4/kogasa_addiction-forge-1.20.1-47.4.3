package net.kogasachan.kogasa_addiction_compat.compat.recipe;

import net.kogasachan.kogasa_addiction.util.KogasaOrbs;
import net.kogasachan.kogasa_addiction_compat.compat.CompatRegistry;
import net.kogasachan.kogasa_addiction_compat.compat.OrbPotionData;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Rainbow Crystal + any effect-bearing potion (regular, splash or lingering)
 * = one random upgrade orb carrying that potion's lingering-duration effects.
 *
 * <p>This is a special recipe so it can accept potion NBT. It is shapeless: the two
 * ingredients may occupy any two slots of the crafting grid.</p>
 */
public final class PotionOrbRecipe extends CustomRecipe {

    public PotionOrbRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(@NotNull CraftingContainer container, @NotNull Level level) {
        int crystals = 0;
        int potions = 0;
        ItemStack potion = ItemStack.EMPTY;

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.is(CompatRegistry.RAINBOW_CRYSTAL.get())) {
                crystals++;
            } else if (OrbPotionData.isPotion(stack)) {
                potions++;
                potion = stack;
            } else {
                return false;
            }
        }
        return crystals == 1 && potions == 1
                && !OrbPotionData.lingeringEffects(potion).isEmpty();
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull CraftingContainer container,
                                       @NotNull RegistryAccess registryAccess) {
        ItemStack crystal = ItemStack.EMPTY;
        ItemStack potion = ItemStack.EMPTY;

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.is(CompatRegistry.RAINBOW_CRYSTAL.get())) {
                if (!crystal.isEmpty()) return ItemStack.EMPTY;
                crystal = stack;
            } else if (OrbPotionData.isPotion(stack)) {
                if (!potion.isEmpty()) return ItemStack.EMPTY;
                potion = stack;
            } else {
                return ItemStack.EMPTY;
            }
        }
        if (crystal.isEmpty() || potion.isEmpty()) return ItemStack.EMPTY;

        List<MobEffectInstance> effects = OrbPotionData.lingeringEffects(potion);
        if (effects.isEmpty()) return ItemStack.EMPTY;

        return KogasaOrbs.rollOrb(RandomSource.create())
                .map(base -> KogasaOrbs.makeOrbStack(OrbPotionData.withEffects(base, effects)))
                .orElse(ItemStack.EMPTY);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return CompatRecipes.POTION_ORB.get();
    }
}
