package net.kogasachan.kogasa_addiction.block;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, KogasaAddiction.MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, KogasaAddiction.MODID);

    public static final RegistryObject<Block> ARTISAN_ANVIL = BLOCKS.register("artisan_anvil",
            () -> new ArtisanAnvilBlock(BlockBehaviour.Properties.copy(Blocks.ANVIL)));
    public static final RegistryObject<Block> RAPID_FURNACE = BLOCKS.register("rapid_furnace",
            () -> new RapidFurnaceBlock(BlockBehaviour.Properties.copy(Blocks.FURNACE)));
    public static final RegistryObject<Block> DEEP_FREEZE_FURNACE = BLOCKS.register("deep_freeze_furnace",
            () -> new DeepFreezeFurnaceBlock(BlockBehaviour.Properties.copy(Blocks.FURNACE)));

    public static final RegistryObject<Item> ARTISAN_ANVIL_ITEM = ITEMS.register("artisan_anvil",
            () -> new BlockItem(ARTISAN_ANVIL.get(), new Item.Properties()));
    public static final RegistryObject<Item> RAPID_FURNACE_ITEM = ITEMS.register("rapid_furnace",
            () -> new BlockItem(RAPID_FURNACE.get(), new Item.Properties()));
    public static final RegistryObject<Item> DEEP_FREEZE_FURNACE_ITEM = ITEMS.register("deep_freeze_furnace",
            () -> new BlockItem(DEEP_FREEZE_FURNACE.get(), new Item.Properties()));

    private ModBlocks() {
    }
}
