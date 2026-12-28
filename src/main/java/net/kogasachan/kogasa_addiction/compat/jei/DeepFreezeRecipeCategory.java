package net.kogasachan.kogasa_addiction.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.block.ModBlocks;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 深寒冻炉配方页：左侧放熟物，右侧显示可还原出的未烹饪原料。
 * 同一烹饪配方的原料 Tag 包含多个物品时，右侧槽位会循环显示所有可还原项。
 * 配方来自世界配方管理器中的四类原版烹饪配方，由 {@link KogasaJEIPlugin} 在 JEI 运行时注册。
 */
public class DeepFreezeRecipeCategory implements IRecipeCategory<DeepFreezeRecipe> {

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(KogasaAddiction.MODID, "deep_freeze_recipe");
    public static final RecipeType<DeepFreezeRecipe> RECIPE_TYPE =
            RecipeType.create(KogasaAddiction.MODID, "deep_freeze_recipe", DeepFreezeRecipe.class);

    private static final int WIDTH = 80;
    private static final int HEIGHT = 30;

    private final IDrawable icon;
    private final IDrawable background;
    private final IDrawable slot;
    private final IDrawable arrow;

    public DeepFreezeRecipeCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.DEEP_FREEZE_FURNACE_ITEM.get()));
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.slot = guiHelper.getSlotDrawable();
        this.arrow = guiHelper.getRecipeArrow();
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull DeepFreezeRecipe recipe,
                          @NotNull IFocusGroup focuses) {
        builder.addInputSlot(5, 5).addItemStack(recipe.cooked());
        builder.addOutputSlot(55, 5).addItemStacks(recipe.uncooked());
    }

    @Override
    public @NotNull RecipeType<DeepFreezeRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("jei.kogasa_addiction.category.deep_freeze_recipe");
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public void draw(@NotNull DeepFreezeRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView,
                     @NotNull GuiGraphics guiGraphics, double mouseX, double mouseY) {
        background.draw(guiGraphics, 0, 0);
        slot.draw(guiGraphics, 4, 4);
        slot.draw(guiGraphics, 54, 4);
        arrow.draw(guiGraphics, 29, 6);
    }
}
