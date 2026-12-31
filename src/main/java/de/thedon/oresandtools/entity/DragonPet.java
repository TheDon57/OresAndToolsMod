package de.thedon.oresandtools.entity;

import de.thedon.oresandtools.Config;
import de.thedon.oresandtools.item.ModDataComponents;
import de.thedon.oresandtools.item.ModItems;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.EntityEvent;
import net.neoforged.neoforge.event.EventHooks;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The dragon pet. It hatches from a Dragon Egg as a hatchling and grows up like a vanilla baby animal, fed with chorus
 * fruit to speed it up. It never gets as big as an Ender Dragon, and when it dies it turns back into its egg.
 */
public class DragonPet extends TamableAnimal {
    // The grown one has the dimensions of the entity type
    private static final EntityDimensions HATCHLING_DIMENSIONS = EntityDimensions.scalable(0.8F, 0.9F).withEyeHeight(0.7F);
    private static final double HATCHLING_HEALTH = 20;
    private static final double GROWN_HEALTH = 40;
    // Twice as far as vanilla's pets, which makes it rare to see it teleport
    private static final double TELEPORT_DISTANCE = 24;
    // A mob in the air hardly gets any faster. With this it keeps up with a sprinting player
    private static final float FLIGHT_ACCELERATION = 0.12F;
    // Where the lead is tied to: the chest of the hatchling and the bottom of the grown one's neck
    private static final Vec3 HATCHLING_LEASH_OFFSET = new Vec3(0, 0.3, 0.1);
    private static final Vec3 GROWN_LEASH_OFFSET = new Vec3(0, 0.72, 0.4);

    public DragonPet(EntityType<? extends DragonPet> type, Level level) {
        super(type, level);
        moveControl = new FlyingMoveControl<>(this, 10, false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, GROWN_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FLYING_SPEED, 0.5)
                // How far it can find a way, which has to reach beyond the distance for teleporting
                .add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(2, new FollowOwnerGoal(this, 1.0, 5, 2));
        goalSelector.addGoal(3, new WaterAvoidingRandomFlyingGoal(this, 0.5) {
            // It can be told to sit in mid-air, where the goal for sitting only takes over once it has landed
            @Override
            public boolean canUse() {
                return !isOrderedToSit() && super.canUse();
            }
        });
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    @Override
    protected @NotNull PathNavigation createNavigation(@NotNull Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        return navigation;
    }

    // Like the parrot it teleports after its owner without minding what it lands on
    @Override
    protected boolean canFlyToOwner() {
        return true;
    }

    @Override
    public boolean shouldTryTeleportToOwner() {
        LivingEntity owner = getOwner();
        return owner != null && distanceToSqr(owner) >= TELEPORT_DISTANCE * TELEPORT_DISTANCE;
    }

    @Override
    protected float getFlyingSpeed() {
        return isNoGravity() ? getSpeed() * FLIGHT_ACCELERATION : super.getFlyingSpeed();
    }

    // Like the parrot it slows down as much up and down as sideways, or it would overshoot
    @Override
    protected boolean omnidirectionalAirMover() {
        return true;
    }

    @Override
    public @NotNull Vec3 getLeashOffset() {
        return isBaby() ? HATCHLING_LEASH_OFFSET : GROWN_LEASH_OFFSET;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // Its wings slow down a fall. Not while it flies, or it could hardly get down to a low opening
        Vec3 movement = getDeltaMovement();
        if (!onGround() && !isNoGravity() && movement.y < 0) {
            setDeltaMovement(movement.multiply(1, 0.6, 1));
        }
    }

    @Override
    protected void checkFallDamage(double ya, boolean onGround, @NotNull BlockState state, @NotNull BlockPos pos) {
    }

    @Override
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // Only those from a spawn egg or a command are wild, hatched ones belong to somebody
        if (!isTame() && stack.is(Items.CHORUS_FRUIT)) {
            usePlayerItem(player, hand, stack);
            if (!level().isClientSide() && !EventHooks.onAnimalTame(this, player)) {
                tame(player);
                level().broadcastEntityEvent(this, EntityEvent.TAMING_SUCCEEDED);
            }
            return InteractionResult.SUCCESS;
        }

        if (!isTame() || !isOwnedBy(player)) {
            return super.mobInteract(player, hand);
        }

        if (stack.is(Items.CHORUS_FRUIT) && (getHealth() < getMaxHealth() || canAgeUp())) {
            boolean growing = canAgeUp();
            feed(player, hand, stack, 1.0F, 4.0F);
            if (growing && !level().isClientSide()) {
                ageUp(getSpeedUpSecondsWhenFeeding(-getAge()), true);
            }
            return InteractionResult.SUCCESS;
        }

        InteractionResult result = super.mobInteract(player, hand);
        if (!result.consumesAction()) {
            setOrderedToSit(!isOrderedToSit());
            jumping = false;
            navigation.stop();
            return InteractionResult.SUCCESS.withoutItem();
        }
        return result;
    }

