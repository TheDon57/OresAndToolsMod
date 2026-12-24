package de.thedon.oresandtools.item.custom;

import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.block.ModBlocks;
import de.thedon.oresandtools.block.custom.EnderiteChestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.Stream;

public class ChestUpgradeItem extends Item {
    private static final Block UPGRADE_TARGET = ModBlocks.ENDERITE_CHEST.get();
    private static final List<Block> UPGRADABLES = Stream.concat(
            Stream.of(Blocks.CHEST),
            Blocks.COPPER_CHEST.asList().stream()
    ).toList();

    // Saved on a chest whose other half was upgraded
    private static final String FORMER_TYPE_KEY = OresAndToolsMod.MOD_ID + ":former_chest_type";

    public ChestUpgradeItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);

        if (level.isClientSide()) {
            return InteractionResult.PASS;
        }

        // Only the clicked chest is upgraded, so a double chest needs two upgrades
        if (state.getBlock() instanceof ChestBlock baseChestBlock && UPGRADABLES.contains(baseChestBlock)) {
            upgradeChest(level, pos, state);
            context.getItemInHand().shrink(1);
        }

        return InteractionResult.SUCCESS;
    }

    protected static void upgradeChest(Level level, BlockPos pos, BlockState currentState) {
        if (!(level.getBlockEntity(pos) instanceof ChestBlockEntity oldChest)) {
            return;
        }

        ChestType type = currentState.getValue(ChestBlock.TYPE);
        BlockState upgradedState = UPGRADE_TARGET.defaultBlockState()
                .setValue(EnderiteChestBlock.FACING, currentState.getValue(EnderiteChestBlock.FACING))
                .setValue(EnderiteChestBlock.WATERLOGGED, currentState.getValue(EnderiteChestBlock.WATERLOGGED));

        if (type != ChestType.SINGLE) {
            // First half of a double chest: the other half remembers its side, so the two can be joined again
            BlockEntity otherHalf = level.getBlockEntity(ChestBlock.getConnectedBlockPos(pos, currentState));
            if (otherHalf != null) {
                otherHalf.getPersistentData().putString(FORMER_TYPE_KEY, type.getOpposite().getSerializedName());
                otherHalf.setChanged();
            }
        } else if (isUpgradedHalf(level, pos, currentState, ChestType.LEFT, oldChest)) {
            // Setting one half to left or right also connects the other one
            upgradedState = upgradedState.setValue(EnderiteChestBlock.TYPE, ChestType.LEFT);
        } else if (isUpgradedHalf(level, pos, currentState, ChestType.RIGHT, oldChest)) {
            upgradedState = upgradedState.setValue(EnderiteChestBlock.TYPE, ChestType.RIGHT);
        }

        // Generates the loot of a chest which was never opened, so it doesn't drop when the chest gets replaced
        oldChest.unpackLootTable(null);
        // Contains the items, the custom name and the lock
        DataComponentMap components = oldChest.collectComponents();
        oldChest.clearContent();

        level.setBlockAndUpdate(pos, upgradedState);

        // The enderite chest is bigger than the other chests, so all items fit
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity newChest) {
            newChest.applyComponents(components, DataComponentPatch.EMPTY);
            newChest.setChanged();
        }
    }

    /** Whether this was the given half of a double chest, and the other half is an enderite chest by now. */
    private static boolean isUpgradedHalf(Level level, BlockPos pos, BlockState state, ChestType side, BlockEntity chest) {
        if (!chest.getPersistentData().getStringOr(FORMER_TYPE_KEY, "").equals(side.getSerializedName())) {
            return false;
        }

        BlockState other = level.getBlockState(ChestBlock.getConnectedBlockPos(pos, state.setValue(ChestBlock.TYPE, side)));
        return other.is(UPGRADE_TARGET)
                && other.getValue(EnderiteChestBlock.TYPE) == ChestType.SINGLE
                && other.getValue(EnderiteChestBlock.FACING) == state.getValue(ChestBlock.FACING);
    }
}
