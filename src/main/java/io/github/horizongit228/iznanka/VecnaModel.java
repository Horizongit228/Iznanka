package io.github.horizongit228.iznanka;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.math.MathHelper;

/** Original block-model adaptation of the season-four prosthetic silhouette. */
public final class VecnaModel extends BipedEntityModel<VecnaEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Iznanka.id("vecna"), "main");
    private final ModelPart claw, finger0, finger1, finger2, finger3, thumb;
    private final ModelPart neckVine, shoulderVine, spineVine, ribVine, backTendrilLeft, backTendrilRight;
    public VecnaModel(ModelPart root) {
        super(root);
        claw = leftArm.getChild("claw");
        finger0=claw.getChild("finger0"); finger1=claw.getChild("finger1");
        finger2=claw.getChild("finger2"); finger3=claw.getChild("finger3");
        thumb=claw.getChild("thumb");
        neckVine=head.getChild("neck_vine"); shoulderVine=body.getChild("shoulder_vine");
        spineVine=body.getChild("spine_vine"); ribVine=body.getChild("rib_vine");
        backTendrilLeft=body.getChild("back_tendril_left"); backTendrilRight=body.getChild("back_tendril_right");
    }
    private static ModelPartBuilder box(int u,int v,float x,float y,float z,float w,float h,float d) {
        return ModelPartBuilder.create().uv(u,v).cuboid(x,y,z,w,h,d);
    }
    public static TexturedModelData modelData() {
        ModelData data=new ModelData();
        ModelPartData root=data.getRoot();
        // Slightly elongated, hairless head; recessed facial features live in the custom UV atlas.
        ModelPartData head=root.addChild("head", box(0,0,-3.5f,-9,-3.5f,7,9,7),ModelTransform.pivot(0,-7,0));
        head.addChild("jaw", box(30,0,-2.5f,-3.5f,-3.8f,5,3,5),ModelTransform.NONE);
        head.addChild("neck_vine", box(52,0,-0.5f,0,-0.5f,1,7,1),ModelTransform.of(3,-2,2,0.12f,0,0.20f));
        head.addChild("temple", box(58,0,-0.5f,-2,-0.5f,1,6,1),ModelTransform.of(-3.3f,-6,1,0,0,-0.22f));
        // Asymmetrical bony brow, hollow cheeks, and a twisted temple root.
        head.addChild("brow_left",box(52,0,-0.5f,-0.5f,-0.5f,3,1,1),ModelTransform.of(0.3f,-6.5f,-3.6f,0,0,-0.22f));
        head.addChild("brow_right",box(58,0,-2.5f,-0.5f,-0.5f,3,1,1),ModelTransform.of(-0.2f,-6.4f,-3.6f,0,0,0.20f));
        head.addChild("cheek_left",box(70,0,-0.5f,0,-0.5f,1,3,1),ModelTransform.of(2.8f,-4.5f,-3.6f,0,0,0.28f));
        head.addChild("temple_root",box(80,0,-0.5f,0,-0.5f,2,5,2),ModelTransform.of(2.8f,-8.4f,1.3f,0.25f,0,-0.18f));
        root.addChild("hat",ModelPartBuilder.create(),ModelTransform.pivot(0,-7,0));
        ModelPartData body=root.addChild("body",box(0,20,-4,-5,-2.5f,8,12,5),ModelTransform.NONE);
        body.addChild("pelvis",box(28,20,-3.5f,0,-2,7,4,4),ModelTransform.pivot(0,6,0));
        body.addChild("neck",box(52,12,-2,-3,-1.5f,4,4,3),ModelTransform.pivot(0,-5,0));
        body.addChild("shoulder_vine",box(70,0,-1,0,-1,2,9,2),ModelTransform.of(3,-5,1.8f,0.10f,0,-0.55f));
        body.addChild("spine_vine",box(80,0,-1,0,-1,2,14,2),ModelTransform.of(0,-5,2.4f,0.10f,0,0.07f));
        body.addChild("rib_vine",box(92,0,-0.5f,0,-0.5f,1,10,1),ModelTransform.of(-3,-3,-2.7f,0,0,-0.55f));
        body.addChild("rib2",box(98,0,-0.5f,0,-0.5f,1,7,1),ModelTransform.of(2,0,-2.6f,0,0,0.5f));
        ModelPartData backL=body.addChild("back_tendril_left",box(80,0,-0.8f,0,-0.8f,2,8,2),ModelTransform.of(2.5f,-4,2.4f,-0.55f,0,-0.38f));
        backL.addChild("bend",box(92,0,-0.5f,0,-0.5f,1,6,1),ModelTransform.of(0,7,0,0.52f,0,0.35f));
        ModelPartData backR=body.addChild("back_tendril_right",box(70,0,-0.8f,0,-0.8f,2,7,2),ModelTransform.of(-2.6f,-3,2.4f,-0.4f,0,0.52f));
        backR.addChild("bend",box(98,0,-0.5f,0,-0.5f,1,5,1),ModelTransform.of(0,6,0,0.55f,0,-0.4f));
        for (int i=0;i<3;i++) {
            body.addChild("rib_left_"+i,box(92,0,0,0,-0.5f,3,1,1),ModelTransform.of(-3.7f,-3+i*2.7f,-2.7f,0,0,0.18f));
            body.addChild("rib_right_"+i,box(98,0,-3,0,-0.5f,3,1,1),ModelTransform.of(3.7f,-3+i*2.7f,-2.7f,0,0,-0.18f));
        }
        ModelPartData right=root.addChild("right_arm",box(0,40,-2,-2,-2,4,9,4),ModelTransform.pivot(-5,-3,0));
        right.addChild("forearm",box(18,40,-1.5f,0,-1.5f,3,8,3),ModelTransform.pivot(0,7,0));
        right.addChild("hand",box(32,40,-1.5f,0,-1.5f,3,3,3),ModelTransform.pivot(0,14,0));
        ModelPartData left=root.addChild("left_arm",box(46,40,-2,-2,-2,4,9,4),ModelTransform.pivot(5,-3,0));
        left.addChild("forearm",box(64,40,-2,0,-2,4,8,4),ModelTransform.pivot(0,7,0));
        left.addChild("arm_vine",box(82,40,-0.5f,0,-0.5f,1,10,1),ModelTransform.of(1.7f,3,1.6f,0,0,-0.12f));
        ModelPartData claw=left.addChild("claw",box(0,60,-2.5f,0,-2,5,4,4),ModelTransform.pivot(0,14,0));
        for (int i=0;i<4;i++) {
            float length=i==1||i==2?7:5;
            ModelPartData finger=claw.addChild("finger"+i,box(20+i*10,60,-0.5f,0,-0.5f,1,length,1),
                ModelTransform.of(-1.9f+i*1.25f,3.8f,-0.3f,-0.15f,0,(i-1.5f)*0.13f));
            finger.addChild("tip",box(60+i*6,60,-0.45f,0,-0.45f,1,2,1),ModelTransform.of(0,length-0.1f,0,0.4f,0,0));
        }
        claw.addChild("thumb",box(88,60,-0.5f,0,-0.5f,1,5,1),ModelTransform.of(-2.2f,1.8f,-1.0f,-0.30f,0,0.9f));
        ModelPartData rightLeg=root.addChild("right_leg",box(0,80,-1.8f,0,-2,4,9,4),ModelTransform.pivot(-2,9,0));
        rightLeg.addChild("shin",box(18,80,-1.5f,0,-1.5f,3,6,3),ModelTransform.pivot(0,9,0));
        rightLeg.addChild("foot",box(32,80,-1.5f,0,-3,3,2,5),ModelTransform.pivot(0,13,0));
        ModelPartData leftLeg=root.addChild("left_leg",box(48,80,-2.2f,0,-2,4,9,4),ModelTransform.pivot(2,9,0));
        leftLeg.addChild("shin",box(66,80,-1.5f,0,-1.5f,3,6,3),ModelTransform.pivot(0,9,0));
        leftLeg.addChild("foot",box(80,80,-1.5f,0,-3,3,2,5),ModelTransform.pivot(0,13,0));
        leftLeg.addChild("leg_vine",box(98,80,-0.5f,0,-0.5f,1,12,1),ModelTransform.of(1.5f,1,1.4f,0,0,-0.07f));
        return TexturedModelData.of(data,128,128);
    }
    @Override public void setAngles(VecnaEntity e,float limbAngle,float limbDistance,float age,float headYaw,float headPitch) {
        super.setAngles(e,limbAngle,limbDistance,age,headYaw,headPitch);
        // Biped animation may overwrite hat and arm pivots; restore our proportions.
        head.pivotY=-7; hat.pivotY=-7;
        rightArm.pivotX=-5; rightArm.pivotY=-3;
        leftArm.pivotX=5; leftArm.pivotY=-3;
        rightLeg.pivotX=-2; rightLeg.pivotY=9;
        leftLeg.pivotX=2; leftLeg.pivotY=9;
        float breath=MathHelper.sin(age*0.085f);
        neckVine.roll=0.20f+breath*0.07f;
        shoulderVine.roll=-0.55f+MathHelper.sin(age*0.12f)*0.07f;
        spineVine.roll=0.07f+MathHelper.sin(age*0.1f+1)*0.06f;
        ribVine.roll=-0.55f+breath*0.04f;
        backTendrilLeft.pitch=-0.55f+MathHelper.sin(age*0.09f)*0.12f;
        backTendrilRight.pitch=-0.4f+MathHelper.sin(age*0.09f+1.6f)*0.12f;
        boolean casting=e.isCasting();
        backTendrilLeft.roll=-0.38f; backTendrilRight.roll=0.52f;
        if (casting) {
            leftArm.pitch=-1.60f+MathHelper.sin(age*0.16f)*0.08f;
            leftArm.yaw=-0.14f; leftArm.roll=-0.20f;
            backTendrilLeft.roll=-0.62f; backTendrilRight.roll=0.68f;
            rightArm.pitch=-0.30f; head.pitch+=0.12f;
        }
        claw.pitch=casting?-0.22f:0.12f;
        finger0.pitch=finger1.pitch=finger2.pitch=finger3.pitch=casting?-0.12f+breath*0.07f:0.26f+breath*0.06f;
        thumb.roll=casting?1.05f:0.9f;
    }
}
