package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.Item;
import de.thedon.oresandtools.item.ModDataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** A book which holds experience. It is opened by putting it on a lectern. */
public class TomeItem extends Item {

    public TomeItem(Properties properties) {
        super(properties);
    }

    /** The points the player finds in this tome. */
    public long getStored(Player player, ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.STORED_EXPERIENCE.get(), 0L);
    }

    public void setStored(ServerPlayer player, ItemStack stack, long points) {
        if (points > 0) {
            stack.set(ModDataComponents.STORED_EXPERIENCE.get(), points);
        } else {
            // An empty tome is like a new one, so it has no glint and can be used for crafting again
            stack.remove(ModDataComponents.STORED_EXPERIENCE.get());
        }
    }

    /* Empty tomes stack like books, one with experience in it stays on its own */
    @Override
    public int getMaxStackSize(@NotNull ItemStack stack) {
        return stack.has(ModDataComponents.STORED_EXPERIENCE.get()) ? 1 : super.getMaxStackSize(stack);
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        return stack.has(ModDataComponents.STORED_EXPERIENCE.get());
    }
}
