package de.thedon.oresandtools.block.custom;

import de.thedon.oresandtools.effect.RadiationEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

/** Irradiates whatever stands on it. Like on a magma block, sneaking protects. */
public class UraniumBlock extends Block {
    public UraniumBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void stepOn(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull Entity entity) {
        if (!level.isClientSide() && !entity.isSteppingCarefully() && entity instanceof LivingEntity living) {
            RadiationEffect.irradiate(living);
        }
        super.stepOn(level, pos, state, entity);
    }
}
