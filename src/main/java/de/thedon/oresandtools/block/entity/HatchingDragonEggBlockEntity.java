package de.thedon.oresandtools.block.entity;

import de.thedon.oresandtools.Config;
import de.thedon.oresandtools.block.custom.HatchingDragonEggBlock;
import de.thedon.oresandtools.entity.ModEntities;
import de.thedon.oresandtools.entity.DragonPet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** How far the egg is, and who it will belong to. */
public class HatchingDragonEggBlockEntity extends BlockEntity {
    private @Nullable UUID owner;
    private int progress;

    public HatchingDragonEggBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HATCHING_DRAGON_EGG.get(), pos, state);
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, HatchingDragonEggBlockEntity egg) {
        // Without an owner it was put there by a command, and stays an egg
        if (egg.owner == null) return;

        egg.progress++;
        egg.setChanged();
        if (egg.progress >= Config.dragonPetHatchTime) {
            egg.hatch((ServerLevel) level, pos, state);
            return;
        }

        // The cracks show after each third of the time
        int cracks = egg.progress * 3 / Config.dragonPetHatchTime;
        if (cracks > state.getValue(HatchingDragonEggBlock.HATCH)) {
            level.setBlock(pos, state.setValue(HatchingDragonEggBlock.HATCH, cracks), Block.UPDATE_CLIENTS);
            level.playSound(null, pos, SoundEvents.SNIFFER_EGG_CRACK, SoundSource.BLOCKS, 0.7F, 0.8F);
        }
    }

    private void hatch(ServerLevel level, BlockPos pos, BlockState state) {
        DragonPet dragon = ModEntities.DRAGON_PET.get().create(level, EntitySpawnReason.BREEDING);
        if (dragon == null || owner == null) return;

        level.playSound(null, pos, SoundEvents.SNIFFER_EGG_HATCH, SoundSource.BLOCKS, 0.7F, 0.8F);
        // Removes the egg with the particles of breaking it
        level.destroyBlock(pos, false);
        dragon.setBaby(true);
        dragon.setHealth(dragon.getMaxHealth());
        dragon.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.getRandom().nextFloat() * 360, 0);
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(owner);
        if (player != null) {
            dragon.tame(player);
        } else {
            dragon.setTame(true, true);
            dragon.setOwnerReference(EntityReference.of(owner));
        }
        level.addFreshEntity(dragon);
    }

    @Override
    protected void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        output.storeNullable("Owner", UUIDUtil.CODEC, owner);
        output.putInt("Progress", progress);
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        owner = input.read("Owner", UUIDUtil.CODEC).orElse(null);
        progress = input.getIntOr("Progress", 0);
    }
}
