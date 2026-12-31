package de.thedon.oresandtools.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** As hot as a magma block: it burns whatever stands on it unless sneaking, and mobs walk around it. */
public class MoltenBlock extends Block {
    public MoltenBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void stepOn(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull Entity entity) {
        if (!entity.isSteppingCarefully() && entity instanceof LivingEntity) {
            entity.hurt(level.damageSources().hotFloor(), 1.0F);
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public @Nullable PathType getBlockPathType(@NotNull BlockState state, @NotNull BlockGetter level,
                                               @NotNull BlockPos pos, @Nullable Mob mob) {
        return PathType.FIRE;
    }

    @Override
    public @Nullable PathType getAdjacentBlockPathType(@NotNull BlockState state, @NotNull BlockGetter level,
                                                       @NotNull BlockPos pos, @Nullable Mob mob,
                                                       @NotNull PathType originalType) {
        return PathType.FIRE_IN_NEIGHBOR;
    }
}
