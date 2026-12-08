package net.kogasachan.kogasa_addiction_compat.compat;

import com.google.gson.JsonObject;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.IIngredientSerializer;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Stream;

/**
 * 配方展示用材料：显示带 NBT 的目标物品（如格洛克 17 / 无铭刀），
 * 但匹配时只检查物品 ID，不要求玩家手上的 NBT 完全一致。
 *
 * <p>这样 JEI 能看到“格洛克 17”这类目标 NBT，同时用任意状态的目标物品都能合成。
 */
public final class DisplayNbtIngredient extends Ingredient {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath("kogasa_addiction_compat", "display_nbt");

    public static final IIngredientSerializer<DisplayNbtIngredient> SERIALIZER =
            new IIngredientSerializer<>() {
                @Override
                public @NotNull DisplayNbtIngredient parse(FriendlyByteBuf buf) {
                    return new DisplayNbtIngredient(buf.readItem());
                }

                @Override
                public @NotNull DisplayNbtIngredient parse(@NotNull JsonObject json) {
                    var item = CraftingHelper.getItem(GsonHelper.getAsString(json, "item"), true);
                    CompoundTag nbt = json.has("nbt")
                            ? CraftingHelper.getNBT(json.get("nbt"))
                            : new CompoundTag();
                    ItemStack display = new ItemStack(item);
                    if (!nbt.isEmpty()) display.setTag(nbt);
                    return new DisplayNbtIngredient(display);
                }

                @Override
                public void write(FriendlyByteBuf buf, DisplayNbtIngredient ingredient) {
                    buf.writeItem(ingredient.display);
                }
            };

    private final ItemStack display;

    public DisplayNbtIngredient(ItemStack display) {
        super(Stream.of(new Ingredient.ItemValue(display.copy())));
        this.display = display.copy();
    }

    @Override
    public boolean test(ItemStack stack) {
        return !stack.isEmpty() && stack.is(display.getItem());
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public @NotNull IIngredientSerializer<? extends Ingredient> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public @NotNull JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", ID.toString());
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(display.getItem());
        if (itemId != null) json.addProperty("item", itemId.toString());
        if (display.hasTag()) json.addProperty("nbt", display.getTag().toString());
        return json;
    }
}
