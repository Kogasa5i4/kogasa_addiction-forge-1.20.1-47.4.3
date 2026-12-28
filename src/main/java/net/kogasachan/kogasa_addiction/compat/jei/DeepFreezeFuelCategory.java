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
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 深寒冻炉燃料页：每种可用燃料单独一条，显示其燃烧时间。
 */
public class DeepFreezeFuelCategory implements IRecipeCategory<DeepFreezeFuelRecipe> {

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(KogasaAddiction.MODID, "deep_freeze_fuel");
    public static final RecipeType<DeepFreezeFuelRecipe> RECIPE_TYPE =
            RecipeType.create(KogasaAddiction.MODID, "deep_freeze_fuel", DeepFreezeFuelRecipe.class);

    private static final int WIDTH = 124;
    private static final int HEIGHT = 26;

    private final IDrawable icon;
    private final IDrawable background;
    private final IDrawable slot;

    public DeepFreezeFuelCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.DEEP_FREEZE_FURNACE_ITEM.get()));
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.slot = guiHelper.getSlotDrawable();
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull DeepFreezeFuelRecipe recipe,
                          @NotNull IFocusGroup focuses) {
        builder.addInputSlot(4, 3)
                .addItemStack(recipe.fuel())
                .addRichTooltipCallback((slotView, tooltip) -> tooltip.add(
                        Component.translatable("jei.kogasa_addiction.deep_freeze.burn_time", recipe.burnTime())
                                .withStyle(ChatFormatting.AQUA)));
    }

    @Override
    public @NotNull RecipeType<DeepFreezeFuelRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("jei.kogasa_addiction.category.deep_freeze_fuel");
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
    public void draw(@NotNull DeepFreezeFuelRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView,
                     @NotNull GuiGraphics guiGraphics, double mouseX, double mouseY) {
        background.draw(guiGraphics, 0, 0);
        slot.draw(guiGraphics, 3, 2);

        Font font = Minecraft.getInstance().font;
        Component burnTime = Component.translatable(
                "jei.kogasa_addiction.deep_freeze.burn_time", recipe.burnTime());
        guiGraphics.drawString(font, burnTime, 26, (HEIGHT - font.lineHeight) / 2 + 1, 0xFF404040, false);
    }
}
