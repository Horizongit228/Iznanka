package io.github.horizongit228.iznanka;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.math.MathHelper;

/** Thin asymmetric anatomy, articulated hands, ridged roots and subtle facial geometry. */
public final class VecnaModel extends BipedEntityModel<VecnaEntity> {
    public static final EntityModelLayer LAYER=new EntityModelLayer(Iznanka.id("vecna"),"main");
    private final ModelPart jaw,leftHand,rightFore,leftFore,rootL,rootR,rightShin,leftShin;
    private final ModelPart[] roots=new ModelPart[4];
    private final ModelPart[] tendrils=new ModelPart[8];
    private final ModelPart[] tendrilTips=new ModelPart[8];
    private final ModelPart[] fingers=new ModelPart[5];
    public VecnaModel(ModelPart root){
        super(root);
        jaw=head.getChild("jaw"); leftFore=leftArm.getChild("forearm");rightFore=rightArm.getChild("forearm");
        leftHand=leftFore.getChild("hand");rootL=body.getChild("root_l");rootR=body.getChild("root_r");
        rightShin=rightLeg.getChild("shin");leftShin=leftLeg.getChild("shin");
        for(int i=0;i<5;i++)fingers[i]=leftHand.getChild("finger_"+i);
        for(int i=0;i<4;i++)roots[i]=body.getChild("extra_root_"+i);
        for(int i=0;i<8;i++){tendrils[i]=body.getChild("suspended_root_"+i);tendrilTips[i]=tendrils[i].getChild("tip");}
    }
    private static ModelPartBuilder b(int u,int v,float x,float y,float z,float w,float h,float d){return ModelPartBuilder.create().uv(u,v).cuboid(x,y,z,w,h,d);}
    public static TexturedModelData modelData(){
        ModelData data=new ModelData();ModelPartData root=data.getRoot();
        ModelPartData head=root.addChild("head",b(0,0,-3,-8,-3,6,8,6),ModelTransform.pivot(0,-7,0));
        head.addChild("scalp",b(26,0,-2.5f,-1.4f,-2.5f,5,2,5),ModelTransform.pivot(0,-8,0));
        head.addChild("crown",b(86,0,-2,-1,-2,4,2,4),ModelTransform.pivot(0,-9,0));
        head.addChild("jaw",b(48,0,-2,-0.5f,-2,4,3,4),ModelTransform.pivot(0,-2.0f,-0.15f));
        // Roots frame the skull without covering the eyes or drawing a cartoon mouth.
        for(int side:new int[]{-1,1}){
            String key=side<0?"r":"l";
            head.addChild("temple_"+key,b(102,0,-0.6f,0,-0.4f,1.2f,5,0.8f),ModelTransform.of(side*2.7f,-7.2f,-1.8f,0.10f,side*0.10f,side*0.10f));
            head.addChild("cheek_"+key,b(58,86,-0.45f,0,-0.4f,0.9f,4,0.8f),ModelTransform.of(side*2.65f,-3.6f,-2.5f,0.05f,0,-side*0.52f));
            head.addChild("jaw_root_"+key,b(58,86,-0.45f,0,-0.45f,0.9f,5,0.9f),ModelTransform.of(side*1.9f,-1.2f,-1.8f,-0.28f,0,side*0.36f));
            head.addChild("neck_root_"+key,b(6,86,-0.7f,0,-0.7f,1.4f,8,1.4f),ModelTransform.of(side*2.1f,-2.8f,1.9f,0.25f,0,-side*0.14f));
        }
        root.addChild("hat",ModelPartBuilder.create(),ModelTransform.pivot(0,-7,0));
        ModelPartData torso=root.addChild("body",b(0,22,-4,-5,-2.5f,8,10,5),ModelTransform.NONE);
        torso.addChild("neck",b(68,0,-1.5f,-3,-1.5f,3,4,3),ModelTransform.pivot(0,-5,0));
        torso.addChild("abdomen",b(52,22,-2.5f,0,-2,5,6,4),ModelTransform.pivot(0,3.8f,0));
        torso.addChild("pelvis",b(30,22,-3,0,-2,6,5,4),ModelTransform.pivot(0,6,0));
        for(int i=0;i<3;i++){
            torso.addChild("rib_r"+i,b(30,86,-3,0,-.5f,3,1,1),ModelTransform.of(0,-3+i*2.15f,-2.5f,0,0,-.17f));
            torso.addChild("rib_l"+i,b(30,86,0,0,-.5f,3,1,1),ModelTransform.of(.1f,-3+i*2.15f,-2.5f,0,0,.17f));
        }
        torso.addChild("sternum",b(0,86,-.5f,0,-.5f,1,10,1),ModelTransform.of(1,-5,-2.8f,.05f,0,.13f));
        ModelPartData lroot=torso.addChild("root_l",b(6,86,-1,0,-1,2,8,2),ModelTransform.of(3,-4,2.1f,-.5f,0,-.32f));
        lroot.addChild("tail",b(0,86,-.5f,0,-.5f,1,9,1),ModelTransform.of(0,7.5f,0,.45f,0,.38f));
        ModelPartData rroot=torso.addChild("root_r",b(6,86,-1,0,-1,2,8,2),ModelTransform.of(-3,-3,2.1f,-.3f,0,.34f));
        rroot.addChild("tail",b(0,86,-.5f,0,-.5f,1,9,1),ModelTransform.of(0,7.5f,0,.52f,0,-.3f));
        torso.addChild("spine",b(0,86,-.5f,0,-.5f,1,13,1),ModelTransform.of(-.5f,-5,2.6f,.06f,0,-.04f));
        for(int i=0;i<4;i++){
            float side=i%2==0?1:-1;
            ModelPartData branch=torso.addChild("extra_root_"+i,b(0,86,-0.5f,0,-0.5f,1,8,1),ModelTransform.of(side*(2+i/2f),-4+i,2.4f,-0.4f,0,side*(0.3f+i*0.08f)));
            branch.addChild("end",b(0,86,-0.4f,0,-0.4f,0.8f,6,0.8f),ModelTransform.of(0,7.5f,0,0.5f,0,-side*0.36f));
        }
        // Eight long articulated hive strands fan out during the psychic attack.
        for(int i=0;i<8;i++){
            float side=i%2==0?1:-1;
            int level=i/2;
            ModelPartData strand=torso.addChild("suspended_root_"+i,b(40,86,-0.85f,0,-0.85f,1.7f,15,1.7f),ModelTransform.of(side*2.4f,-4+level*3,2.3f,-0.24f,0,side*0.32f));
            ModelPartData tip=strand.addChild("tip",b(50,86,-0.5f,0,-0.5f,1,12,1),ModelTransform.of(0,14.4f,0,0.35f,0,side*0.27f));
            tip.addChild("end",b(58,86,-0.3f,0,-0.3f,0.6f,7,0.6f),ModelTransform.of(0,11.6f,0,0.15f,0,-side*0.22f));
        }
        ModelPartData ra=root.addChild("right_arm",b(0,42,-1.5f,-1,-1.5f,3,9,3),ModelTransform.pivot(-4.9f,-3.5f,0));
        ModelPartData rf=ra.addChild("forearm",b(15,42,-1.5f,0,-1.5f,3,8,3),ModelTransform.pivot(0,7.4f,0));
        rf.addChild("hand",b(30,42,-1.5f,0,-1.5f,3,3,3),ModelTransform.pivot(0,7.4f,0));
        ModelPartData la=root.addChild("left_arm",b(45,42,-2,-1,-2,4,9,4),ModelTransform.pivot(5.1f,-3.5f,0));
        ModelPartData lf=la.addChild("forearm",b(65,42,-2,0,-1.5f,4,8,3),ModelTransform.pivot(0,7.4f,0));
        lf.addChild("arm_root",b(0,86,-.5f,0,-.5f,1,8,1),ModelTransform.of(1.7f,0,1.3f,0,0,-.08f));
        ModelPartData hand=lf.addChild("hand",b(83,42,-2,0,-1.5f,4,4,3),ModelTransform.pivot(0,7.5f,0));
        for(int i=0;i<5;i++){
            float len=i==1||i==2?7:5.5f;
            ModelPartData finger=hand.addChild("finger_"+i,b(18,86,-.45f,0,-.45f,1,6,1),ModelTransform.of(i==4?-2.1f:-1.55f+i*1.05f,i==4?1.5f:3.6f,i==4?-1:0,-.18f,0,i==4?.8f:(i-1.5f)*.16f));
            finger.addChild("tip",b(24,86,-.4f,0,-.4f,1,3,1),ModelTransform.of(0,5.7f,0,.28f,0,0));
        }
        for(int side:new int[]{-1,1}){
            ModelPartData arm=side<0?ra:la;
            arm.addChild("shoulder_mass",b(84,20,-2.5f,-2.6f,-2.4f,5,4,5),ModelTransform.of(side*0.45f,0,0,0,0,side*0.1f));
            for(int i=0;i<4;i++){
                ModelPartData thorn=arm.addChild("shoulder_thorn_"+i,b(104,20,-0.8f,-4,-0.8f,1.6f,5,1.6f),ModelTransform.of(side*(1.3f+(i%2)*0.9f),-1.6f,-1.7f+i*1.1f,0.16f+i*0.12f,0,side*(0.30f+i*0.15f)));
                thorn.addChild("point",b(112,20,-0.45f,-2.8f,-0.45f,0.9f,3,0.9f),ModelTransform.of(0,-3.7f,0,-0.35f,0,-side*0.30f));
            }
            arm.addChild("tendon",b(58,86,-0.45f,0,-0.45f,0.9f,8,0.9f),ModelTransform.of(side*1.3f,0,-1.5f,0,0,-side*0.1f));
        }
        ModelPartData rl=root.addChild("right_leg",b(0,64,-1.5f,0,-2,3,9,4),ModelTransform.pivot(-1.85f,9,0));
        ModelPartData rs=rl.addChild("shin",b(16,64,-1.5f,0,-1.5f,3,6,3),ModelTransform.pivot(0,8.5f,0));
        rs.addChild("foot",b(31,64,-1.5f,0,-3,3,2,5),ModelTransform.pivot(0,5.4f,0));
        ModelPartData ll=root.addChild("left_leg",b(50,64,-1.5f,0,-2,3,9,4),ModelTransform.pivot(1.85f,9,0));
        ModelPartData ls=ll.addChild("shin",b(66,64,-1.5f,0,-1.5f,3,6,3),ModelTransform.pivot(0,8.5f,0));
        ls.addChild("foot",b(81,64,-1.5f,0,-3,3,2,5),ModelTransform.pivot(0,5.4f,0));
        ll.addChild("leg_root",b(0,86,-.5f,0,-.5f,1,12,1),ModelTransform.of(1.35f,0,1.5f,0,0,-.04f));
        return TexturedModelData.of(data,128,128);
    }
    @Override public void setAngles(VecnaEntity entity,float limb,float amount,float age,float yaw,float pitch){
        super.setAngles(entity,limb,amount,age,yaw,pitch);
        head.pivotY=-7;hat.pivotY=-7;body.pivotY=0;
        rightArm.pivotX=-4.9f;rightArm.pivotY=-3.5f;leftArm.pivotX=5.1f;leftArm.pivotY=-3.5f;
        rightLeg.pivotX=-1.85f;leftLeg.pivotX=1.85f;rightLeg.pivotY=leftLeg.pivotY=9;
        float breath=MathHelper.sin(age*.075f),step=MathHelper.cos(limb*.6662f)*amount;
        body.pitch=.035f+breath*.017f; head.roll=MathHelper.sin(age*.042f)*.045f;
        rightArm.pitch=step*.55f-.12f;leftArm.pitch=-step*.45f-.09f;
        rightArm.roll=.09f;leftArm.roll=-.13f;rightArm.yaw=0;leftArm.yaw=0;
        rightFore.pitch=-.17f;leftFore.pitch=-.13f;
        rightShin.pitch=Math.max(0,-step)*.45f;leftShin.pitch=Math.max(0,step)*.45f;
        rootL.pitch=-.50f+breath*.09f;rootR.pitch=-.3f+MathHelper.sin(age*.09f+1)*.07f;
        rootL.roll=-.32f;rootR.roll=.34f;
        jaw.pitch=breath*.025f;
        boolean casting=entity.isCasting();
        float castBlend=casting?1f:0f;
        for(int i=0;i<8;i++){
            float side=i%2==0?1:-1;
            int level=i/2;
            tendrils[i].visible=casting;
            tendrils[i].pitch=-0.35f+MathHelper.sin(age*0.09f+i)*0.15f;
            tendrils[i].roll=side*(2.18f-level*0.54f+MathHelper.sin(age*0.07f+i)*0.12f);
            tendrilTips[i].roll=side*(0.18f+MathHelper.sin(age*0.11f+i)*0.17f);
            tendrilTips[i].pitch=0.25f+MathHelper.sin(age*0.08f+i)*0.15f;
        }
        for(int i=0;i<roots.length;i++){roots[i].pitch=-0.4f+MathHelper.sin(age*0.10f+i)*0.13f-castBlend*0.18f; roots[i].roll=(i%2==0?1:-1)*(0.35f+castBlend*0.22f);}
        leftArm.pitch=MathHelper.lerp(castBlend,leftArm.pitch,-1.42f);
        if(casting){leftArm.pitch=-1.42f;leftArm.yaw=-.13f;leftArm.roll=-.42f;leftFore.pitch=-.25f;rightArm.pitch=-.48f;rightArm.roll=.58f;rootL.roll=-.58f;rootR.roll=.6f;jaw.pitch=.08f;head.pitch+=.08f;}
        leftHand.pitch=casting?-.20f:.12f;
        for(int i=0;i<5;i++)fingers[i].pitch=(casting?-.05f:.25f)+MathHelper.sin(age*.1f+i)*.07f;
    }
}
