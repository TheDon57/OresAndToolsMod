package de.thedon.oresandtools.block.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.thedon.oresandtools.block.entity.AdvancedEnchantingTableBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** The dragon egg, slowly turning above the table where vanilla's has its book. */
public class AdvancedEnchantingTableRenderer
        implements BlockEntityRenderer<AdvancedEnchantingTableBlockEntity, AdvancedEnchantingTableRenderer.State> {
    private static final float SIZE = 0.5F;
    private final ItemModelResolver itemModelResolver;

    public static class State extends BlockEntityRenderState {
        private final ItemStackRenderState egg = new ItemStackRenderState();
        private float time;
    }

    public AdvancedEnchantingTableRenderer(BlockEntityRendererProvider.Context context) {
        itemModelResolver = context.itemModelResolver();
    }

    @Override
    public @NotNull State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(@NotNull AdvancedEnchantingTableBlockEntity table, @NotNull State state,
                                   float partialTick, @NotNull Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(table, state, partialTick, camera, breaking);
        // Not to run out of precision in an old world. The period fits both the turning and the floating
        state.time = table.getLevel() == null ? 0 : table.getLevel().getGameTime() % 3600 + partialTick;
        itemModelResolver.updateForTopItem(state.egg, new ItemStack(Items.DRAGON_EGG), ItemDisplayContext.NONE,
                table.getLevel(), null, 0);
    }

    @Override
    public void submit(@NotNull State state, @NotNull PoseStack poseStack, @NotNull SubmitNodeCollector collector,
                       @NotNull CameraRenderState camera) {
        poseStack.pushPose();
        // 15 turns and 40 times up and down within the three minutes after which time starts over
        float turn = state.time / 3600;
        poseStack.translate(0.5F, 1.2F + Mth.sin(turn * Mth.TWO_PI * 40) * 0.06F, 0.5F);
        poseStack.rotateDegrees(Axis.YP, turn * 360 * 15);
        poseStack.scale(SIZE, SIZE, SIZE);
        state.egg.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

    // The egg floats above the block, it must not vanish when only the table is out of sight
    @Override
    public @NotNull AABB getRenderBoundingBox(@NotNull AdvancedEnchantingTableBlockEntity table) {
        return new AABB(table.getBlockPos()).expandTowards(0, 1, 0);
    }
}
