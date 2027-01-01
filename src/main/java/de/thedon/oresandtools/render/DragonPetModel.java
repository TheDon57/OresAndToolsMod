package de.thedon.oresandtools.render;

import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

/**
 * The grown dragon pet: closer to the Ender Dragon than the hatchling, with a neck, a long tail, a smaller head for its
 * size and large wings. From the front it fits through a gap of 2x2 blocks as long as its wings are folded. The texture
 * offsets have to fit tools/generate_textures.py. Its armor is the same model, drawn a bit larger.
 */
public class DragonPetModel extends EntityModel<DragonPetRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "dragon_pet"), "main");
    public static final ModelLayerLocation ARMOR_LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "dragon_pet"), "armor");
    private static final float ARMOR_THICKNESS = 0.3F;
    private static final float NECK_LENGTH = 8;

    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart neck;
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

    public DragonPetModel(ModelPart root) {
        super(root);
        head = root.getChild("head");
        jaw = head.getChild("jaw");
        neck = root.getChild("neck");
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
        return createLayer(CubeDeformation.NONE);
    }

    public static LayerDefinition createArmorLayer() {
        return createLayer(new CubeDeformation(ARMOR_THICKNESS));
    }

    private static LayerDefinition createLayer(CubeDeformation size) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -5, -7, 8, 7, 8, size)
                .texOffs(32, 0).addBox(-3, -1, -12, 6, 3, 5, size)
                // Nostrils
                .texOffs(90, 0).addBox(-1.5F, -2, -12, 1, 1, 1, size)
                .texOffs(90, 0).addBox(0.5F, -2, -12, 1, 1, 1, size), PartPose.offset(0, 7, -11));
        // The lower jaw, hinged at the back so that it can bite
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(54, 0).addBox(-3, 0, -5, 6, 1, 5, size),
                PartPose.offset(0, 2, -7));
        head.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(76, 0).addBox(-1, -1, 0, 2, 2, 5, size),
                PartPose.offsetAndRotation(-2.5F, -4.5F, 0, 0.4F, -0.25F, 0));
        head.addOrReplaceChild("left_horn", CubeListBuilder.create().texOffs(76, 0).addBox(-1, -1, 0, 2, 2, 5, size),
                PartPose.offsetAndRotation(2.5F, -4.5F, 0, 0.4F, 0.25F, 0));

        root.addOrReplaceChild("neck", CubeListBuilder.create()
                .texOffs(48, 16).addBox(-2.5F, -2.5F, -NECK_LENGTH, 5, 5, 8, size)
                .texOffs(96, 0).addBox(-1, -4.5F, -6, 2, 2, 3, size), PartPose.offset(0, 12, -6));

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-5, -4.5F, -7, 10, 9, 14, size)
                .texOffs(96, 0).addBox(-1, -6.5F, -4, 2, 2, 3, size)
                .texOffs(96, 0).addBox(-1, -6.5F, 1, 2, 2, 3, size), PartPose.offset(0, 13.5F, 0));
        wing(body, "right_wing", -1, size);
        wing(body, "left_wing", 1, size);

        leg(root, "right_front_leg", -3.5F, -4.5F, 0, 40, 3, 3, size);
        leg(root, "left_front_leg", 3.5F, -4.5F, 0, 40, 3, 3, size);
        leg(root, "right_hind_leg", -4.5F, 4, 12, 40, 4, 5, size);
        leg(root, "left_hind_leg", 4.5F, 4, 12, 40, 4, 5, size);

        PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(74, 16).addBox(-2.5F, -2.5F, 0, 5, 5, 8, size)
                .texOffs(96, 0).addBox(-1, -4.5F, 2, 2, 2, 3, size), PartPose.offset(0, 12, 7));
        PartDefinition middle = tail.addOrReplaceChild("middle", CubeListBuilder.create()
                .texOffs(100, 16).addBox(-2, -2, 0, 4, 4, 8, size)
                .texOffs(96, 0).addBox(-1, -4, 2, 2, 2, 3, size), PartPose.offset(0, 0, 8));
        middle.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(30, 40).addBox(-1.5F, -1.5F, 0, 3, 3, 8, size),
                PartPose.offset(0, 0, 8));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void leg(PartDefinition root, String name, float x, float z, int u, int v, int width, int depth,
                            CubeDeformation size) {
        root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v)
                .addBox(-width / 2.0F, 0, -depth / 2.0F, width, 7, depth, size), PartPose.offset(x, 17, z));
    }

    /* A wing in two halves, so that it can fold. Side is -1 for the right one and 1 for the left one */
    private static void wing(PartDefinition body, String name, int side, CubeDeformation size) {
        float x = side < 0 ? -10 : 0;
        PartDefinition wing = body.addOrReplaceChild(name, CubeListBuilder.create().mirror(side > 0)
                        .texOffs(52, 40).addBox(x, -1, -1, 10, 2, 2, size)
                        .texOffs(0, 56).addBox(x, 0, 1, 10, 0, 11, size),
                PartPose.offset(side * 5.1F, -3, -3));
        wing.addOrReplaceChild("tip", CubeListBuilder.create().mirror(side > 0)
                        .texOffs(52, 44).addBox(x, -0.5F, -0.5F, 10, 1, 1, size)
                        .texOffs(42, 56).addBox(x, 0, 0.5F, 10, 0, 9, size),
                PartPose.offset(side * 10, 0, 0));
    }

    @Override
    public void setupAnim(@NotNull DragonPetRenderState state) {
        super.setupAnim(state);
        float age = state.ageInTicks;
        float sway = Mth.sin(age * 0.06F);
        tail.yRot = sway * 0.15F;
        tailMiddle.yRot = Mth.sin(age * 0.06F - 0.8F) * 0.2F;
        tailTip.yRot = Mth.sin(age * 0.06F - 1.6F) * 0.25F;

        if (state.flying) {
            flyingPose(age);
        } else if (state.sitting) {
            sittingPose(sway);
        } else {
            walkingPose(state.walkAnimationPos, state.walkAnimationSpeed, age);
        }

        // A bite: the neck stretches out to it and the mouth opens
        float bite = Mth.sin(state.bite * Mth.PI);
        neck.xRot += bite * 0.45F;
        jaw.xRot = bite * 0.7F;

        // The head sits at the end of the neck, however that is held
        head.y = neck.y + NECK_LENGTH * Mth.sin(neck.xRot);
        head.z = neck.z - NECK_LENGTH * Mth.cos(neck.xRot) + 1;
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD;
    }

    private void walkingPose(float position, float speed, float age) {
        foldWings(-0.37F, 0.86F, 1.34F);
        float swing = Mth.cos(position * 0.6662F) * 1.1F * speed;
        rightFrontLeg.xRot = swing;
        leftHindLeg.xRot = swing;
        leftFrontLeg.xRot = -swing;
        rightHindLeg.xRot = -swing;
        neck.xRot = -0.7F + Mth.sin(age * 0.08F) * 0.04F;
        tail.xRot = -0.35F;
        tailMiddle.xRot = 0.05F;
        tailTip.xRot = 0.15F;
    }

    // Like a dog: the chest and the head up, the front legs straight and the back down on the ground
    private void sittingPose(float sway) {
        // The body carries the wings along, so they have to turn back by as much as it tips
        foldWings(-0.27F, 0.4F, 1.4F);
        body.y += 2;
        body.xRot = -0.55F;
        neck.y -= 0.9F;
        neck.z += 1.7F;
        neck.xRot = -1.05F;
        rightHindLeg.xRot = -Mth.HALF_PI;
        leftHindLeg.xRot = -Mth.HALF_PI;
        rightHindLeg.y += 4.5F;
        leftHindLeg.y += 4.5F;
        rightHindLeg.x -= 1;
        leftHindLeg.x += 1;
        // Curled around its side
        tail.y += 8.5F;
        tail.z -= 2;
        tail.xRot = -0.15F;
        tail.yRot = 0.4F + sway * 0.05F;
        tailMiddle.xRot = 0.15F;
        tailMiddle.yRot = 0.6F;
        tailTip.yRot = 0.7F + sway * 0.15F;
    }

    private void flyingPose(float age) {
        float beat = age * 0.4F;
        float lift = Mth.sin(beat);
        // The body sinks as the wings go up
        float bob = lift * 0.9F;
        neck.xRot = -0.35F;
        for (ModelPart part : new ModelPart[]{neck, body, rightFrontLeg, leftFrontLeg, rightHindLeg, leftHindLeg, tail}) {
            part.y += bob - 1;
        }
        rightWing.zRot = 0.15F + lift * 0.65F;
        leftWing.zRot = -rightWing.zRot;
        rightWingTip.zRot = Mth.sin(beat - 1.2F) * 0.6F;
        leftWingTip.zRot = -rightWingTip.zRot;
        rightFrontLeg.xRot = 0.9F;
        leftFrontLeg.xRot = 0.9F;
        rightHindLeg.xRot = 1.2F;
        leftHindLeg.xRot = 1.2F;
        tail.xRot = -0.05F + Mth.sin(beat - 1) * 0.12F;
        tailMiddle.xRot = Mth.sin(beat - 2) * 0.16F;
        tailTip.xRot = Mth.sin(beat - 3) * 0.2F;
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
