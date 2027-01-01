package de.thedon.oresandtools.item.custom;

import de.thedon.oresandtools.item.ModItems;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

/**
 * A bucket which is filled once with water or lava and then keeps it, pouring as often as you like. Sneaking, it takes
 * sources away without changing what it holds, or, used on a block, pours a last time and is empty again.
 */
public class EnderBucketItem extends BucketItem {
    public EnderBucketItem(Fluid content, Item.Properties properties) {
        super(content, properties);
    }

    /** The filled bucket for the fluid, or null if the bucket can't hold it. */
    public static @Nullable Item filledWith(Fluid fluid) {
        if (fluid == Fluids.WATER) {
            return ModItems.ENDER_WATER_BUCKET.get();
        }
        return fluid == Fluids.LAVA ? ModItems.ENDER_LAVA_BUCKET.get() : null;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            InteractionResult taken = takeAway(level, player, stack);
            if (taken != null) {
                return taken;
            }
        }
        if (this.content == Fluids.EMPTY) {
            return player.isShiftKeyDown() ? InteractionResult.PASS : fill(level, player, stack);
        }
        return pour(level, player, stack);
    }

    /* The first filling, which decides what the bucket holds */
    private InteractionResult fill(Level level, Player player, ItemStack stack) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }

        BlockPos pos = hit.getBlockPos();
        FluidState fluid = level.getFluidState(pos);
        Item filled = fluid.isSource() ? filledWith(fluid.getType()) : null;
        if (filled == null || !mayUse(level, player, pos, hit.getDirection(), stack) || !pickUp(level, player, pos)) {
            return InteractionResult.FAIL;
        }
        return InteractionResult.SUCCESS.heldItemTransformedTo(
                ItemUtils.createFilledResult(stack, player, stack.transmuteCopy(filled)));
    }

    /*
     * Sneaking: removes a source of water or lava, or empties a full cauldron. Returns null if the player looks at a
     * block instead, so that a filled bucket can pour there.
     */
    private @Nullable InteractionResult takeAway(Level level, Player player, ItemStack stack) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = hit.getBlockPos();
            FluidState fluid = level.getFluidState(pos);
            if (fluid.isSource()) {
                boolean taken = filledWith(fluid.getType()) != null
                        && mayUse(level, player, pos, hit.getDirection(), stack) && pickUp(level, player, pos);
                return taken ? InteractionResult.SUCCESS : InteractionResult.FAIL;
            }
            if (isFullCauldron(level.getBlockState(pos))) {
                if (!mayUse(level, player, pos, hit.getDirection(), stack)) {
                    return InteractionResult.FAIL;
                }
                emptyCauldron(level, player, pos);
                return InteractionResult.SUCCESS;
            }
        }

        // Flowing fluid looks much like a source. Missing the source mustn't pour the bucket out
        BlockHitResult flowing = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        boolean atFluid = flowing.getType() == HitResult.Type.BLOCK
                && !level.getFluidState(flowing.getBlockPos()).isEmpty();
        return atFluid ? InteractionResult.FAIL : null;
    }

    /* Like vanilla's filled buckets, but the fluid stays in the bucket unless the player sneaks */
    private InteractionResult pour(Level level, Player player, ItemStack stack) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        // Lava doesn't flow up into a pool, so it can be poured on top of a source
        if (this.content == Fluids.LAVA) {
            BlockHitResult surface = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
            if (surface.getType() == HitResult.Type.BLOCK
                    && level.getFluidState(surface.getBlockPos()).getType() == Fluids.LAVA) {
                hit = surface;
            }
        }
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }

        BlockPos pos = hit.getBlockPos();
        BlockPos beside = pos.relative(hit.getDirection());
        if (!mayUse(level, player, pos, hit.getDirection(), stack)) {
            return InteractionResult.FAIL;
        }
        BlockPos target = canBlockContainFluid(player, level, pos, level.getBlockState(pos)) ? pos : beside;
        if (!emptyContents(player, level, target, hit, stack)) {
            return InteractionResult.FAIL;
        }

        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, target, stack);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.isShiftKeyDown() || player.hasInfiniteMaterials()) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.SUCCESS.heldItemTransformedTo(stack.transmuteCopy(ModItems.ENDER_BUCKET.get()));
    }

    private static boolean isFullCauldron(BlockState state) {
        return state.is(Blocks.LAVA_CAULDRON)
                || state.is(Blocks.WATER_CAULDRON) && state.getValue(LayeredCauldronBlock.LEVEL) == 3;
    }

    private void emptyCauldron(Level level, Player player, BlockPos pos) {
        SoundEvent sound = level.getBlockState(pos).is(Blocks.LAVA_CAULDRON)
                ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL;
        level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
        level.playSound(player, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
        player.awardStat(Stats.ITEM_USED.get(this));
    }

    private static boolean mayUse(Level level, Player player, BlockPos pos, Direction side, ItemStack stack) {
        return level.mayInteract(player, pos) && player.mayUseItemAt(pos.relative(side), side, stack);
    }

    /** Removes the source at the position, which also works on waterlogged blocks. */
    private boolean pickUp(Level level, Player player, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BucketPickup pickup) || pickup.pickupBlock(player, level, pos, state).isEmpty()) {
            return false;
        }

        pickup.getPickupSound(state).ifPresent(sound -> player.playSound(sound, 1.0F, 1.0F));
        level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
        player.awardStat(Stats.ITEM_USED.get(this));
        return true;
    }
}
