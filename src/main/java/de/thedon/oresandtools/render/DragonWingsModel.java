package de.thedon.oresandtools.render;

import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityTypes;

import java.util.EnumSet;

/**
 * The wings of the Enderite Elytra, after the Ender Dragon's: an arm going out from the shoulder, a long tip hinged to
 * it, and a membrane below both. Folded on the back the arm points up and the tip hangs down. They open as far as
 * vanilla's Elytra does, so gliding, sneaking and the way between them look as usual.
 */
public class DragonWingsModel extends EntityModel<HumanoidRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "dragon_wings"), "main");

    /** Low enough for the folded arms to pass beside the head. */
    private static final float SHOULDER = 3.0F;
    /** Behind the harness' plate on the back, which the wings would otherwise flicker through. */
    private static final float BACK = 1.0F;
    private static final int ARM_LENGTH = 11;
    private static final int ARM_MEMBRANE = 10;
    private static final int TIP_LENGTH = 16;
    private static final int TIP_MEMBRANE = 11;

    /** How far vanilla turns the Elytra's wings when they are closed and fully spread. */
    private static final float CLOSED = 15 * Mth.DEG_TO_RAD;
    private static final float SPREAD = 90 * Mth.DEG_TO_RAD;

    private final ModelPart root;
    private final Wing left;
    private final Wing right;

    /** side is 1 for the left wing and -1 for the right one. */
    private record Wing(int side, ModelPart wing, ModelPart arm, ModelPart armMembrane, ModelPart tip,
                        ModelPart tipMembrane) {
        static Wing of(ModelPart root, String name, int side) {
            ModelPart wing = root.getChild(name);
            ModelPart arm = wing.getChild("arm");
            ModelPart tip = arm.getChild("tip");
            return new Wing(side, wing, arm, arm.getChild("membrane"), tip, tip.getChild("membrane"));
        }

        void pose(HumanoidRenderState state, float spread, float armFlap, float tipFlap) {
            wing.y = state.isCrouching ? 6.0F : SHOULDER;
            // Flat on the back while standing, leaning forward with the body when sneaking
            wing.xRot = state.elytraRotX - CLOSED;
            // Flapping is a turn around the body's long axis, which is up and down while gliding
            wing.yRot = side * (state.elytraRotY - armFlap);

            // Angles from hanging straight down, away from the body
            float armAngle = Mth.lerp(spread, 128, 105) * Mth.DEG_TO_RAD;
            float tipAngle = Mth.lerp(spread, 4, 78) * Mth.DEG_TO_RAD;
            arm.zRot = -side * armAngle;
            tip.zRot = -side * (tipAngle - armAngle);
            tip.xRot = tipFlap;
            // The membrane folds up with the wing
            armMembrane.xScale = Mth.lerp(spread, 0.45F, 1.0F);
            tipMembrane.xScale = Mth.lerp(spread, 0.6F, 1.0F);
        }
    }

    public DragonWingsModel(ModelPart root) {
        super(root);
        this.root = root;
        this.left = Wing.of(root, "left_wing", 1);
        this.right = Wing.of(root, "right_wing", -1);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        addWing(mesh.getRoot(), "left_wing", false);
        addWing(mesh.getRoot(), "right_wing", true);
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void addWing(PartDefinition root, String name, boolean mirror) {
        // The right wing is the left one mirrored: x is turned around, and so is the texture
        float side = mirror ? -1 : 1;
        PartDefinition wing = root.addOrReplaceChild(name, CubeListBuilder.create(),
                PartPose.offset(side * 2.0F, SHOULDER, BACK));
        PartDefinition arm = wing.addOrReplaceChild("arm", CubeListBuilder.create().mirror(mirror)
                        .texOffs(0, 0).addBox(-1.0F, 0.0F, 0.0F, 2.0F, ARM_LENGTH, 2.0F)
                        // The claw at the joint
                        .texOffs(12, 0).addBox(mirror ? -2.0F : 1.0F, ARM_LENGTH - 1.0F, 0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.ZERO);
        addMembrane(arm, mirror, ARM_MEMBRANE, ARM_LENGTH, 16, 0, PartPose.offset(0.0F, 0.0F, 1.0F));
        PartDefinition tip = arm.addOrReplaceChild("tip", CubeListBuilder.create().mirror(mirror)
                        .texOffs(8, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, TIP_LENGTH, 1.0F),
                PartPose.offset(0.0F, ARM_LENGTH, 1.0F));
        // A little behind the arm's, or the two would flicker where they overlap
        addMembrane(tip, mirror, TIP_MEMBRANE, TIP_LENGTH, 16, 20, PartPose.offset(0.0F, 0.0F, 0.25F));
    }

    /** A flat piece of skin next to a bone. A single face, which is visible from both sides. */
    private static void addMembrane(PartDefinition bone, boolean mirror, int width, int length, int u, int v,
                                    PartPose pose) {
        bone.addOrReplaceChild("membrane", CubeListBuilder.create().mirror(mirror)
                .texOffs(u, v).addBox(mirror ? 0.0F : -width, 0.0F, 0.0F, width, length, 0.0F,
                        EnumSet.of(Direction.SOUTH)), pose);
    }

    @Override
    public void setupAnim(HumanoidRenderState state) {
        super.setupAnim(state);
        // 0 with closed wings, 1 when spread as far as in a level glide
        float spread = Mth.clamp((-state.elytraRotZ - CLOSED) / (SPREAD - CLOSED), 0.0F, 1.0F);
        float armFlap = 0.0F;
        float tipFlap = 0.0F;
        if (state.isFallFlying) {
            // Slowly, the tip following the arm
            float phase = state.ageInTicks * 0.15F;
            armFlap = Mth.sin(phase) * 10 * Mth.DEG_TO_RAD * spread;
            tipFlap = Mth.sin(phase - 1.0F) * 18 * Mth.DEG_TO_RAD * spread;
        }
        left.pose(state, spread, armFlap, tipFlap);
        right.pose(state, spread, armFlap, tipFlap);
        if (state.isBaby) {
            // Half as large, as vanilla does with the Elytra of a baby
            root.xScale = root.yScale = root.zScale = 0.5F;
            // A small armor stand is a shrunk adult, but a baby's body is lower, where its harness is
            root.y = state.entityType == EntityTypes.ARMOR_STAND ? 12.0F : 15.0F;
        }
    }
}
