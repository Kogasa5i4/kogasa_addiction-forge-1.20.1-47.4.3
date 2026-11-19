package net.kogasachan.kogasa_addiction.event.common;

import net.kogasachan.kogasa_addiction.KogasaAddiction;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecialization;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecializationProfile;
import net.kogasachan.kogasa_addiction.item.specialization.KogasaSpecializations;
import net.kogasachan.kogasa_addiction.util.KogasaEquipmentData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * 专业化工具的服务端行为。
 *
 * <ul>
 *   <li>采掘锤 / 采掘铲：沿当前挖掘面方向 3×3 范围破坏；</li>
 *   <li>园艺镰：范围收割成熟作物、自动补种，并按成长值产生额外作物。</li>
 * </ul>
 *
 * <p>范围破坏会重新发出 {@link BlockEvent.BreakEvent}，让领地/保护类模组有机会拒绝。
 */
@Mod.EventBusSubscriber(modid = KogasaAddiction.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class KogasaAreaToolHandler {

    private static final ThreadLocal<Boolean> BREAKING = ThreadLocal.withInitial(() -> false);

    private KogasaAreaToolHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        if (event.isCanceled()) return;

        ItemStack tool = player.getMainHandItem();
        KogasaSpecialization specialization = KogasaSpecializations.specialization(tool);
        if (specialization == null) return;

        if (specialization == KogasaSpecialization.GARDEN_SCYTHE) {
            BlockState originState = event.getState();
            if (isMatureHarvestable(originState)) {
                event.setCanceled(true);
                harvestArea(level, player, tool, event.getPos(),
                        KogasaSpecializations.profile(tool));
                return;
            }
            if (isMatureSweetBerry(originState)) {
                event.setCanceled(true);
                harvestSweetBerries(level, player, tool, event.getPos());
                return;
            }
            if (isGlowVine(originState)) {
                if (harvestGlowVines(level, player, tool, event.getPos())) {
                    event.setCanceled(true);
                }
                return;
            }
            if (isColumnPlant(originState)) {
                if (harvestColumns(level, player, tool, event.getPos())) {
                    event.setCanceled(true);
                }
                return;
            }
            if (isVineBlock(originState)) {
                if (harvestVines(level, player, tool, event.getPos())) {
                    event.setCanceled(true);
                }
                return;
            }
            if (isGenericBerry(originState)) {
                if (harvestGenericBerries(level, player, tool, event.getPos())) {
                    event.setCanceled(true);
                }
                return;
            }
            return;
        }

        if (specialization != KogasaSpecialization.MINING_HAMMER
                && specialization != KogasaSpecialization.MINING_SHOVEL) {
            return;
        }

        if (BREAKING.get()) return;
        BREAKING.set(true);
        try {
            breakArea(level, player, tool, event.getPos());
        } finally {
            BREAKING.set(false);
        }
    }

    private static void breakArea(ServerLevel level, ServerPlayer player, ItemStack tool,
                                  BlockPos origin) {
        Direction face = miningFace(player, origin);
        Direction.Axis axis = face.getAxis();
        int damaged = 0;

        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) continue;
                if (tool.isEmpty()) return;

                BlockPos pos = switch (axis) {
                    case X -> origin.offset(0, a, b);
                    case Y -> origin.offset(a, 0, b);
                    case Z -> origin.offset(a, b, 0);
                };

                BlockState state = level.getBlockState(pos);
                if (state.isAir() || state.liquid()) continue;
                if (state.getDestroySpeed(level, pos) < 0) continue;
                if (level.getBlockEntity(pos) != null) continue;
                if (!player.hasCorrectToolForDrops(state)) continue;

                BlockEvent.BreakEvent extra = new BlockEvent.BreakEvent(level, pos, state, player);
                if (net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(extra)) continue;

                if (level.destroyBlock(pos, !player.getAbilities().instabuild, player)) {
                    // destroyBlock 在部分路径不会给客户端发送周围方块的破坏粒子。
                    level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
                    damaged++;
                    if (!player.getAbilities().instabuild) {
                        tool.hurtAndBreak(1, player,
                                p -> p.broadcastBreakEvent(net.minecraft.world.entity.EquipmentSlot.MAINHAND));
                    }
                }
            }
        }
        if (damaged > 0) player.causeFoodExhaustion(0.01F * damaged);
    }

    /**
     * 优先用玩家射线命中的方块面；服务端射线未命中时用视线主轴兜底。
     */
    private static Direction miningFace(ServerPlayer player, BlockPos origin) {
        HitResult hit = player.pick(6.0D, 1.0F, false);
        if (hit instanceof BlockHitResult blockHit
                && blockHit.getType() == HitResult.Type.BLOCK
                && blockHit.getBlockPos().equals(origin)) {
            return blockHit.getDirection();
        }

        Vec3 look = player.getViewVector(1.0F);
        double ax = Math.abs(look.x);
        double ay = Math.abs(look.y);
        double az = Math.abs(look.z);
        if (ay >= ax && ay >= az) return look.y >= 0.0D ? Direction.DOWN : Direction.UP;
        if (ax >= az) return look.x >= 0.0D ? Direction.WEST : Direction.EAST;
        return look.z >= 0.0D ? Direction.NORTH : Direction.SOUTH;
    }

    private static void harvestSweetBerries(ServerLevel level, ServerPlayer player,
                                            ItemStack tool, BlockPos origin) {
        double growth = Math.max(0.0D, KogasaEquipmentData.getGrowth(tool));
        int harvested = 0;
        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-1, 0, -1), origin.offset(1, 0, 1))) {
            if (tool.isEmpty()) return;
            BlockState state = level.getBlockState(pos);
            if (!isMatureSweetBerry(state)) continue;
            List<ItemStack> drops = new ArrayList<>(Block.getDrops(
                    state, level, pos, null, player, tool));
            level.setBlock(pos, state.setValue(SweetBerryBushBlock.AGE, 1), Block.UPDATE_ALL);
            popDropsWithBonus(level, pos, drops, growth);
            state.spawnAfterBreak(level, pos, tool, false);
            harvested++;
            damageTool(player, tool);
        }
        if (harvested > 0) player.causeFoodExhaustion(0.01F * harvested);
    }

    private static boolean harvestGlowVines(ServerLevel level, ServerPlayer player,
                                            ItemStack tool, BlockPos origin) {
        double growth = Math.max(0.0D, KogasaEquipmentData.getGrowth(tool));
        boolean hasBerries = false;
        for (int x = -1; x <= 1 && !hasBerries; x++) {
            for (int z = -1; z <= 1 && !hasBerries; z++) {
                for (int y = -16; y <= 16; y++) {
                    BlockState state = level.getBlockState(origin.offset(x, y, z));
                    if (isGlowVine(state) && CaveVines.hasGlowBerries(state)) {
                        hasBerries = true;
                        break;
                    }
                }
            }
        }
        if (!hasBerries) return false;

        int harvested = 0;
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int y = -16; y <= 16; y++) {
                    if (tool.isEmpty()) return harvested > 0;
                    BlockPos pos = origin.offset(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (!isGlowVine(state) || !CaveVines.hasGlowBerries(state)) continue;
                    List<ItemStack> drops = new ArrayList<>(Block.getDrops(
                            state, level, pos, null, player, tool));
                    // 柱状浆果类重置为未成熟，保留整株。
                    if (state.hasProperty(CaveVines.BERRIES)) {
                        level.setBlock(pos, state.setValue(CaveVines.BERRIES, false), Block.UPDATE_ALL);
                    }
                    popDropsWithBonus(level, pos, drops, growth);
                    state.spawnAfterBreak(level, pos, tool, false);
                    harvested++;
                    damageTool(player, tool);
                }
            }
        }
        if (harvested > 0) player.causeFoodExhaustion(0.01F * harvested);
        return harvested > 0;
    }

    private static boolean harvestColumns(ServerLevel level, ServerPlayer player,
                                          ItemStack tool, BlockPos origin) {
        double growth = Math.max(0.0D, KogasaEquipmentData.getGrowth(tool));
        int harvested = 0;
        int minY = level.getMinBuildHeight() + 1;
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (tool.isEmpty()) return harvested > 0;
                BlockPos surface = origin.offset(x, 0, z);
                if (!isColumnPlant(level.getBlockState(surface))) continue;

                int baseY = surface.getY();
                while (baseY > minY && isColumnPlant(level.getBlockState(
                        new BlockPos(surface.getX(), baseY - 1, surface.getZ())))) {
                    baseY--;
                }
                BlockPos base = new BlockPos(surface.getX(), baseY, surface.getZ());
                if (isColumnPlant(level.getBlockState(base.below()))) continue;

                // 保留最底部一块；只收获其上方部分。
                for (int y = baseY + 1; y < baseY + 32; y++) {
                    BlockPos pos = new BlockPos(base.getX(), y, base.getZ());
                    BlockState state = level.getBlockState(pos);
                    if (!isColumnPlant(state)) break;
                    List<ItemStack> drops = new ArrayList<>(Block.getDrops(
                            state, level, pos, null, player, tool));
                    level.removeBlock(pos, false);
                    popDropsWithBonus(level, pos, drops, growth);
                    state.spawnAfterBreak(level, pos, tool, false);
                    harvested++;
                    damageTool(player, tool);
                }
            }
        }
        if (harvested > 0) player.causeFoodExhaustion(0.01F * harvested);
        return harvested > 0;
    }

    private static boolean harvestGenericBerries(ServerLevel level, ServerPlayer player,
                                                 ItemStack tool, BlockPos origin) {
        double growth = Math.max(0.0D, KogasaEquipmentData.getGrowth(tool));
        Block originBlock = level.getBlockState(origin).getBlock();
        int harvested = 0;
        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-1, 0, -1), origin.offset(1, 0, 1))) {
            if (tool.isEmpty()) return harvested > 0;
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() != originBlock || !isGenericBerry(state)) continue;
            List<ItemStack> drops = new ArrayList<>(Block.getDrops(
                    state, level, pos, null, player, tool));
            BlockState reset = resetToImmature(state);
            if (reset != null) {
                level.setBlock(pos, reset, Block.UPDATE_ALL);
            }
            popDropsWithBonus(level, pos, drops, growth);
            state.spawnAfterBreak(level, pos, tool, false);
            harvested++;
            damageTool(player, tool);
        }
        if (harvested > 0) player.causeFoodExhaustion(0.01F * harvested);
        return harvested > 0;
    }

    /**
     * 藤蔓类：默认保留柱顶（普通藤蔓、垂泪藤及未知模组藤蔓）；
     * 缠怨藤保留柱底。收获部分自带精准采集，直接掉藤蔓本身。
     */
    private static boolean harvestVines(ServerLevel level, ServerPlayer player,
                                        ItemStack tool, BlockPos origin) {
        BlockState originState = level.getBlockState(origin);
        boolean twisting = isTwistingVine(originState);
        double growth = Math.max(0.0D, KogasaEquipmentData.getGrowth(tool));
        int harvested = 0;

        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (tool.isEmpty()) return harvested > 0;
                List<BlockPos> column = new ArrayList<>();
                for (int y = -16; y <= 16; y++) {
                    BlockPos pos = origin.offset(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (isVineBlock(state)) column.add(pos.immutable());
                }
                if (column.isEmpty()) continue;

                int keepIndex = twisting ? 0 : column.size() - 1;
                for (int i = 0; i < column.size(); i++) {
                    if (i == keepIndex) continue;
                    BlockPos pos = column.get(i);
                    BlockState state = level.getBlockState(pos);
                    if (!isVineBlock(state)) continue;

                    ItemStack drop = state.getBlock().getCloneItemStack(level, pos, state);
                    if (drop.isEmpty()) drop = new ItemStack(state.getBlock().asItem());
                    level.removeBlock(pos, false);
                    if (!drop.isEmpty()) {
                        List<ItemStack> drops = new ArrayList<>();
                        drops.add(drop);
                        popDropsWithBonus(level, pos, drops, growth);
                    }
                    state.spawnAfterBreak(level, pos, tool, false);
                    harvested++;
                    damageTool(player, tool);
                }
            }
        }
        if (harvested > 0) player.causeFoodExhaustion(0.01F * harvested);
        return harvested > 0;
    }

    /** 柱状浆果/模组浆果重置为未成熟状态；无法判断时保留原方块。 */
    private static BlockState resetToImmature(BlockState state) {
        if (state.hasProperty(CaveVines.BERRIES)) {
            return state.setValue(CaveVines.BERRIES, false);
        }
        for (Property<?> property : state.getProperties()) {
            if (property instanceof IntegerProperty age
                    && property.getName().equalsIgnoreCase("age")) {
                int min = Integer.MAX_VALUE;
                for (int value : age.getPossibleValues()) min = Math.min(min, value);
                if (min != Integer.MAX_VALUE) return state.setValue(age, min);
            }
        }
        BlockState defaultState = state.getBlock().defaultBlockState();
        return defaultState.equals(state) ? null : defaultState;
    }

    private static boolean isVineBlock(BlockState state) {
        if (state.getBlock() instanceof CaveVines) return false;
        if (state.getBlock() instanceof VineBlock
                || state.getBlock() instanceof WeepingVinesBlock
                || state.getBlock() instanceof WeepingVinesPlantBlock
                || state.getBlock() instanceof TwistingVinesBlock
                || state.getBlock() instanceof TwistingVinesPlantBlock) {
            return true;
        }
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        String path = id == null ? "" : id.getPath().toLowerCase();
        String className = state.getBlock().getClass().getSimpleName().toLowerCase();
        return (path.contains("vine") || path.contains("ivy")
                || className.contains("vine") || className.contains("ivy"))
                && !path.contains("cave");
    }

    private static boolean isTwistingVine(BlockState state) {
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        String path = id == null ? "" : id.getPath().toLowerCase();
        String className = state.getBlock().getClass().getSimpleName().toLowerCase();
        return path.contains("twisting") || className.contains("twisting");
    }

    private static void popDropsWithBonus(ServerLevel level, BlockPos pos,
                                          List<ItemStack> drops, double growth) {
        int guaranteed = (int) Math.floor(growth);
        double chance = growth - guaranteed;
        for (ItemStack drop : drops) {
            if (drop.isEmpty()) continue;
            Block.popResource(level, pos, drop);
            int extra = guaranteed;
            if (chance > 0.0D && level.random.nextDouble() < chance) extra++;
            for (int i = 0; i < extra; i++) {
                Block.popResource(level, pos, drop.copyWithCount(1));
            }
        }
    }

    private static void damageTool(ServerPlayer player, ItemStack tool) {
        if (player.getAbilities().instabuild || tool.isEmpty()) return;
        tool.hurtAndBreak(1, player,
                p -> p.broadcastBreakEvent(net.minecraft.world.entity.EquipmentSlot.MAINHAND));
    }

    private static boolean isMatureSweetBerry(BlockState state) {
        return state.getBlock() instanceof SweetBerryBushBlock
                && state.hasProperty(SweetBerryBushBlock.AGE)
                && state.getValue(SweetBerryBushBlock.AGE) == 3;
    }

    private static boolean isGlowVine(BlockState state) {
        return state.getBlock() instanceof CaveVines;
    }

    private static boolean isColumnPlant(BlockState state) {
        return state.is(Blocks.SUGAR_CANE) || state.is(Blocks.CACTUS) || state.is(Blocks.BAMBOO);
    }

    private static boolean isGenericBerry(BlockState state) {
        if (state.getBlock() instanceof SweetBerryBushBlock || state.getBlock() instanceof CaveVines) {
            return false;
        }
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        String path = id == null ? "" : id.getPath().toLowerCase();
        String className = state.getBlock().getClass().getSimpleName().toLowerCase();
        return path.contains("berry") || className.contains("berry");
    }

    private static void harvestArea(ServerLevel level, ServerPlayer player, ItemStack tool,
                                    BlockPos origin, KogasaSpecializationProfile profile) {
        if (profile == null || BREAKING.get()) return;
        BREAKING.set(true);
        try {
            int radius = Math.max(0, profile.areaRadius());
            double growth = Math.max(0.0D, KogasaEquipmentData.getGrowth(tool));
            int guaranteedExtra = (int) Math.floor(growth);
            double extraChance = growth - guaranteedExtra;

            for (BlockPos pos : BlockPos.betweenClosed(
                    origin.offset(-radius, -1, -radius),
                    origin.offset(radius, 1, radius))) {
                if (tool.isEmpty()) return;
                BlockState state = level.getBlockState(pos);
                if (!isMatureHarvestable(state)) continue;
                if (!player.hasCorrectToolForDrops(state)) continue;

                List<ItemStack> drops = new ArrayList<>(Block.getDrops(
                        state, level, pos, null, player, tool));
                consumeSeedFromDrops(drops);

                BlockState replanted = getReplantedState(state);
                if (replanted != null) {
                    level.setBlock(pos, replanted, Block.UPDATE_ALL);
                } else {
                    level.removeBlock(pos, false);
                }

                for (ItemStack drop : drops) {
                    if (drop.isEmpty()) continue;
                    Block.popResource(level, pos, drop);
                    int extra = guaranteedExtra;
                    if (extraChance > 0.0D && level.random.nextDouble() < extraChance) extra++;
                    for (int i = 0; i < extra; i++) {
                        Block.popResource(level, pos, drop.copyWithCount(1));
                    }
                }
                state.spawnAfterBreak(level, pos, tool, false);

                if (!player.getAbilities().instabuild) {
                    tool.hurtAndBreak(1, player,
                            p -> p.broadcastBreakEvent(net.minecraft.world.entity.EquipmentSlot.MAINHAND));
                }
            }
            player.causeFoodExhaustion(0.01F);
        } finally {
            BREAKING.set(false);
        }
    }

    /** 成熟可收获：原版作物、下界疣、可可豆；模组作物继承 CropBlock 时自动覆盖。 */
    private static boolean isMatureHarvestable(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof CropBlock crop) return crop.isMaxAge(state);
        if (block instanceof NetherWartBlock) return state.getValue(NetherWartBlock.AGE) == 3;
        if (block instanceof CocoaBlock) return state.getValue(CocoaBlock.AGE) == 2;
        return false;
    }

    private static BlockState getReplantedState(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof CropBlock crop) return crop.getStateForAge(0);
        if (block instanceof NetherWartBlock) return state.setValue(NetherWartBlock.AGE, 0);
        if (block instanceof CocoaBlock) return state.setValue(CocoaBlock.AGE, 0);
        return null;
    }

    /**
     * 从掉落物中扣 1 个种子用于补种；优先多份种子，其次单份种子（且还有其它掉落），
     * 最后才从多份非种子掉落中扣 1 个。
     */
    private static void consumeSeedFromDrops(List<ItemStack> drops) {
        ItemStack doubleSeed = null;
        ItemStack singleSeed = null;
        ItemStack doubleOther = null;
        for (ItemStack drop : drops) {
            boolean seed = isSeedItem(drop);
            if (seed) {
                if (drop.getCount() >= 2 && doubleSeed == null) doubleSeed = drop;
                else if (drop.getCount() == 1 && singleSeed == null) singleSeed = drop;
            } else if (drop.getCount() >= 2 && doubleOther == null) {
                doubleOther = drop;
            }
        }
        if (doubleSeed != null) doubleSeed.shrink(1);
        else if (singleSeed != null && drops.size() > 1) singleSeed.shrink(1);
        else if (doubleOther != null) doubleOther.shrink(1);
        drops.removeIf(ItemStack::isEmpty);
    }

    private static boolean isSeedItem(ItemStack stack) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null) return false;
        String path = id.getPath();
        return path.endsWith("_seeds") || path.endsWith("_seed")
                || path.startsWith("seeds_") || path.startsWith("seed_")
                || path.equals("seeds") || path.equals("seed");
    }
}
