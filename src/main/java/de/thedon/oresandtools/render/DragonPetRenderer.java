package de.thedon.oresandtools.render;

import com.mojang.blaze3d.vertex.PoseStack;
import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.entity.DragonPet;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/** Draws the dragon pet, with one model and texture for the hatchling and another for the grown one. */
public class DragonPetRenderer
        extends AgeableMobRenderer<DragonPet, DragonPetRenderState, EntityModel<DragonPetRenderState>> {
    private static final Identifier HATCHLING = texture("dragon_pet_hatchling");
    private static final Identifier GROWN = texture("dragon_pet");
    private static final float HATCHLING_SHADOW = 0.4F;
    private static final float GROWN_SHADOW = 0.8F;

    public DragonPetRenderer(EntityRendererProvider.Context context) {
        super(context, new DragonPetModel(context.bakeLayer(DragonPetModel.LAYER)),
                new DragonPetHatchlingModel(context.bakeLayer(DragonPetHatchlingModel.LAYER)), GROWN_SHADOW);
        addLayer(new Eyes(this, "dragon_pet_hatchling_eyes", true));
        addLayer(new Eyes(this, "dragon_pet_eyes", false));
    }

    /* Like the Ender Dragon's, the eyes glow in the dark. One layer for each stage */
    private static class Eyes extends EyesLayer<DragonPetRenderState, EntityModel<DragonPetRenderState>> {
        private final RenderType renderType;
        private final boolean hatchling;

        Eyes(RenderLayerParent<DragonPetRenderState, EntityModel<DragonPetRenderState>> parent, String name,
             boolean hatchling) {
            super(parent);
            this.renderType = RenderTypes.eyes(texture(name));
            this.hatchling = hatchling;
        }

        @Override
        public void submit(@NotNull PoseStack poseStack, @NotNull SubmitNodeCollector collector, int light,
                           @NotNull DragonPetRenderState state, float yRot, float xRot) {
            if (state.isBaby == hatchling) {
                super.submit(poseStack, collector, light, state, yRot, xRot);
            }
        }

        @Override
        public @NotNull RenderType renderType() {
            return renderType;
        }
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "textures/entity/" + name + ".png");
    }

    @Override
    public @NotNull Identifier getTextureLocation(@NotNull DragonPetRenderState state) {
        return state.isBaby ? HATCHLING : GROWN;
    }

    @Override
    protected float getShadowRadius(@NotNull DragonPetRenderState state) {
        return state.isBaby ? HATCHLING_SHADOW : GROWN_SHADOW;
    }

    @Override
    public @NotNull DragonPetRenderState createRenderState() {
        return new DragonPetRenderState();
    }

    @Override
    public void extractRenderState(@NotNull DragonPet dragon, @NotNull DragonPetRenderState state, float partialTick) {
        super.extractRenderState(dragon, state, partialTick);
        state.sitting = dragon.isInSittingPose();
        state.bite = dragon.getSwingAnimation(partialTick);
        // The client only hears late whether a mob which hasn't moved yet is on the ground, so look below it as well
        state.flying = !dragon.onGround() && !dragon.isInWater() && !dragon.isPassenger()
                && dragon.level().noCollision(dragon, dragon.getBoundingBox().move(0, -0.1, 0));
    }
}
