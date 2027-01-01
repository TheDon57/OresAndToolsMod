package de.thedon.oresandtools.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.thedon.oresandtools.block.ModBlocks;
import de.thedon.oresandtools.entity.PrimedNuke;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TntMinecartRenderer;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.client.renderer.entity.state.TntRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.jetbrains.annotations.NotNull;

/** Looks like primed TNT: the block, flashing and swelling before it goes off. */
public class PrimedNukeRenderer extends EntityRenderer<PrimedNuke, TntRenderState> {
    private final BlockModelResolver blockModelResolver;

    public PrimedNukeRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.5F;
        blockModelResolver = context.getBlockModelResolver();
    }

    @Override
    public void submit(@NotNull TntRenderState state, @NotNull PoseStack poseStack,
                       @NotNull SubmitNodeCollector collector, @NotNull CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.5F, 0.0F);
        float fuse = state.fuseRemainingInTicks;
        if (fuse < 10.0F) {
            float scale = 1.0F + TntRenderer.getSwellAmount(fuse);
            poseStack.scale(scale, scale, scale);
        }
        poseStack.rotateDegrees(Axis.YP, -90.0F);
        poseStack.translate(-0.5F, -0.5F, 0.5F);
        poseStack.rotateDegrees(Axis.YP, 90.0F);
        if (!state.blockState.isEmpty()) {
            TntMinecartRenderer.submitWhiteSolidBlock(state.blockState, poseStack, collector, state.lightCoords,
                    TntRenderer.isLit(fuse), state.outlineColor);
        }
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }

    @Override
    public @NotNull TntRenderState createRenderState() {
        return new TntRenderState();
    }

    @Override
    public void extractRenderState(@NotNull PrimedNuke nuke, @NotNull TntRenderState state, float partialTick) {
        super.extractRenderState(nuke, state, partialTick);
        state.fuseRemainingInTicks = nuke.getFuse() - partialTick + 1.0F;
        blockModelResolver.update(state.blockState, ModBlocks.NUKE.get().defaultBlockState(),
                TntRenderer.BLOCK_DISPLAY_CONTEXT);
    }
}
