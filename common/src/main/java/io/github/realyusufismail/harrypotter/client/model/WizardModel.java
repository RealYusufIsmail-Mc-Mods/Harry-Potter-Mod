package io.github.realyusufismail.harrypotter.client.model;

import io.github.realyusufismail.harrypotter.entities.Wizard;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class WizardModel extends HierarchicalModel<Wizard> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public WizardModel(ModelPart root) {
        this.root = root;
        head = root.getChild("head");
        rightArm = root.getChild("right_arm");
        leftArm = root.getChild("left_arm");
        rightLeg = root.getChild("right_leg");
        leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = add(root, "head", 0, 0, -4, -8, -4, 8, 8, 8, 0, 0, 0, 0, 0);
        add(head, "nose", 0, 16, -1, -4, -5, 2, 2, 1, 0, 0, 0, 0, 0);
        add(head, "brim", 32, 0, -6, -8.25F, -6, 12, 1, 12, 0, 0, 0, 0, 0);
        add(head, "crown", 80, 0, -4, -12, -4, 8, 4, 8, 0, 0, 0, 0, 0);
        add(head, "peak", 8, 16, -3, -15, -3, 6, 3, 6, 0, 0, 0, 0, 0);
        add(head, "tip", 32, 16, -2, -18, -2, 4, 3, 4, 0, 0, 0, 0, 0);
        add(head, "point", 48, 16, -1, -21, -1, 2, 3, 2, 0, 0, 0, 0, 0);
        add(head, "bent_tip", 56, 16, -2, -3, -2, 4, 3, 4, 0, -14.5F, 0.25F, -0.5F, 0);
        add(head, "bent_point", 0, 25, -1, -4, -1, 2, 4, 2, 0, -16.75F, 1.5F, -1.7F, 0);
        add(head, "hood", 80, 12, -4, -8, -4, 8, 8, 8, 0, 0, 0, 0, 0.6F);
        add(head, "cowl", 112, 12, -2, -7, 4, 4, 5, 2, 0, 0, 0, 0, 0);
        add(head, "hair", 8, 25, -4.5F, -6, 3, 9, 9, 2, 0, 0, 0, 0, 0);
        add(head, "bun", 32, 23, -2, -7, 4, 4, 4, 3, 0, 0, 0, 0, 0);
        add(head, "beard", 48, 23, -3, -2, -5, 6, 8, 1, 0, 0, 0, 0, 0);
        add(root, "body", 0, 36, -4, 0, -2, 8, 12, 4, 0, 0, 0, 0, 0);
        add(root, "waist", 24, 36, -4.5F, 9, -3, 9, 5, 6, 0, 0, 0, 0, 0);
        add(root, "skirt", 54, 36, -5, 14, -4, 10, 5, 8, 0, 0, 0, 0, 0);
        add(root, "hem", 80, 49, -6, 19, -5, 12, 5, 10, 0, 0, 0, 0, 0);
        PartDefinition rightArm = add(root, "right_arm", 24, 48, -3, -2, -2, 4, 12, 4, -5, 2, 0, 0, 0);
        add(rightArm, "right_cuff", 40, 49, -3.5F, 5, -2.5F, 5, 4, 5, 0, 0, 0, 0, 0);
        PartDefinition leftArm = addMirrored(root, "left_arm", 24, 48, -1, -2, -2, 4, 12, 4, 5, 2, 0, 0, 0);
        addMirrored(leftArm, "left_cuff", 40, 49, -1.5F, 5, -2.5F, 5, 4, 5, 0, 0, 0, 0, 0);
        add(root, "right_leg", 60, 50, -1.5F, 10, -2.5F, 3, 2, 4, -2, 12, 0, 0, 0);
        addMirrored(root, "left_leg", 60, 50, -1.5F, 10, -2.5F, 3, 2, 4, 2, 12, 0, 0, 0);
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static PartDefinition add(PartDefinition parent, String name, int u, int v, float x, float y, float z,
                                      int width, int height, int depth, float pivotX, float pivotY, float pivotZ,
                                      float turn, float inflate) {
        return parent.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v)
                        .addBox(x, y, z, width, height, depth, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(pivotX, pivotY, pivotZ, turn, 0, 0));
    }

    private static PartDefinition addMirrored(PartDefinition parent, String name, int u, int v, float x, float y,
                                              float z, int width, int height, int depth, float pivotX, float pivotY,
                                              float pivotZ, float turn, float inflate) {
        return parent.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).mirror()
                        .addBox(x, y, z, width, height, depth, new CubeDeformation(inflate)),
                PartPose.offsetAndRotation(pivotX, pivotY, pivotZ, turn, 0, 0));
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Wizard entity, float limbSwing, float limbSwingAmount, float age, float headYaw,
                          float headPitch) {
        head.yRot = headYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        float swing = Mth.cos(limbSwing * 0.6662F) * limbSwingAmount;
        rightArm.xRot = -swing * 0.6F;
        leftArm.xRot = swing * 0.6F;
        rightLeg.xRot = swing * 0.8F;
        leftLeg.xRot = -swing * 0.8F;
    }
}