    // It hatches from an egg, it isn't bred
    @Override
    public @Nullable AgeableMob getBreedOffspring(@NotNull ServerLevel level, @NotNull AgeableMob partner) {
        return null;
    }

    @Override
    public boolean isFood(@NotNull ItemStack stack) {
        return false;
    }

    @Override
    protected int getBabyStartAge() {
        return -Config.dragonPetGrowthTime;
    }

    @Override
    protected void ageBoundaryReached() {
        super.ageBoundaryReached();
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(isBaby() ? HATCHLING_HEALTH : GROWN_HEALTH);
        setHealth(isBaby() ? Math.min(getHealth(), getMaxHealth()) : getMaxHealth());
    }

    // The two stages have their own models and dimensions, nothing must scale them on top of that
    @Override
    public float getAgeScale() {
        return 1;
    }

    @Override
    protected @NotNull EntityDimensions getDefaultDimensions(@NotNull Pose pose) {
        return isBaby() ? HATCHLING_DIMENSIONS : super.getDefaultDimensions(pose);
    }

    // The spawn egg of the hatchling is marked as such
    @Override
    protected void applyImplicitComponents(@NotNull DataComponentGetter components) {
        super.applyImplicitComponents(components);
        if (components.get(ModDataComponents.HATCHLING.get()) != null) {
            setBaby(true);
        }
    }

    // What the pick block key gives
    @Override
    public @Nullable ItemStack getPickResult() {
        return new ItemStack(isBaby() ? ModItems.DRAGON_PET_HATCHLING_SPAWN_EGG.get() : ModItems.DRAGON_PET_SPAWN_EGG.get());
    }

    @Override
    protected @NotNull Component getTypeName() {
        return isBaby() ? Component.translatable(getType().getDescriptionId() + ".hatchling") : super.getTypeName();
    }

    @Override
    public void die(@NotNull DamageSource source) {
        boolean wasDead = dead;
        super.die(source);
        // Only a pet leaves its egg behind, or summoned ones would multiply the eggs
        if (!wasDead && dead && isTame() && level() instanceof ServerLevel level) {
            dropEgg(level);
        }
    }

    private void dropEgg(ServerLevel level) {
        Vec3 pos = position();
        // Out of the void it goes back to its owner
        if (pos.y < level.getMinY() && getOwner() instanceof ServerPlayer owner) {
            level = owner.level();
            pos = owner.position();
        }
        ItemEntity egg = new ItemEntity(level, pos.x, pos.y + 0.2, pos.z, new ItemStack(Items.DRAGON_EGG), 0, 0.2, 0);
        // Neither fire, explosions nor time may take it
        egg.setPermanentlyInvulnerable(true);
        egg.setUnlimitedLifetime();
        egg.setDefaultPickUpDelay();
        level.addFreshEntity(egg);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_AMBIENT;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(@NotNull DamageSource source) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 300;
    }

    // A small one: quiet and high-pitched
    @Override
    protected float getSoundVolume() {
        return 0.25F;
    }

    @Override
    public float getVoicePitch() {
        return (isBaby() ? 1.9F : 1.5F) + (random.nextFloat() - random.nextFloat()) * 0.2F;
    }
}
