package de.thedon.oresandtools.item.inventory;

import de.thedon.oresandtools.item.ModItems;
import de.thedon.oresandtools.item.custom.EnderBucketItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.event.RegisterCauldronInteractionEvent;

/** What the Ender Buckets do in cauldrons and dispensers, as vanilla's buckets do. */
public final class EnderBucketBehaviors {
    private EnderBucketBehaviors() {
    }

    public static void registerCauldronInteractions(RegisterCauldronInteractionEvent.Interaction event) {
        // Filled ones only fill cauldrons. Sneaking skips this, and the item itself empties them
        event.registerToAll(ModItems.ENDER_WATER_BUCKET.get(), (state, level, pos, player, hand, stack) ->
                fillCauldron(level, pos, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3),
                        SoundEvents.BUCKET_EMPTY));
        event.registerToAll(ModItems.ENDER_LAVA_BUCKET.get(), (state, level, pos, player, hand, stack) -> {
            // Like vanilla, no lava under water
            if (level.getFluidState(pos.above()).getType().isSame(Fluids.WATER)) {
                return InteractionResult.CONSUME;
            }
            return fillCauldron(level, pos, Blocks.LAVA_CAULDRON.defaultBlockState(), SoundEvents.BUCKET_EMPTY_LAVA);
        });

        // An empty Ender Bucket takes its first filling from a full cauldron too
        Item empty = ModItems.ENDER_BUCKET.get();
        event.register(Identifier.withDefaultNamespace("water"), empty, (state, level, pos, player, hand, stack) ->
                state.getValue(LayeredCauldronBlock.LEVEL) != 3 ? InteractionResult.TRY_WITH_EMPTY_HAND
                        : CauldronInteractions.fillBucket(state, level, pos, player, hand, stack,
                        stack.transmuteCopy(ModItems.ENDER_WATER_BUCKET.get()), s -> true, SoundEvents.BUCKET_FILL));
        event.register(Identifier.withDefaultNamespace("lava"), empty, (state, level, pos, player, hand, stack) ->
                CauldronInteractions.fillBucket(state, level, pos, player, hand, stack,
                        stack.transmuteCopy(ModItems.ENDER_LAVA_BUCKET.get()), s -> true, SoundEvents.BUCKET_FILL_LAVA));
    }

    private static InteractionResult fillCauldron(Level level, BlockPos pos, BlockState filled, SoundEvent sound) {
        if (!level.isClientSide()) {
            level.setBlockAndUpdate(pos, filled);
            level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        }
        return InteractionResult.SUCCESS;
    }

    /** Call during common setup. */
    public static void registerDispenserBehaviors() {
        DefaultDispenseItemBehavior filled = new DefaultDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack) {
                Level level = source.level();
                BlockPos target = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                EnderBucketItem bucket = (EnderBucketItem) stack.getItem();

                FluidState fluid = level.getFluidState(target);
                if (fluid.isSource() && fluid.getType() == bucket.getContent() && pickUp(level, target)) {
                    return stack;
                }
                return bucket.emptyContents(null, level, target, null, stack) ? stack : super.execute(source, stack);
            }
        };
        DispenserBlock.registerBehavior(ModItems.ENDER_WATER_BUCKET.get(), filled);
        DispenserBlock.registerBehavior(ModItems.ENDER_LAVA_BUCKET.get(), filled);

        DispenserBlock.registerBehavior(ModItems.ENDER_BUCKET.get(), new DefaultDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack) {
                Level level = source.level();
                BlockPos target = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                FluidState fluid = level.getFluidState(target);
                Item result = fluid.isSource() ? EnderBucketItem.filledWith(fluid.getType()) : null;
                if (result != null && pickUp(level, target)) {
                    return consumeWithRemainder(source, stack, stack.transmuteCopy(result));
                }
                return super.execute(source, stack);
            }
        });
    }

    private static boolean pickUp(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof BucketPickup pickup) || pickup.pickupBlock(null, level, pos, state).isEmpty()) {
            return false;
        }
        level.gameEvent(null, GameEvent.FLUID_PICKUP, pos);
        return true;
    }
}
