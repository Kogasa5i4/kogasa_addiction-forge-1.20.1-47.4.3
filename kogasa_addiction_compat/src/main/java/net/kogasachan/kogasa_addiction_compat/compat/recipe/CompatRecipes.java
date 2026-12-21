package net.kogasachan.kogasa_addiction_compat.compat.recipe;

import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Recipe serializers added by the compatibility addon. */
public final class CompatRecipes {

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, KogasaCompatAddon.MODID);

    public static final RegistryObject<RecipeSerializer<PotionOrbRecipe>> POTION_ORB =
            RECIPE_SERIALIZERS.register("potion_orb",
                    () -> new SimpleCraftingRecipeSerializer<>(PotionOrbRecipe::new));

    private CompatRecipes() {
    }

    public static void register(IEventBus modBus) {
        RECIPE_SERIALIZERS.register(modBus);
    }
}
