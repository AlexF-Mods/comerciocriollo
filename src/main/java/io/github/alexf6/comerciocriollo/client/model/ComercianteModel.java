package io.github.alexf6.comerciocriollo.client.model;

import io.github.alexf6.comerciocriollo.logic.IdleMotion;
import io.github.alexf6.comerciocriollo.ComercioCriolloMod;
import io.github.alexf6.comerciocriollo.client.renderer.FolkRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Modelo 3D compartido de comerciantes y viajeros. El delantal, el sombrero y la carga de la espalda se muestran
 * según {@link FolkRenderState}.
 */
public class ComercianteModel extends EntityModel<FolkRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(ComercioCriolloMod.id("comerciante"), "main");

    /** Postura sentada, en radianes: piernas casi horizontales y algo abiertas, manos sobre ellas. */
    private static final float SITTING_LEG_PITCH = -1.41F;
    private static final float SITTING_LEG_YAW = 0.31F;
    private static final float SITTING_ARM_PITCH = -0.63F;

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart apron;
    private final ModelPart vendorHat;
    private final ModelPart vendorBasket;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public ComercianteModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.vendorHat = this.head.getChild("vendor_hat");
        this.apron = root.getChild("apron");
        this.vendorBasket = root.getChild("vendor_basket");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 9.0F, 8.0F)
                        .texOffs(24, 0).addBox(-1.0F, -3.0F, -6.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("vendor_hat",
                CubeListBuilder.create()
                        .texOffs(0, 38).addBox(-7.0F, -9.5F, -7.0F, 14.0F, 1.5F, 14.0F)
                        .texOffs(32, 0).addBox(-4.0F, -12.0F, -4.0F, 8.0F, 2.5F, 8.0F),
                PartPose.ZERO);

        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 17).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        root.addOrReplaceChild("apron",
                CubeListBuilder.create().texOffs(0, 54).addBox(-3.5F, 1.0F, -3.6F, 7.0F, 10.0F, 0.8F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        root.addOrReplaceChild("vendor_basket",
                CubeListBuilder.create().texOffs(16, 54).addBox(-3.5F, 1.0F, 3.0F, 7.0F, 8.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        CubeListBuilder arm = CubeListBuilder.create().texOffs(44, 29).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 11.0F, 4.0F);
        root.addOrReplaceChild("right_arm", arm, PartPose.offset(-6.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", arm, PartPose.offset(6.0F, 2.0F, 0.0F));

        CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 17).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F);
        root.addOrReplaceChild("right_leg", leg, PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", leg, PartPose.offset(2.0F, 12.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 80);
    }

    @Override
    public void setupAnim(FolkRenderState state) {
        super.setupAnim(state);
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD;

        this.apron.visible = state.hasApron;
        this.vendorHat.visible = state.hasHat;
        this.vendorBasket.visible = state.hasPack;

        if (state.isSitting) {
            this.rightLeg.xRot = SITTING_LEG_PITCH;
            this.leftLeg.xRot = SITTING_LEG_PITCH;
            this.rightLeg.yRot = SITTING_LEG_YAW;
            this.leftLeg.yRot = -SITTING_LEG_YAW;
            this.rightArm.xRot = SITTING_ARM_PITCH;
            this.leftArm.xRot = SITTING_ARM_PITCH;
            breathe(state);
            return;
        }

        float swing = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.1F * state.walkAnimationSpeed;
        this.rightLeg.xRot = swing;
        this.leftLeg.xRot = -swing;
        this.rightArm.xRot = -swing * 0.7F;
        this.leftArm.xRot = swing * 0.7F;
        float bob = (1.0F - Mth.cos(state.walkAnimationPos * 1.3324F)) * 0.4F * Math.min(1.0F, state.walkAnimationSpeed);
        for (ModelPart part : new ModelPart[] {head, body, apron, vendorBasket, rightArm, leftArm}) {
            part.y += bob;
        }
        breathe(state);
        offer(state);
    }

    private void breathe(FolkRenderState state) {
        float breath = Mth.sin(state.idleTicks * 0.07F);
        this.rightArm.zRot += 0.05F + breath * 0.03F;
        this.leftArm.zRot -= 0.05F + breath * 0.03F;
        this.head.y += breath * 0.12F;
        this.vendorBasket.zRot += breath * 0.012F;
    }

    /** Parado, ofrece la mercancía: extiende la mano y asiente mientras habla. */
    private void offer(FolkRenderState state) {
        float still = 1.0F - Math.min(1.0F, state.walkAnimationSpeed);
        float talk = IdleMotion.window(state.idleTicks, 260.0F, 70.0F, 12.0F) * still;
        this.rightArm.xRot -= talk * (1.0F + Mth.sin(state.ageInTicks * 0.35F) * 0.12F);
        this.rightArm.yRot -= talk * 0.25F;
        this.head.xRot += Mth.sin(state.ageInTicks * 0.5F) * 0.08F * talk;
        // En otro momento mira a los lados por si llega alguien
        float glance = IdleMotion.window(state.idleTicks + 130.0F, 260.0F, 60.0F, 10.0F) * still;
        this.head.yRot += Mth.sin(state.idleTicks * 0.1F) * 0.35F * glance;
    }
}
