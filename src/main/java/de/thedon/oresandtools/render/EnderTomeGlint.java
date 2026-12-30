package de.thedon.oresandtools.render;

import de.thedon.oresandtools.attachment.ModAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Client only: whether the player at this computer has something in their Ender Tomes. */
public final class EnderTomeGlint {
    private EnderTomeGlint() {
    }

    public static boolean shows() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.getData(ModAttachments.ENDER_EXPERIENCE) > 0;
    }
}
