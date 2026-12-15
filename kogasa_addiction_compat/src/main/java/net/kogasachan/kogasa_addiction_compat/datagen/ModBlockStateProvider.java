package net.kogasachan.kogasa_addiction_compat.datagen;

import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.kogasachan.kogasa_addiction_compat.compat.CompatRegistry;
import net.minecraft.data.PackOutput;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

/**
 * 方块状态与方块/物品模型。
 */
public class ModBlockStateProvider extends BlockStateProvider {

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, KogasaCompatAddon.MODID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        simpleBlock(CompatRegistry.RAINBOW_ORE.get());
        // 方块物品模型（背包/手持里用）
        itemModels().withExistingParent("rainbow_ore", modLoc("block/rainbow_ore"));

        // 彩蛋：外观直接引用原版远古残骸的贴图
        simpleBlock(CompatRegistry.ANCIENT_DEBRIS_MIMIC.get(),
                models().cubeColumn("ancient_debris_mimic",
                        net.minecraft.resources.ResourceLocation.withDefaultNamespace("block/ancient_debris_side"),
                        net.minecraft.resources.ResourceLocation.withDefaultNamespace("block/ancient_debris_top")));
        itemModels().withExistingParent("ancient_debris_mimic", modLoc("block/ancient_debris_mimic"));
    }
}
