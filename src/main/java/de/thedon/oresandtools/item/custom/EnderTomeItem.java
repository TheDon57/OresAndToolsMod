package de.thedon.oresandtools.item.custom;

import de.thedon.oresandtools.attachment.ModAttachments;
import de.thedon.oresandtools.render.EnderTomeGlint;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.NotNull;

/** Like an Ender Chest: the book holds nothing itself, everybody finds their own experience in it. */
public class EnderTomeItem extends TomeItem {

    public EnderTomeItem(Properties properties) {
        super(properties);
    }

    @Override
    public long getStored(Player player, ItemStack stack) {
        return player.getData(ModAttachments.ENDER_EXPERIENCE);
    }

    @Override
    public void setStored(ServerPlayer player, ItemStack stack, long points) {
        player.setData(ModAttachments.ENDER_EXPERIENCE, points);
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        // What is stored depends on who is looking, which only the client knows here
        return FMLEnvironment.getDist().isClient() && EnderTomeGlint.shows();
    }
}
