package de.thedon.oresandtools.block.custom;

import de.thedon.oresandtools.block.ModBlocks;
import de.thedon.oresandtools.block.entity.AdvancedEnchantingTableBlockEntity;
import de.thedon.oresandtools.enchanting.AdvancedEnchanting;
import de.thedon.oresandtools.screen.custom.AdvancedEnchantingMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** An enchanting table on which the enchantment is chosen. Ender Bookshelves widen the choice. */
public class AdvancedEnchantingTableBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Block.column(16.0, 0.0, 12.0);

    public AdvancedEnchantingTableBlock(Properties properties) {
        super(properties);
    }

    /* The places and the free space in between are those of vanilla's bookshelves */
    private static boolean isShelf(Level level, BlockPos pos, BlockPos offset) {
        return level.getBlockState(pos.offset(offset)).is(ModBlocks.ENDER_BOOKSHELF)
                && level.getBlockState(pos.offset(offset.getX() / 2, offset.getY(), offset.getZ() / 2))
                .is(BlockTags.ENCHANTMENT_POWER_TRANSMITTER);
    }

    public static int countShelves(Level level, BlockPos pos) {
        int shelves = (int) EnchantingTableBlock.BOOKSHELF_OFFSETS.stream()
                .filter(offset -> isShelf(level, pos, offset))
                .count();
        return Math.min(shelves, AdvancedEnchanting.MAX_SHELVES);
    }

    @Override
    protected boolean useShapeForLightOcclusion(@NotNull BlockState state) {
        return true;
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos,
                                           @NotNull CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void animateTick(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                            @NotNull RandomSource random) {
        super.animateTick(state, level, pos, random);
        for (BlockPos offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
            if (random.nextInt(16) == 0 && isShelf(level, pos, offset)) {
                level.addParticle(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 2.0, pos.getZ() + 0.5,
                        offset.getX() + random.nextFloat() - 0.5, offset.getY() - random.nextFloat() - 1.0F,
                        offset.getZ() + random.nextFloat() - 0.5);
            }
        }
    }

    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new AdvancedEnchantingTableBlockEntity(pos, state);
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(@NotNull BlockState state, @NotNull Level level,
                                                        @NotNull BlockPos pos, @NotNull Player player,
                                                        @NotNull BlockHitResult hit) {
        if (!level.isClientSide()) {
            player.openMenu(state.getMenuProvider(level, pos));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected @Nullable MenuProvider getMenuProvider(@NotNull BlockState state, @NotNull Level level,
                                                     @NotNull BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof AdvancedEnchantingTableBlockEntity table) {
            return new SimpleMenuProvider((id, inventory, player) ->
                    new AdvancedEnchantingMenu(id, inventory, ContainerLevelAccess.create(level, pos)),
                    table.getDisplayName());
        }
        return null;
    }

    @Override
    protected boolean isPathfindable(@NotNull BlockState state, @NotNull PathComputationType type) {
        return false;
    }
}
