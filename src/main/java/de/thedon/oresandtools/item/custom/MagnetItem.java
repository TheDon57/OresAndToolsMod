package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.Item;
import de.thedon.oresandtools.Config;
import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.item.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Pulls nearby items to the player, but only while it is held. */
public class MagnetItem extends Item {
    private static final double PULL_SPEED = 0.35;

    public MagnetItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        boolean held = slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND;
        if (!held || stack.has(ModDataComponents.MAGNET_OFF.get()) || !(owner instanceof Player player)
                || player.isSpectator() || !player.isAlive()) {
            return;
        }

        double range = Config.magnetRange;
        Vec3 target = player.position().add(0, player.getBbHeight() / 2, 0);
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(range))) {
            Vec3 way = target.subtract(item.position());
            if (way.length() <= range && canPull(item, player)) {
                item.setDeltaMovement(way.normalize().scale(Math.min(PULL_SPEED, way.length())));
                item.needsSync = true;
            }
        }
    }

    private static boolean canPull(ItemEntity item, Player player) {
        // Items the player has thrown away stay where they are, or dropping something would be impossible
        if (item.hasPickUpDelay() || item.getOwner() == player) {
            return false;
        }
        // Meant for someone else, or marked by another mod as not to be moved
        if ((item.getTarget() != null && !item.getTarget().equals(player.getUUID()))
                || item.getPersistentData().getBooleanOr("PreventRemoteMovement", false)) {
            return false;
        }
        // Without room for it the item would only hover around the player
        Inventory inventory = player.getInventory();
        return inventory.getFreeSlot() != -1 || inventory.getSlotWithRemainingSpace(item.getItem()) != -1;
    }

    /* Only while sneaking: an item in the off hand also gets the right clicks which the main hand has no use for,
     * so it would get switched off by accident while mining */
    @Override
    public @NotNull InteractionResult use(Level level, Player player, @NotNull InteractionHand hand) {
        if (!player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            ItemStack stack = player.getItemInHand(hand);
            boolean switchOn = stack.has(ModDataComponents.MAGNET_OFF.get());
            if (switchOn) {
                stack.remove(ModDataComponents.MAGNET_OFF.get());
            } else {
                stack.set(ModDataComponents.MAGNET_OFF.get(), Unit.INSTANCE);
            }
            player.sendOverlayMessage(Component.translatable(
                    "message." + OresAndToolsMod.MOD_ID + (switchOn ? ".magnet_on" : ".magnet_off")));
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LEVER_CLICK,
                    SoundSource.PLAYERS, 0.4F, switchOn ? 0.8F : 0.5F);
        }
        return InteractionResult.SUCCESS;
    }
}
