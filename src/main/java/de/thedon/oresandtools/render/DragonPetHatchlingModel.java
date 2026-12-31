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
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

/**
 * A baby Ender Dragon, proportioned like vanilla's baby animals: the head as big as the body, large eyes and stubby
 * legs. Spread, its wings stay within two blocks. The texture offsets have to fit tools/generate_textures.py.
 */
public class DragonPetHatchlingModel extends EntityModel<DragonPetRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "dragon_pet_hatchling"), "main");

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart tail;
    private final ModelPart tailMiddle;
    private final ModelPart tailTip;
    private final ModelPart rightWing;
    private final ModelPart rightWingTip;
    private final ModelPart leftWing;
    private final ModelPart leftWingTip;

    public DragonPetHatchlingModel(ModelPart root) {
        super(root);
        head = root.getChild("head");
        body = root.getChild("body");
        rightFrontLeg = root.getChild("right_front_leg");
        leftFrontLeg = root.getChild("left_front_leg");
        rightHindLeg = root.getChild("right_hind_leg");
        leftHindLeg = root.getChild("left_hind_leg");
        tail = root.getChild("tail");
        tailMiddle = tail.getChild("middle");
        tailTip = tailMiddle.getChild("tip");
        rightWing = body.getChild("right_wing");
        rightWingTip = rightWing.getChild("tip");
        leftWing = body.getChild("left_wing");
        leftWingTip = leftWing.getChild("tip");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -5.0F, -6.0F, 9, 7, 7)
                .texOffs(32, 0).addBox(-2.5F, -1.0F, -9.0F, 5, 3, 3)
                // Nostrils
                .texOffs(48, 4).addBox(-2.0F, -2.0F, -9.0F, 1, 1, 1)
                .texOffs(48, 4).addBox(1.0F, -2.0F, -9.0F, 1, 1, 1), PartPose.offset(0, 15, -4));
        head.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(48, 0).addBox(-0.5F, -0.5F, 0, 1, 1, 3),
                PartPose.offsetAndRotation(-3, -4.5F, 0, 0.5F, -0.2F, 0));
        head.addOrReplaceChild("left_horn", CubeListBuilder.create().texOffs(48, 0).addBox(-0.5F, -0.5F, 0, 1, 1, 3),
                PartPose.offsetAndRotation(3, -4.5F, 0, 0.5F, 0.2F, 0));

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-3, -3, -4, 6, 6, 8)
                .texOffs(46, 14).addBox(-0.5F, -5, -1.5F, 1, 2, 2)
                .texOffs(46, 14).addBox(-0.5F, -5, 2, 1, 2, 2), PartPose.offset(0, 18, 0));
        wing(body, "right_wing", -1);
        wing(body, "left_wing", 1);

        leg(root, "right_front_leg", -2, -2.5F, 28, 14, 2);
        leg(root, "left_front_leg", 2, -2.5F, 28, 14, 2);
        leg(root, "right_hind_leg", -2.2F, 2.5F, 36, 14, 3);
        leg(root, "left_hind_leg", 2.2F, 2.5F, 36, 14, 3);

        PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-2, -2, 0, 4, 4, 4)
                .texOffs(46, 14).addBox(-0.5F, -4, 1, 1, 2, 2), PartPose.offset(0, 17, 4));
        PartDefinition middle = tail.addOrReplaceChild("middle", CubeListBuilder.create()
                .texOffs(16, 28).addBox(-1.5F, -1.5F, 0, 3, 3, 4)
                .texOffs(46, 14).addBox(-0.5F, -3.5F, 1, 1, 2, 2), PartPose.offset(0, 0, 4));
        middle.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(30, 28).addBox(-1, -1, 0, 2, 2, 4),
                PartPose.offset(0, 0, 4));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void leg(PartDefinition root, String name, float x, float z, int u, int v, int depth) {
        root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(-1, 0, -depth / 2.0F, 2, 3, depth),
                PartPose.offset(x, 21, z));
    }

    /* A wing in two halves, so that it can fold. Side is -1 for the right one and 1 for the left one */
    private static void wing(PartDefinition body, String name, int side) {
        float x = side < 0 ? -6 : 0;
        PartDefinition wing = body.addOrReplaceChild(name, CubeListBuilder.create().mirror(side > 0)
                        .texOffs(0, 36).addBox(x, -0.5F, -0.5F, 6, 1, 1)
                        .texOffs(0, 38).addBox(x, 0, 0.5F, 6, 0, 6),
                PartPose.offset(side * 3.1F, -2, -1.5F));
        wing.addOrReplaceChild("tip", CubeListBuilder.create().mirror(side > 0)
                        .texOffs(14, 36).addBox(x, -0.5F, -0.5F, 6, 1, 1)
                        .texOffs(24, 38).addBox(x, 0, 0.5F, 6, 0, 5),
                PartPose.offset(side * 6, 0, 0));
    }

    @Override
    public void setupAnim(@NotNull DragonPetRenderState state) {
        super.setupAnim(state);
        float age = state.ageInTicks;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD;
        float sway = Mth.sin(age * 0.08F);
        tail.yRot = sway * 0.2F;
        tailMiddle.yRot = Mth.sin(age * 0.08F - 0.8F) * 0.25F;
        tailTip.yRot = Mth.sin(age * 0.08F - 1.6F) * 0.3F;

        if (state.flying) {
            flyingPose(age);
        } else {
            if (state.sitting) {
                sittingPose(sway);
            } else {
                foldWings(-0.37F, 0.86F, 1.34F);
                walkingPose(state.walkAnimationPos, state.walkAnimationSpeed, age);
            }
        }
    }

    private void walkingPose(float position, float speed, float age) {
        float swing = Mth.cos(position * 0.6662F) * 1.4F * speed;
        rightFrontLeg.xRot = swing;
        leftHindLeg.xRot = swing;
        leftFrontLeg.xRot = -swing;
        rightHindLeg.xRot = -swing;
        head.y += Mth.sin(age * 0.1F) * 0.2F;
        tail.xRot = -0.2F;
        tailMiddle.xRot = 0.05F;
        tailTip.xRot = 0.15F;
    }

    // Like a dog: the chest and the head up, the front legs straight and the back down on the ground
    private void sittingPose(float sway) {
        // The body carries the wings along, so they have to turn back by as much as it tips
        foldWings(-0.23F, 0.21F, 1.42F);
        body.y += 1;
        body.xRot = -0.75F;
        head.y -= 2;
        head.z += 1.5F;
        rightFrontLeg.z -= 0.3F;
        leftFrontLeg.z -= 0.3F;
        rightHindLeg.xRot = -Mth.HALF_PI;
        leftHindLeg.xRot = -Mth.HALF_PI;
        rightHindLeg.y += 1.5F;
        leftHindLeg.y += 1.5F;
        rightHindLeg.x -= 1.2F;
        leftHindLeg.x += 1.2F;
        rightHindLeg.z -= 0.5F;
        leftHindLeg.z -= 0.5F;
        // Curled around its side
        tail.y += 4.5F;
        tail.z -= 1.5F;
        tail.yRot = 0.5F + sway * 0.05F;
        tailMiddle.yRot = 0.7F;
        tailTip.yRot = 0.8F + sway * 0.15F;
    }

    private void flyingPose(float age) {
        float beat = age * 0.6F;
        float lift = Mth.sin(beat);
        // The body sinks as the wings go up
        float bob = lift * 0.6F;
        for (ModelPart part : new ModelPart[]{head, body, rightFrontLeg, leftFrontLeg, rightHindLeg, leftHindLeg, tail}) {
            part.y += bob - 1;
        }
        rightWing.zRot = 0.15F + lift * 0.7F;
        leftWing.zRot = -rightWing.zRot;
        rightWingTip.zRot = Mth.sin(beat - 1.2F) * 0.6F;
        leftWingTip.zRot = -rightWingTip.zRot;
        rightFrontLeg.xRot = 0.8F;
        leftFrontLeg.xRot = 0.8F;
        rightHindLeg.xRot = 1.1F;
        leftHindLeg.xRot = 1.1F;
        tail.xRot = Mth.sin(beat - 1) * 0.15F;
        tailMiddle.xRot = Mth.sin(beat - 2) * 0.2F;
        tailTip.xRot = Mth.sin(beat - 3) * 0.25F;
    }

    /*
     * Like the Ender Dragon's at rest: the elbow raised behind the head, the outer half going back down from there and
     * the membranes hanging along the flanks. The angles are those of the right wing
     */
    private void foldWings(float xRot, float yRot, float zRot) {
        rightWing.setRotation(xRot, yRot, zRot);
        leftWing.setRotation(xRot, -yRot, -zRot);
        rightWingTip.setRotation(-0.48F, 1.17F, -0.14F);
        leftWingTip.setRotation(-0.48F, -1.17F, 0.14F);
    }
}
