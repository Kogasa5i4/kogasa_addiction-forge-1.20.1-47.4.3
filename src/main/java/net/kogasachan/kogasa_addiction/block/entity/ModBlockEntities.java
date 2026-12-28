package net.kogasachan.kogasa_addiction.block.entity;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.block.ModBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, KogasaAddiction.MODID);

    public static final RegistryObject<BlockEntityType<ArtisanAnvilBlockEntity>> ARTISAN_ANVIL =
            BLOCK_ENTITY_TYPES.register("artisan_anvil",
                    () -> BlockEntityType.Builder.of(ArtisanAnvilBlockEntity::new, ModBlocks.ARTISAN_ANVIL.get()).build(null));
    public static final RegistryObject<BlockEntityType<RapidFurnaceBlockEntity>> RAPID_FURNACE =
            BLOCK_ENTITY_TYPES.register("rapid_furnace",
                    () -> BlockEntityType.Builder.of(RapidFurnaceBlockEntity::new, ModBlocks.RAPID_FURNACE.get()).build(null));
    public static final RegistryObject<BlockEntityType<DeepFreezeFurnaceBlockEntity>> DEEP_FREEZE_FURNACE =
            BLOCK_ENTITY_TYPES.register("deep_freeze_furnace",
                    () -> BlockEntityType.Builder.of(DeepFreezeFurnaceBlockEntity::new, ModBlocks.DEEP_FREEZE_FURNACE.get()).build(null));

    private ModBlockEntities() {
    }
}
