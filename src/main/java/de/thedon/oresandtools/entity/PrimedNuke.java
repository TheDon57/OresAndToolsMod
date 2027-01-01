package de.thedon.oresandtools.entity;

import de.thedon.oresandtools.nuke.NukeDetonation;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoveSimulationType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;

/** An ignited nuke. It falls like primed TNT, but gives far more time to get away and warns with a beep. */
public class PrimedNuke extends Entity {
    public static final int FUSE = 200;
    // The beeps come faster towards the end
    private static final int LAST_SECONDS = 60;
    private static final EntityDataAccessor<Integer> DATA_FUSE =
            SynchedEntityData.defineId(PrimedNuke.class, EntityDataSerializers.INT);

    public PrimedNuke(EntityType<? extends PrimedNuke> type, Level level) {
        super(type, level);
        blocksBuilding = true;
    }

    public PrimedNuke(Level level, double x, double y, double z) {
        this(ModEntities.PRIMED_NUKE.get(), level);
        setPos(x, y, z);
        setDeltaMovement(0, 0.2, 0);
        xo = x;
        yo = y;
        zo = z;
    }

    public int getFuse() {
        return entityData.get(DATA_FUSE);
    }

    public void setFuse(int fuse) {
        entityData.set(DATA_FUSE, fuse);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder data) {
        data.define(DATA_FUSE, FUSE);
    }

    @Override
    public void tick() {
        handlePortal();
        applyGravity();
        move(MoverType.SELF, getDeltaMovement());
        applyEffectsFromBlocks();
        setDeltaMovement(getDeltaMovement().scale(getAirDrag()));
        if (onGround()) {
            setDeltaMovement(getDeltaMovement().multiply(0.7, -0.5, 0.7));
        }

        int fuse = getFuse() - 1;
        setFuse(fuse);
        if (fuse <= 0) {
            discard();
            if (level() instanceof ServerLevel level) {
                NukeDetonation.detonate(level, this);
            }
            return;
        }
        updateFluidInteraction();
        if (level().isClientSide()) {
            level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 1.1, getZ(), 0, 0, 0);
        } else if (fuse % (fuse <= LAST_SECONDS ? 5 : 20) == 0) {
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS,
                    3.0F, fuse <= LAST_SECONDS ? 1.6F : 1.0F);
        }
    }

    // Like primed TNT: the client moves it along, so it falls smoothly
    @Override
    public @NotNull MoveSimulationType getMoveSimulationType() {
        return MoveSimulationType.SERVER_AND_CLIENT;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }

    @Override
    protected @NotNull MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public final boolean hurtServer(@NotNull ServerLevel level, @NotNull DamageSource source, float damage) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(@NotNull ValueOutput output) {
        output.putInt("fuse", getFuse());
    }

    @Override
    protected void readAdditionalSaveData(@NotNull ValueInput input) {
        setFuse(input.getIntOr("fuse", FUSE));
    }
}
