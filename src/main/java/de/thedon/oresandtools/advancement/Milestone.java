package de.thedon.oresandtools.advancement;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/** What only the mod itself can notice, for its advancements. */
public enum Milestone implements StringRepresentable {
    NUKE_IGNITED,
    DRAGON_HATCHED,
    DRAGON_GROWN,
    DRAGON_BREATH,
    DRAGON_ARMORED,
    DRAGON_LAID_EGG,
    TOME_STORED,
    ENDER_TOME_STORED,
    ALL_SHELVES_USED,
    ENCHANTMENT_DISCOVERED,
    ALL_ENCHANTMENTS_DISCOVERED,
    ENCHANTMENT_REMOVED,
    CURSE_REMOVED;

    /** Tells the advancements of the player. Does nothing on the client. */
    public void reachedBy(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            ModTriggers.MILESTONE.get().trigger(serverPlayer, this);
        }
    }

    @Override
    public @NotNull String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
