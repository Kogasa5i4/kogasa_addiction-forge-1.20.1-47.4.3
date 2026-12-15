package net.kogasachan.kogasa_addiction_compat.compat;

import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 兼容附属的方块/物品注册。
 *
 * <p>彩虹矿石与彩虹水晶先注册好占位，后续扩展：
 * <ul>
 *   <li>彩虹水晶与物品“结合”，开启该物品的全部本模组功能；</li>
 *   <li>彩虹水晶丢进熔岩/熔岩炼药锅，按概率转化为随机能力锭。</li>
 * </ul>
 */
public final class CompatRegistry {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, KogasaCompatAddon.MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, KogasaCompatAddon.MODID);

    /**
     * 彩虹矿石：只在高空（默认 Y≥128）生成
     */
    public static final RegistryObject<Block> RAINBOW_ORE = BLOCKS.register("rainbow_ore",
            () -> new DropExperienceBlock(
                    BlockBehaviour.Properties.copy(Blocks.IRON_ORE)
                            .strength(3.0F, 3.0F)
                            .requiresCorrectToolForDrops()
                            .sound(SoundType.STONE),
                    UniformInt.of(0, 2)));

    /**
     * 彩虹水晶：兼容层的“钥匙”物品
     */
    public static final RegistryObject<Item> RAINBOW_CRYSTAL = ITEMS.register("rainbow_crystal",
            () -> new RainbowCrystalItem(new Item.Properties().fireResistant()));

    /** 空白装备蓝图；写入目标 ID 后与主模组非专业化装备合成。 */
    public static final RegistryObject<Item> EQUIPMENT_BLUEPRINT = ITEMS.register("equipment_blueprint",
            () -> new EquipmentBlueprintItem(new Item.Properties().fireResistant().stacksTo(1)));

    public static final RegistryObject<Item> RAINBOW_ORE_ITEM = ITEMS.register("rainbow_ore",
            () -> new BlockItem(RAINBOW_ORE.get(), new Item.Properties().fireResistant()));

    /**
     * 彩蛋方块：主世界的伪“远古残骸”。属性/贴图照抄远古残骸，但不在创造标签里展示。
     */
    public static final RegistryObject<Block> ANCIENT_DEBRIS_MIMIC = BLOCKS.register("ancient_debris_mimic",
            () -> new MimicAncientDebrisBlock(BlockBehaviour.Properties.copy(Blocks.ANCIENT_DEBRIS)));

    public static final RegistryObject<Item> ANCIENT_DEBRIS_MIMIC_ITEM = ITEMS.register("ancient_debris_mimic",
            () -> new MimicAncientDebrisItem(ANCIENT_DEBRIS_MIMIC.get(), new Item.Properties().fireResistant()));

    private CompatRegistry() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
    }
}
