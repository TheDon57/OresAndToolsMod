package de.thedon.oresandtools.screen.custom;

import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class EnderiteChestScreen extends AbstractContainerScreen<EnderiteChestMenu> {
    private static final Identifier CONTAINER_BACKGROUND_6x9 = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final Identifier CONTAINER_BACKGROUND_9x12 = Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "textures/gui/container/generic_108.png");

    private final Identifier background;
    private final int containerRows;

    public static EnderiteChestScreen screen6x9(EnderiteChestMenu menu, Inventory playerInventory, Component title) {
        return new EnderiteChestScreen(menu, playerInventory, title, CONTAINER_BACKGROUND_6x9);
    }

    public static EnderiteChestScreen screen9x12(EnderiteChestMenu menu, Inventory playerInventory, Component title) {
        return new EnderiteChestScreen(menu, playerInventory, title, CONTAINER_BACKGROUND_9x12);
    }

    public EnderiteChestScreen(EnderiteChestMenu menu, Inventory playerInventory, Component title, Identifier background) {
        super(menu, playerInventory, title,
                background == CONTAINER_BACKGROUND_6x9 ? DEFAULT_IMAGE_WIDTH : 230,
                (background == CONTAINER_BACKGROUND_6x9 ? 114 : 94) + menu.getRowCount() * 18);
        this.background = background;
        this.containerRows = menu.getRowCount();
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void extractLabels(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (this.background == CONTAINER_BACKGROUND_6x9) {
            super.extractLabels(graphics, mouseX, mouseY);
        }
    }

    @Override
    public void extractBackground(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        if (this.background == CONTAINER_BACKGROUND_6x9) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.background, i, j, 0, 0, this.imageWidth, this.containerRows * 18 + 17, 256, 256);
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.background, i, j + this.containerRows * 18 + 17, 0, 126, this.imageWidth, 96, 256, 256);
        } else {
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.background, i, j, 0, 0, this.imageWidth, this.containerRows * 18 + 7, 256, 256);
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.background, i, j + this.containerRows * 18 + 7, 0, 170, this.imageWidth, 86, 256, 256);
        }
    }
}
