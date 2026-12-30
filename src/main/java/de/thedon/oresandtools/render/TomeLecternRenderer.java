package de.thedon.oresandtools.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.attachment.ModAttachments;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.book.BookModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.LecternRenderer;
import net.minecraft.client.renderer.blockentity.state.LecternRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Vanilla's lectern, except that a tome on it looks like a tome. */
public class TomeLecternRenderer extends LecternRenderer {
    // Both have to be listed in the block atlas
    private static final SpriteId TOME = sprite("tome_book");
    private static final SpriteId ENDER_TOME = sprite("ender_tome_book");
    // Opened as wide as vanilla's book on a lectern
    private static final BookModel.State OPEN = BookModel.State.forAnimation(0.0F, 0.1F, 0.9F, 1.2F);

    private final SpriteGetter sprites;
    private final BookModel model;

    public TomeLecternRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
        this.sprites = context.sprites();
        this.model = new BookModel(context.bakeLayer(ModelLayers.BOOK));
    }

    private static SpriteId sprite(String name) {
        return Sheets.BLOCK_ENTITIES_MAPPER.apply(
                Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "enchantment/" + name));
    }

    private static class State extends LecternRenderState {
        private @Nullable SpriteId tome;
    }

    @Override
    public @NotNull LecternRenderState createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(@NotNull LecternBlockEntity lectern, @NotNull LecternRenderState state, float partialTicks,
                                   @NotNull Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        super.extractRenderState(lectern, state, partialTicks, cameraPosition, breakProgress);
        if (state instanceof State own) {
            own.tome = lectern.getExistingData(ModAttachments.LECTERN_TOME)
                    .map(ender -> ender ? ENDER_TOME : TOME)
                    .orElse(null);
        }
    }

    // Like vanilla's, with the other texture
    @Override
    public void submit(@NotNull LecternRenderState state, @NotNull PoseStack poseStack,
                       @NotNull SubmitNodeCollector collector, @NotNull CameraRenderState camera) {
        if (!(state instanceof State own) || own.tome == null || !state.hasBook) {
            super.submit(state, poseStack, collector, camera);
            return;
        }

        poseStack.pushPose();
        poseStack.translate(0.5F, 1.0625F, 0.5F);
        poseStack.rotateDegrees(Axis.YP, -state.yRot);
        poseStack.rotateDegrees(Axis.ZP, 67.5F);
        poseStack.translate(0.0F, -0.125F, 0.0F);
        collector.submitModel(model, OPEN, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, own.tome, sprites, 0);
        if (state.breakProgress != null) {
            collector.order(1).submitCrumblingOverlay(model, OPEN, poseStack, own.tome.renderType(model.renderType()),
                    state.lightCoords, OverlayTexture.NO_OVERLAY, -1, state.breakProgress);
        }
        poseStack.popPose();
    }
}
