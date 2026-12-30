package de.thedon.oresandtools.item.custom;

import de.thedon.oresandtools.entity.ShardArrow;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class ModArrowItem extends ArrowItem {
    private final Supplier<EntityType<ShardArrow>> arrow;

    public ModArrowItem(Supplier<EntityType<ShardArrow>> arrow, Properties properties) {
        super(properties);
        this.arrow = arrow;
    }

    @Override
    public @NotNull AbstractArrow createArrow(@NotNull Level level, ItemStack ammo, @NotNull LivingEntity owner, @Nullable ItemStack firedFromWeapon) {
        return new ShardArrow(arrow.get(), owner, level, ammo.copyWithCount(1), firedFromWeapon);
    }

    // Shot by a dispenser
    @Override
    public @NotNull Projectile asProjectile(@NotNull Level level, Position position, ItemStack stack, @NotNull Direction direction) {
        ShardArrow projectile = new ShardArrow(arrow.get(), position.x(), position.y(), position.z(), level, stack.copyWithCount(1));
        projectile.pickup = AbstractArrow.Pickup.ALLOWED;
        return projectile;
    }
}
