package de.thedon.oresandtools.block.custom;

import de.thedon.oresandtools.screen.custom.ModAnvilMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * An anvil which wears out more slowly than vanilla's. It is deliberately not in the anvil tag: vanilla only knows
 * how to damage its own anvils and would destroy this one instead.
 */
public class ModAnvilBlock extends AnvilBlock {
    private static final float VANILLA_WEAR_CHANCE = 0.12f;

    private final float wearChance;
    private final @Nullable Supplier<? extends Block> nextStage;

    /**
     * @param wearChance the chance to lose a stage when the anvil is used
     * @param nextStage  what the anvil turns into then, or null if it breaks
     */
    public ModAnvilBlock(float wearChance, @Nullable Supplier<? extends Block> nextStage, Properties properties) {
        super(properties);
        this.wearChance = wearChance;
        this.nextStage = nextStage;
    }

    public float wearChance() {
        return wearChance;
    }

    /** Moves the anvil on to its next stage, or breaks it after the last one. */
    public void wearDown(Level level, BlockPos pos, BlockState state) {
        if (nextStage == null) {
            level.removeBlock(pos, false);
            level.levelEvent(1029, pos, 0);
        } else {
            level.setBlock(pos, nextStage.get().defaultBlockState().setValue(FACING, state.getValue(FACING)), 2);
        }
    }

    @Override
    public void onLand(Level level, BlockPos pos, BlockState state, BlockState replacedBlock, FallingBlockEntity entity) {
        super.onLand(level, pos, state, replacedBlock, entity);

        // Vanilla's chance, which grows with the height from two blocks on, reduced like the wear from using it.
        // The start position is unknown if the world was reloaded during the fall.
        BlockPos start = entity.getStartPos();
        int height = start.getY() - pos.getY() - 1;
        if (height > 0 && !start.equals(BlockPos.ZERO)
                && level.getRandom().nextFloat() < (0.05f + height * 0.05f) * wearChance / VANILLA_WEAR_CHANCE) {
            wearDown(level, pos, state);
        }
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        MenuConstructor menu = (containerId, inventory, player) -> createMenu(containerId, inventory, ContainerLevelAccess.create(level, pos));
        return new SimpleMenuProvider(menu, Component.translatable("container.repair"));
    }

    protected ModAnvilMenu createMenu(int containerId, net.minecraft.world.entity.player.Inventory inventory, ContainerLevelAccess access) {
        return ModAnvilMenu.steel(containerId, inventory, access);
    }
}
