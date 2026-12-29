package de.thedon.oresandtools.render;

import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.gui.GuiLayer;

/**
 * Vanilla's armor bar with diamond colored icons on top of it for the points that no longer fit: every point
 * above 20 recolours the bar from the left.
 */
public class ArmorOverlayLayer implements GuiLayer {
    private static final Identifier FULL_SPRITE = Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "hud/armor_diamond_full");
    private static final Identifier HALF_SPRITE = Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "hud/armor_diamond_half");
    private static final int VANILLA_BAR_POINTS = 20;

    private final GuiLayer armorBar;

    public ArmorOverlayLayer(GuiLayer armorBar) {
        this.armorBar = armorBar;
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Hud hud = minecraft.gui.hud;
        // The bar moves this on, so remember where it is drawn
        int height = hud.leftHeight;
        armorBar.render(graphics, deltaTracker);

        // The wrapped layer checks this for itself only
        if (hud.isHidden() || !minecraft.gameMode.canHurtPlayer() || !(minecraft.getCameraEntity() instanceof Player player)) {
            return;
        }
        int points = Math.min(player.getArmorValue() - VANILLA_BAR_POINTS, VANILLA_BAR_POINTS);
        int left = graphics.guiWidth() / 2 - 91;
        int top = graphics.guiHeight() - height;
        for (int i = 0; i * 2 < points; i++) {
            Identifier sprite = i * 2 + 1 < points ? FULL_SPRITE : HALF_SPRITE;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, left + i * 8, top, 9, 9);
        }
    }
}
