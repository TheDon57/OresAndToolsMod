package de.thedon.oresandtools.nuke;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.block.custom.NukeBlock;
import de.thedon.oresandtools.effect.RadiationEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * What goes on after a nuke went off in a dimension: the heat scorches the land, the crater is dug out over several
 * ticks, which sets off any TNT and nukes in it, the sea rushes back into it, a mushroom cloud rises and the place stays radioactive for a while. It is saved with the world, so that leaving halfway loses nothing.
 */
public class NukeAftermath extends SavedData {
    // How deep the crater goes compared to how wide it is
    private static final double DEPTH = 0.6;
    // How far apart the bumps in the wall of the crater are
    private static final int BUMP_SIZE = 5;
    // Blocks looked at and blocks removed per tick at most
    private static final int SCANNED_PER_TICK = 40_000;
    private static final int REMOVED_PER_TICK = 4_000;
    // The flood gets one block further in this many ticks
    private static final int FLOOD_STEP_TICKS = 3;
    // A sea or river with this many places to run in from floods the crater, less is no more than a pool
    private static final int SEA_FROM = 20;
    private static final Direction[] DOWNHILL =
            {Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
    // Anything as tough as an Ender Chest survives, like obsidian, anvils and everything made of Enderite
    private static final float SURVIVES_FROM_RESISTANCE = 600;
    private static final int CLOUD_TICKS = 100;
    // A nuke set off by another one follows this soon, as TNT does
    private static final int CHAIN_FUSE_MIN = 10;
    private static final int CHAIN_FUSE_SPREAD = 20;
    // How far the heat wave gets each tick beyond the crater
    private static final int SCORCH_STEP = 3;
    // Contact with radiation must not pause for longer than this, or it would not get stronger
    private static final int IRRADIATE_EVERY = 10;
    private static final ParticleOptions FALLOUT = new DustParticleOptions(0x78FF00, 1.2F);

    private static final Codec<NukeAftermath> CODEC = Blast.CODEC.listOf().fieldOf("blasts").codec()
            .xmap(NukeAftermath::new, data -> List.copyOf(data.blasts));
    private static final SavedDataType<NukeAftermath> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "nuke_aftermath"), NukeAftermath::new, CODEC);

    private final List<Blast> blasts = new ArrayList<>();

    private NukeAftermath() {
    }

    private NukeAftermath(List<Blast> blasts) {
        this.blasts.addAll(blasts);
    }

    public static NukeAftermath get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    public void add(BlockPos center, int radius, int scorchRadius, boolean blockDamage, int falloutTicks) {
        blasts.add(new Blast(center, radius, 0, blockDamage ? 0 : -1, falloutTicks, blockDamage ? scorchRadius : 0, 0));
        setDirty();
    }

    public void tick(ServerLevel level) {
        if (blasts.isEmpty()) {
            return;
        }
        // A chain reaction sets off many at once. Only one crater is dug at a time, or the server would stall
        boolean digging = false;
        for (Blast blast : blasts) {
            blast.tick(level, !digging);
            digging |= blast.isDigging();
        }
        blasts.removeIf(Blast::isOver);
        setDirty();
    }

    private static final class Blast {
        static final Codec<Blast> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockPos.CODEC.fieldOf("center").forGetter(blast -> blast.center),
                Codec.INT.fieldOf("radius").forGetter(blast -> blast.radius),
                Codec.INT.fieldOf("age").forGetter(blast -> blast.age),
                Codec.INT.fieldOf("next").forGetter(blast -> blast.next),
                Codec.INT.fieldOf("fallout").forGetter(blast -> blast.fallout),
                Codec.INT.optionalFieldOf("scorch_radius", 0).forGetter(blast -> blast.scorchRadius),
                Codec.INT.optionalFieldOf("scorched", 0).forGetter(blast -> blast.scorched)
        ).apply(instance, Blast::new));

        private final BlockPos center;
        private final int radius;
        private int age;
        // How far the digging has got, counting through the box around the crater from the top down, and after that
        // through the slightly larger box in which the fluids are set flowing. It stays at the end while water floods
        // the crater. -1 once done
        private int next;
        private int fallout;
        private final int scorchRadius;
        // How far the heat wave has got
        private int scorched;
        // Where the flood goes on from. Not saved, after a restart the water around the crater is looked for again
        private final Deque<BlockPos> flood = new ArrayDeque<>();
        private boolean searched;
        // What is left of the step the flood is taking
        private int wave;

        private Blast(BlockPos center, int radius, int age, int next, int fallout, int scorchRadius, int scorched) {
            this.center = center;
            this.radius = radius;
            this.age = age;
            this.next = next;
            this.fallout = fallout;
            this.scorchRadius = scorchRadius;
            this.scorched = scorched;
        }

        boolean isOver() {
            return next < 0 && scorched >= scorchRadius && fallout <= 0 && age >= CLOUD_TICKS;
        }

        void tick(ServerLevel level, boolean mayDig) {
            age++;
            // Before the digging: the whole crater at once, so that no plant is left to drop when the ground goes
            if (scorched < scorchRadius) {
                int to = Math.min(scorched == 0 ? radius : scorched + SCORCH_STEP, scorchRadius);
                NukeScorch.scorch(level, center, scorchRadius, scorched, to);
                scorched = to;
            }
            if (isDigging()) {
                if (!mayDig) {
                    // Another crater comes first
                } else if (next < diggingSteps()) {
                    dig(level);
                } else {
                    // A restart in between loses what was found so far
                    if (!searched) {
                        next = diggingSteps();
                        searched = true;
                    }
                    settle(level);
                }
            } else if (next >= 0) {
                if (searched) {
                    flood(level);
                } else {
                    next = diggingSteps();
                }
            }
            if (age < CLOUD_TICKS && age % 2 == 0) {
                cloud(level);
            }
            if (fallout > 0) {
                fallout--;
                if (age % IRRADIATE_EVERY == 0) {
                    irradiate(level);
                }
            }
        }

        /* Whether the crater is still being dug out or looked over afterwards */
        boolean isDigging() {
            return next >= 0 && next < diggingSteps() + settlingSteps();
        }

        private int depth() {
            return (int) Math.round(radius * DEPTH);
        }

        private int diggingSteps() {
            int width = 2 * radius + 1;
            return (radius + depth() + 1) * width * width;
        }

        private int settlingSteps() {
            int width = 2 * radius + 3;
            return (radius + depth() + 3) * width * width;
        }

        private void dig(ServerLevel level) {
            int width = 2 * radius + 1;
            int volume = diggingSteps();
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            int removed = 0;
            boolean steam = false;
            for (int scanned = 0; scanned < SCANNED_PER_TICK && removed < REMOVED_PER_TICK && next < volume; scanned++) {
                int x = next % width - radius;
                int z = next / width % width - radius;
                int y = radius - next / (width * width);
                next++;
                double distance = distance(x, y, z);
                if (distance > 1) {
                    continue;
                }
                pos.setWithOffset(center, x, y, z);
                if (level.isOutsideBuildHeight(pos)) {
                    continue;
                }
                // A bumpy, slightly crumbled wall looks less like a cut out ball. Fluids go all the way out, as a bump
                // of lava or water would be left hanging in the air, and so does what can explode
                double edge = 1 - 0.18 * bumps(pos) - 0.03 * noise(pos.getX(), pos.getY(), pos.getZ());
                if (distance > edge * edge && level.getFluidState(pos).isEmpty() && !explodes(level.getBlockState(pos))) {
                    continue;
                }
                boolean water = level.getFluidState(pos).is(FluidTags.WATER);
                if (remove(level, pos, distance > 0.6)) {
                    removed++;
                    steam |= water;
                }
            }
            if (steam) {
                boil(level);
            }
        }

        /*
         * Most of the crater is dug without telling the neighbours, so water and lava which ran in meanwhile stand
         * still, as do those around it. This sets them flowing, as a changed neighbour would, and looks for the places
         * where water stands at the side of the crater.
         */
        private void settle(ServerLevel level) {
            int width = 2 * radius + 3;
            int volume = settlingSteps();
            int first = diggingSteps();
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            for (int scanned = 0; scanned < SCANNED_PER_TICK && next - first < volume; scanned++, next++) {
                int index = next - first;
                pos.setWithOffset(center, index % width - radius - 1, radius + 1 - index / (width * width),
                        index / width % width - radius - 1);
                FluidState fluid = level.getFluidState(pos);
                // Flowing ones may have lost their source, still ones only need to hear of room to flow into
                if (!fluid.isEmpty() && (!fluid.isSource() || hasRoom(level, pos))) {
                    level.scheduleTick(pos.immutable(), fluid.getType(), fluid.getType().getTickDelay(level));
                }
                if (fluid.isSource() && fluid.is(FluidTags.WATER) && hasRoom(level, pos) && isSea(level, pos)) {
                    flood.add(pos.immutable());
                }
            }
            // Lakes and pools only run in as water does, there is not enough in them to fill a crater
            if (next - first >= volume && flood.size() < SEA_FROM) {
                flood.clear();
                next = -1;
            }
        }

        /*
         * The sea comes back: from its sides and from above, but never higher than it stands. Each step reaches one
         * block further, and is spread over its ticks.
         */
        private void flood(ServerLevel level) {
            int phase = age % FLOOD_STEP_TICKS;
            if (phase == 0) {
                wave = flood.size();
            }
            for (int share = Mth.positiveCeilDiv(wave, FLOOD_STEP_TICKS - phase); share > 0; share--, wave--) {
                BlockPos from = flood.poll();
                for (Direction direction : DOWNHILL) {
                    BlockPos to = from.relative(direction);
                    BlockPos offset = to.subtract(center);
                    if (distance(offset.getX(), offset.getY(), offset.getZ()) > 1 || level.isOutsideBuildHeight(to)
                            || !takesWater(level.getBlockState(to))) {
                        continue;
                    }
                    level.setBlock(to, Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    flood.add(to);
                }
            }
            if (flood.isEmpty()) {
                next = -1;
            }
        }

        /*
         * The sea, as opposed to a lake in a cave or up in the hills: its water stands open right up to the sea level,
         * under ice at most.
         */
        private static boolean isSea(ServerLevel level, BlockPos pos) {
            int surface = level.getSeaLevel();
            BlockPos.MutableBlockPos above = pos.mutable();
            while (above.getY() < surface && (level.getFluidState(above).is(FluidTags.WATER)
                    || level.getBlockState(above).is(BlockTags.ICE))) {
                above.move(Direction.UP);
            }
            return pos.getY() < surface && above.getY() == surface;
        }

        private static boolean takesWater(BlockState state) {
            return state.isAir() || state.is(Blocks.WATER) && !state.getFluidState().isSource();
        }

        private static boolean hasRoom(ServerLevel level, BlockPos pos) {
            for (Direction direction : Direction.values()) {
                if (direction != Direction.UP && takesWater(level.getBlockState(pos.relative(direction)))) {
                    return true;
                }
            }
            return false;
        }

        /* 0 at the center and 1 on the surface of the crater */
        private double distance(int x, int y, int z) {
            double up = y / (y < 0 ? radius * DEPTH : radius);
            return (double) (x * x + z * z) / (radius * radius) + up * up;
        }

        /* Random values on a coarse grid, blended into each other. From 0 to 1 */
        private static double bumps(BlockPos pos) {
            int x = Math.floorDiv(pos.getX(), BUMP_SIZE);
            int y = Math.floorDiv(pos.getY(), BUMP_SIZE);
            int z = Math.floorDiv(pos.getZ(), BUMP_SIZE);
            return Mth.lerp3(Math.floorMod(pos.getX(), BUMP_SIZE) / (double) BUMP_SIZE,
                    Math.floorMod(pos.getY(), BUMP_SIZE) / (double) BUMP_SIZE,
                    Math.floorMod(pos.getZ(), BUMP_SIZE) / (double) BUMP_SIZE,
                    noise(x, y, z), noise(x + 1, y, z), noise(x, y + 1, z), noise(x + 1, y + 1, z),
                    noise(x, y, z + 1), noise(x + 1, y, z + 1), noise(x, y + 1, z + 1), noise(x + 1, y + 1, z + 1));
        }

        /* The same value from 0 to 1 every time for the same place */
        private static double noise(int x, int y, int z) {
            return (Mth.getSeed(x, y, z) >>> 16 & 255) / 255.0;
        }

        private static boolean explodes(BlockState state) {
            return state.getBlock() instanceof TntBlock || state.getBlock() instanceof NukeBlock;
        }

        private static boolean remove(ServerLevel level, BlockPos pos, boolean atEdge) {
            BlockState state = level.getBlockState(pos);
            // Another nuke is as tough as they get, but it goes off as well
            if (state.getBlock() instanceof NukeBlock) {
                if (!level.getGameRules().get(GameRules.TNT_EXPLODES)) {
                    return false;
                }
                NukeBlock.prime(level, pos.immutable(), CHAIN_FUSE_MIN + level.getRandom().nextInt(CHAIN_FUSE_SPREAD));
                return true;
            }
            if (state.isAir() || state.getBlock().getExplosionResistance() >= SURVIVES_FROM_RESISTANCE) {
                return false;
            }
            // Nothing drops, not even the contents of containers
            int flags = Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS;
            // Only where something stays behind do the neighbours need to hear of it, so that sand or a surviving anvil
            // falls. The rest of the crater is next to go, and the fluids are seen to afterwards
            boolean tellNeighbours = atEdge
                    || level.getBlockState(pos.above()).getBlock() instanceof FallingBlock;
            // What the heat left standing here would break off and drop
            if (level.getBlockState(pos.above()).getBlock() instanceof VegetationBlock) {
                level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(),
                        Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_KNOWN_SHAPE);
            }
            flags |= tellNeighbours ? Block.UPDATE_NEIGHBORS : Block.UPDATE_KNOWN_SHAPE;
            // Unlike other explosions it takes fluids with it: water boils away, and lava does not stay behind either
            boolean removed = level.setBlock(pos, Blocks.AIR.defaultBlockState(), flags);
            // TNT is set off as by any explosion
            if (removed && state.getBlock() instanceof TntBlock tnt) {
                tnt.wasExploded(level, pos.immutable(), new ServerExplosion(level, null, null, null,
                        Vec3.atCenterOf(pos), 4, false, Explosion.BlockInteraction.DESTROY));
            }
            return removed;
        }

        /* Where water went up in steam */
        private void boil(ServerLevel level) {
            level.sendParticles(ParticleTypes.CLOUD, true, true, center.getX() + 0.5, center.getY() + 1,
                    center.getZ() + 0.5, 80, radius * 0.4, 2, radius * 0.4, 0.1, 0.2, 0.1,
                    ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
            level.playSound(null, center, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 8.0F, 0.6F);
        }

        private void irradiate(ServerLevel level) {
            Vec3 middle = Vec3.atCenterOf(center);
            level.getEntitiesOfClass(LivingEntity.class, new AABB(middle, middle).inflate(radius),
                            entity -> entity.isAlive() && entity.position().distanceToSqr(middle) <= radius * radius)
                    .forEach(RadiationEffect::irradiate);
            level.sendParticles(FALLOUT, middle.x, middle.y - radius * 0.2, middle.z, radius * 4,
                    radius * 0.4, radius * 0.2, radius * 0.4, 0, 0, 0);
        }

        /* A stem which rises with a cap on top */
        private void cloud(ServerLevel level) {
            double height = radius * 1.4 * Math.min(1, age / 60.0);
            // Campfire smoke is big and stays for long
            smoke(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, height / 2, radius / 24.0, height / 4, 12);
            smoke(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, height, radius * 0.18, radius / 16.0, 24);
            smoke(level, ParticleTypes.LARGE_SMOKE, height, radius * 0.25, radius / 12.0, 30);
            if (age < 40) {
                smoke(level, ParticleTypes.FLAME, height, radius * 0.18, radius / 16.0, 30);
            }
        }

        private void smoke(ServerLevel level, ParticleOptions particle, double height, double width, double thickness,
                           int count) {
            // Seen from far away, whatever the particle settings
            level.sendParticles(particle, true, true, center.getX() + 0.5, center.getY() + height, center.getZ() + 0.5,
                    count, width, thickness, width, 0.02, 0.02, 0.02,
                    ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
        }
    }
}
