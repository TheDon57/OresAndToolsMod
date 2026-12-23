package de.thedon.oresandtools.block.entity.renderer;

import de.thedon.oresandtools.block.entity.EnderiteChestBlockEntity;
import net.minecraft.client.renderer.MultiblockChestResources;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.resources.model.sprite.SpriteId;
import org.jetbrains.annotations.NotNull;

public class EnderiteChestRenderer extends ChestRenderer<EnderiteChestBlockEntity> {
    private static final MultiblockChestResources<SpriteId> SPRITES = new MultiblockChestResources<>("enderite", "enderite_left", "enderite_right")
            .map(Sheets.CHEST_MAPPER::defaultNamespaceApply);

    public EnderiteChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SpriteId getCustomSprite(@NotNull EnderiteChestBlockEntity blockEntity, @NotNull ChestRenderState renderState) {
        return SPRITES.select(renderState.type);
    }
}
