package de.thedon.oresandtools.entity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** An arrow with a head made of one of the shards. What it does depends on its entity type. */
public class ShardArrow extends AbstractArrow {
    /* Vanilla's arrows have 2. At full draw this makes 9 damage instead of 6, as much as Power I */
    private static final double DIAMOND_BASE_DAMAGE = 3.0;
    /* Counted like levels of Punch, on top of the bow's own */
    private static final double OBSIDIAN_KNOCKBACK = 2.0;

    public ShardArrow(EntityType<ShardArrow> type, Level level) {
        super(type, level);
    }

    public ShardArrow(EntityType<ShardArrow> type, LivingEntity owner, Level level, ItemStack pickup, @Nullable ItemStack firedFromWeapon) {
        super(type, owner, level, pickup, firedFromWeapon);
        applyHead();
    }

    public ShardArrow(EntityType<ShardArrow> type, double x, double y, double z, Level level, ItemStack pickup) {
        super(type, x, y, z, level, pickup, null);
        applyHead();
    }

    private void applyHead() {
        if (getType() == ModEntities.DIAMOND_ARROW.get()) {
            setBaseDamage(DIAMOND_BASE_DAMAGE);
        }
    }

    @Override
    protected void doKnockback(@NotNull LivingEntity mob, @NotNull DamageSource damageSource) {
        super.doKnockback(mob, damageSource);
        if (getType() != ModEntities.OBSIDIAN_ARROW.get()) {
            return;
        }
        double resistance = Math.max(0.0, 1.0 - mob.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        Vec3 push = getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize().scale(OBSIDIAN_KNOCKBACK * 0.6 * resistance);
        if (push.lengthSqr() > 0.0) {
            mob.push(push.x, 0.1, push.z);
        }
    }

    @Override
    protected @NotNull ItemStack getDefaultPickupItem() {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(EntityType.getKey(getType())));
    }
}
