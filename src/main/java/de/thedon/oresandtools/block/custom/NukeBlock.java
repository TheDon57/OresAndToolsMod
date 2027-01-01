package de.thedon.oresandtools.block.custom;

import de.thedon.oresandtools.advancement.Milestone;
import de.thedon.oresandtools.entity.PrimedNuke;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.redstone.Orientation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Only redstone sets it off, or another nuke. It is not built on vanilla's TNT block, which fire, burning arrows and
 * other explosions ignite as well.
 */
public class NukeBlock extends Block {
    // How close a player has to be for the advancement
    private static final int WITNESS_RANGE = 64;

    public NukeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void onPlace(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                           @NotNull BlockState oldState, boolean movedByPiston) {
        if (!oldState.is(this)) {
            primeIfPowered(level, pos);
        }
    }

    @Override
    protected void neighborChanged(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                                   @NotNull Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        primeIfPowered(level, pos);
    }

    private static void primeIfPowered(Level level, BlockPos pos) {
        // Where TNT is not allowed to explode, it doesn't ignite either
        if (!(level instanceof ServerLevel server) || !server.getGameRules().get(GameRules.TNT_EXPLODES)
                || !level.hasNeighborSignal(pos)) {
            return;
        }
        prime(server, pos, PrimedNuke.FUSE);
        // Redstone doesn't tell who set it off, so it counts for everybody close by
        server.players().stream()
                .filter(player -> player.blockPosition().closerThan(pos, WITNESS_RANGE))
                .forEach(Milestone.NUKE_IGNITED::reachedBy);
    }

    /** Turns the block into the ignited nuke, which goes off after the fuse. */
    public static void prime(ServerLevel level, BlockPos pos, int fuse) {
        PrimedNuke nuke = new PrimedNuke(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        nuke.setFuse(fuse);
        level.removeBlock(pos, false);
        level.addFreshEntity(nuke);
        level.playSound(null, nuke.getX(), nuke.getY(), nuke.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 0.6F);
        level.gameEvent(null, GameEvent.PRIME_FUSE, pos);
    }
}
