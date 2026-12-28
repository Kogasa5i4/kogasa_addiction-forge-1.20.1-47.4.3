package net.kogasachan.kogasa_addiction.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.item.ModItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 桃子汽水配方页：天子锭 + 神龟药水（普通、延长或强化）→ 对应变种的桃子汽水。
 * 三种药水各一条配方，输出保留各自药水 NBT，便于 JEI 按效力分别展示效果与颜色。
 */
public class PeachSodaRecipeCategory implements IRecipeCategory<PeachSodaJeiRecipe> {

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(KogasaAddiction.MODID, "peach_soda");
    public static final RecipeType<PeachSodaJeiRecipe> RECIPE_TYPE =
            RecipeType.create(KogasaAddiction.MODID, "peach_soda", PeachSodaJeiRecipe.class);

    private static final int WIDTH = 96;
    private static final int HEIGHT = 30;

    private final IDrawable icon;
    private final IDrawable background;
    private final IDrawable slot;
    private final IDrawable arrow;

    public PeachSodaRecipeCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.PEACH_SODA.get()));
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.slot = guiHelper.getSlotDrawable();
        this.arrow = guiHelper.getRecipeArrow();
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull PeachSodaJeiRecipe recipe,
                          @NotNull IFocusGroup focuses) {
        builder.addInputSlot(5, 5).addItemStack(new ItemStack(ModItems.TENSHI_INGOT.get()));
        builder.addInputSlot(25, 5).addItemStack(recipe.potion());
        builder.addOutputSlot(72, 5).addItemStack(recipe.output());
    }

    @Override
    public @NotNull RecipeType<PeachSodaJeiRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("jei.kogasa_addiction.category.peach_soda");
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
    public void draw(@NotNull PeachSodaJeiRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView,
                     @NotNull GuiGraphics guiGraphics, double mouseX, double mouseY) {
        background.draw(guiGraphics, 0, 0);
        slot.draw(guiGraphics, 4, 4);
        slot.draw(guiGraphics, 24, 4);
        slot.draw(guiGraphics, 71, 4);
        arrow.draw(guiGraphics, 47, 6);
    }
}
