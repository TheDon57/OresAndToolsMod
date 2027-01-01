package de.thedon.oresandtools.nuke;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jspecify.annotations.Nullable;

/**
 * The heat of a nuke, which reaches further than its crater and kills what grows there. Grass turns to coarse dirt,
 * plants wither to dry grass and dead bushes, corals die, leaves and crops burn away and snow melts. Trunks are left
 * standing, and nothing which somebody built is touched.
 */
final class NukeScorch {
    // Below the center of the blast it only reaches this far into the ground
    private static final int GROUND_DEPTH = 6;
    // Nothing drops, and nothing is to break off just because its neighbour changed first
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_KNOWN_SHAPE
            | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS;

    private NukeScorch() {
    }

    /** Scorches the columns which are further than {@code from} and at most {@code to} blocks away from the center. */
    static void scorch(ServerLevel level, BlockPos center, int radius, int from, int to) {
        for (int x = -to; x <= to; x++) {
            for (int z = -to; z <= to; z++) {
                int distance = x * x + z * z;
                // The center itself belongs to the first ring
                if (distance <= to * to && (from == 0 || distance > from * from)) {
                    column(level, center, radius, center.getX() + x, center.getZ() + z);
                }
            }
        }
    }

    /* Walks from the top down, until it is deep in the ground */
    private static void column(ServerLevel level, BlockPos center, int radius, int x, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, center.getY(), z);
        // Loading or even generating land just to burn it would stall the server
        if (!level.isLoaded(pos)) {
            return;
        }
        int top = Math.min(center.getY() + radius, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z));
        int bottom = Math.max(level.getMinY(), center.getY() - radius);
        int solid = 0;
        boolean underLeaves = false;
        for (int y = top; y >= bottom && solid < GROUND_DEPTH; y--) {
            pos.setY(y);
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) {
                continue;
            }
            underLeaves |= state.getBlock() instanceof LeavesBlock;
            // Above the center it goes on through hills and ceilings, below it the ground is a shield
            if (y < center.getY() && state.isSolidRender() && !state.is(BlockTags.LOGS)) {
                // The first solid thing under a burnt crown gets what came down from it
                if (underLeaves && solid == 0) {
                    litter(level, pos.above());
                }
                solid++;
            }
            BlockState left = scorched(level, pos, state);
            if (left != null) {
                level.setBlock(pos, left, FLAGS);
                // Snow on leaves would be left hanging in the air
                if (left.isAir() && level.getBlockState(pos.above()).is(Blocks.SNOW)) {
                    level.setBlock(pos.above(), left, FLAGS);
                }
            }
        }
    }

    private static void litter(ServerLevel level, BlockPos pos) {
        RandomSource random = level.getRandom();
        BlockState litter = Blocks.LEAF_LITTER.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING,
                        net.minecraft.core.Direction.Plane.HORIZONTAL.getRandomDirection(random))
                .setValue(BlockStateProperties.SEGMENT_AMOUNT, 1 + random.nextInt(4));
        if (random.nextBoolean() && level.getBlockState(pos).isAir() && litter.canSurvive(level, pos)) {
            level.setBlock(pos, litter, FLAGS);
        }
    }

    /* What the heat leaves of a block, or null if it does not care */
    private static @Nullable BlockState scorched(ServerLevel level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();

        // The ground
        if (block == Blocks.GRASS_BLOCK || block == Blocks.MYCELIUM || block == Blocks.PODZOL
                || block == Blocks.MOSS_BLOCK || block == Blocks.PALE_MOSS_BLOCK) {
            return Blocks.COARSE_DIRT.defaultBlockState();
        }
        if (block == Blocks.CRIMSON_NYLIUM || block == Blocks.WARPED_NYLIUM) {
            return Blocks.NETHERRACK.defaultBlockState();
        }
        if (state.is(Blocks.SNOW)) {
            return Blocks.AIR.defaultBlockState();
        }

        // Corals have dead counterparts of their own
        if (state.is(BlockTags.CORAL_BLOCKS) || state.is(BlockTags.CORALS) || state.is(BlockTags.WALL_CORALS)) {
            Identifier id = BuiltInRegistries.BLOCK.getKey(block);
            if (id.getPath().startsWith("dead_")) {
                return null;
            }
            return BuiltInRegistries.BLOCK.getOptional(id.withPrefix("dead_"))
                    .map(dead -> dead.withPropertiesOf(state))
                    .orElse(null);
        }

        // Plants in a pot
        if (block instanceof FlowerPotBlock pot) {
            return pot.getPotted() == Blocks.AIR || pot.getPotted() == Blocks.DEAD_BUSH
                    ? null : Blocks.POTTED_DEAD_BUSH.defaultBlockState();
        }

        // What is dead already stays as it is
        if (block instanceof DryVegetationBlock || block instanceof LeafLitterBlock || !lives(block)) {
            return null;
        }

        // Where water was around it, water stays
        BlockState gone = state.getFluidState().createLegacyBlock();
        if (!gone.isAir() || state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
                && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
            return gone;
        }
        Block remains = remains(block);
        return remains != null && remains.defaultBlockState().canSurvive(level, pos)
                ? remains.defaultBlockState() : gone;
    }

    /* What a plant leaves standing, or null if nothing */
    private static @Nullable Block remains(Block block) {
        if (block == Blocks.SHORT_GRASS || block == Blocks.FERN) {
            return Blocks.SHORT_DRY_GRASS;
        }
        if (block == Blocks.TALL_GRASS || block == Blocks.LARGE_FERN) {
            return Blocks.TALL_DRY_GRASS;
        }
        if (block instanceof FlowerBlock || block instanceof TallFlowerBlock || block instanceof SaplingBlock
                || block instanceof BushBlock || block instanceof SweetBerryBushBlock || block instanceof AzaleaBlock
                || block instanceof FireflyBushBlock) {
            return Blocks.DEAD_BUSH;
        }
        return null;
    }

    private static boolean lives(Block block) {
        return block instanceof VegetationBlock || block instanceof LeavesBlock || block instanceof VineBlock
                || block instanceof GrowingPlantBlock || block instanceof SugarCaneBlock || block instanceof CactusBlock
                || block instanceof BambooStalkBlock || block instanceof BambooSaplingBlock
                || block instanceof HangingMossBlock || block instanceof MossyCarpetBlock
                || block instanceof HangingRootsBlock || block instanceof SporeBlossomBlock
                || block instanceof GlowLichenBlock || block instanceof CocoaBlock || block instanceof ChorusPlantBlock
                || block instanceof ChorusFlowerBlock || block instanceof BigDripleafBlock
                || block instanceof BigDripleafStemBlock || block instanceof HugeMushroomBlock
                || block instanceof ShelfMushroomBlock || block instanceof FrogspawnBlock
                || block instanceof TurtleEggBlock || block instanceof SnifferEggBlock
                || block == Blocks.PUMPKIN || block == Blocks.MELON || block == Blocks.MOSS_CARPET
                || block == Blocks.NETHER_WART_BLOCK || block == Blocks.WARPED_WART_BLOCK
                || block == Blocks.SHROOMLIGHT;
    }
}
