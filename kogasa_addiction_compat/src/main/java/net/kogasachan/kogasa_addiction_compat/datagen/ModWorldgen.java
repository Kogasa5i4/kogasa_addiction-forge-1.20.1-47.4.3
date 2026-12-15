package net.kogasachan.kogasa_addiction_compat.datagen;

import net.kogasachan.kogasa_addiction_compat.KogasaCompatAddon;
import net.kogasachan.kogasa_addiction_compat.compat.CompatRegistry;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.heightproviders.TrapezoidHeight;
import net.minecraft.world.level.levelgen.placement.*;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/**
 * 彩虹矿石的世界生成：配置特征 → 放置特征 → 生物群系修饰器。
 *
 * <p>完全套用铁矿石：矿团大小 9、替换石头/深板岩；每区块 45 次（铁矿上部的一半），
 * 高度梯形分布 128~320。
 */
public final class ModWorldgen {

    public static final ResourceKey<ConfiguredFeature<?, ?>> RAINBOW_ORE =
            key(Registries.CONFIGURED_FEATURE, "rainbow_ore");
    public static final ResourceKey<PlacedFeature> RAINBOW_ORE_PLACED =
            key(Registries.PLACED_FEATURE, "rainbow_ore");
    public static final ResourceKey<net.minecraftforge.common.world.BiomeModifier> ADD_RAINBOW_ORE =
            ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS,
                    ResourceLocation.fromNamespaceAndPath(KogasaCompatAddon.MODID, "add_rainbow_ore"));

    // ===== 彩蛋：主世界的伪远古残骸（大小矿脉各一，三角形 -63~24） =====
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANCIENT_DEBRIS_MIMIC_LARGE =
            key(Registries.CONFIGURED_FEATURE, "ancient_debris_mimic_large");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANCIENT_DEBRIS_MIMIC_SMALL =
            key(Registries.CONFIGURED_FEATURE, "ancient_debris_mimic_small");
    public static final ResourceKey<PlacedFeature> ANCIENT_DEBRIS_MIMIC_LARGE_PLACED =
            key(Registries.PLACED_FEATURE, "ancient_debris_mimic_large");
    public static final ResourceKey<PlacedFeature> ANCIENT_DEBRIS_MIMIC_SMALL_PLACED =
            key(Registries.PLACED_FEATURE, "ancient_debris_mimic_small");
    public static final ResourceKey<net.minecraftforge.common.world.BiomeModifier> ADD_ANCIENT_DEBRIS_MIMIC =
            ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS,
                    ResourceLocation.fromNamespaceAndPath(KogasaCompatAddon.MODID, "add_ancient_debris_mimic"));

    private ModWorldgen() {
    }

    public static void bootstrapConfiguredFeatures(BootstapContext<ConfiguredFeature<?, ?>> context) {
        var ore = CompatRegistry.RAINBOW_ORE.get().defaultBlockState();
        context.register(RAINBOW_ORE, new ConfiguredFeature<>(Feature.ORE,
                new OreConfiguration(List.of(
                        OreConfiguration.target(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), ore),
                        OreConfiguration.target(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ore)
                ), 9)));

        // 彩蛋：散矿（scattered_ore）与远古残骸一致，目标改为原版主世界石类标签
        var mimic = CompatRegistry.ANCIENT_DEBRIS_MIMIC.get().defaultBlockState();
        List<OreConfiguration.TargetBlockState> mimicTargets = List.of(
                OreConfiguration.target(new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD), mimic));
        context.register(ANCIENT_DEBRIS_MIMIC_LARGE, new ConfiguredFeature<>(Feature.SCATTERED_ORE,
                new OreConfiguration(mimicTargets, 3, 1.0F)));
        context.register(ANCIENT_DEBRIS_MIMIC_SMALL, new ConfiguredFeature<>(Feature.SCATTERED_ORE,
                new OreConfiguration(mimicTargets, 2, 1.0F)));
    }

    public static void bootstrapPlacedFeatures(BootstapContext<PlacedFeature> context) {
        var configured = context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(RAINBOW_ORE);
        context.register(RAINBOW_ORE_PLACED, new PlacedFeature(configured, List.of(
                CountPlacement.of(45),
                InSquarePlacement.spread(),
                HeightRangePlacement.of(TrapezoidHeight.of(VerticalAnchor.absolute(128), VerticalAnchor.absolute(320))),
                BiomeFilter.biome()
        )));

        // 彩蛋：无 CountPlacement（每区块各一次尝试），三角形高度 -63~24，与原版远古残骸结构一致
        var mimicLarge = context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(ANCIENT_DEBRIS_MIMIC_LARGE);
        var mimicSmall = context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(ANCIENT_DEBRIS_MIMIC_SMALL);
        context.register(ANCIENT_DEBRIS_MIMIC_LARGE_PLACED, new PlacedFeature(mimicLarge, List.of(
                InSquarePlacement.spread(),
                HeightRangePlacement.triangle(VerticalAnchor.absolute(-63), VerticalAnchor.absolute(24)),
                BiomeFilter.biome()
        )));
        context.register(ANCIENT_DEBRIS_MIMIC_SMALL_PLACED, new PlacedFeature(mimicSmall, List.of(
                InSquarePlacement.spread(),
                HeightRangePlacement.triangle(VerticalAnchor.absolute(-63), VerticalAnchor.absolute(24)),
                BiomeFilter.biome()
        )));
    }

    public static void bootstrapBiomeModifiers(BootstapContext<net.minecraftforge.common.world.BiomeModifier> context) {
        HolderSet<Biome> overworld = context.lookup(Registries.BIOME)
                .getOrThrow(TagKey.create(Registries.BIOME, ResourceLocation.withDefaultNamespace("is_overworld")));
        HolderSet<PlacedFeature> features = HolderSet.direct(
                context.lookup(Registries.PLACED_FEATURE).getOrThrow(RAINBOW_ORE_PLACED));

        context.register(ADD_RAINBOW_ORE, new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                overworld, features, GenerationStep.Decoration.UNDERGROUND_ORES));

        HolderSet<PlacedFeature> mimicFeatures = HolderSet.direct(
                context.lookup(Registries.PLACED_FEATURE).getOrThrow(ANCIENT_DEBRIS_MIMIC_LARGE_PLACED),
                context.lookup(Registries.PLACED_FEATURE).getOrThrow(ANCIENT_DEBRIS_MIMIC_SMALL_PLACED));
        context.register(ADD_ANCIENT_DEBRIS_MIMIC, new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                overworld, mimicFeatures, GenerationStep.Decoration.UNDERGROUND_ORES));
    }

    private static <T> ResourceKey<T> key(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> registry, String name) {
        return ResourceKey.create(registry, ResourceLocation.fromNamespaceAndPath(KogasaCompatAddon.MODID, name));
    }
}
