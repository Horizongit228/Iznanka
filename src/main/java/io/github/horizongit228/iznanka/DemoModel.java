package io.github.horizongit228.iznanka;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.math.MathHelper;
import java.util.*;

public final class DemoModel extends SinglePartEntityModel<DemoEntity>{
    public static final EntityModelLayer[] LAYERS={new EntityModelLayer(Iznanka.id("demogorgon"),"main"),new EntityModelLayer(Iznanka.id("demodog"),"main"),new EntityModelLayer(Iznanka.id("demobat"),"main")};
    private final ModelPart root;
    private final Map<String,ModelPart> parts=new HashMap<>();
    private final int kind;
    public DemoModel(ModelPart root,int kind){this.root=root;this.kind=kind;collect(root);}
    private void collect(ModelPart p){
        // Names are resolved explicitly against the generated hierarchy below.
        for(String[] pair:hierarchy(kind)){
            ModelPart parent=pair[1].equals("root")?root:parts.get(pair[1]);
            parts.put(pair[0],parent.getChild(pair[0]));
        }
    }
    private static String[][] hierarchy(int kind){return switch(kind){
        case 0 -> new String[][]{{"torso","root"},{"waist","torso"},{"pelvis","waist"},{"rib0_-1","torso"},{"rib0_1","torso"},{"rib1_-1","torso"},{"rib1_1","torso"},{"rib2_-1","torso"},{"rib2_1","torso"},{"rib3_-1","torso"},{"rib3_1","torso"},{"neck","torso"},{"head","neck"},{"mouth","head"},{"petal0","head"},{"petal0tip","petal0"},{"petal0tooth0","petal0"},{"petal0tooth1","petal0"},{"petal0tooth2","petal0"},{"petal1","head"},{"petal1tip","petal1"},{"petal1tooth0","petal1"},{"petal1tooth1","petal1"},{"petal1tooth2","petal1"},{"petal2","head"},{"petal2tip","petal2"},{"petal2tooth0","petal2"},{"petal2tooth1","petal2"},{"petal2tooth2","petal2"},{"petal3","head"},{"petal3tip","petal3"},{"petal3tooth0","petal3"},{"petal3tooth1","petal3"},{"petal3tooth2","petal3"},{"petal4","head"},{"petal4tip","petal4"},{"petal4tooth0","petal4"},{"petal4tooth1","petal4"},{"petal4tooth2","petal4"},{"armr","torso"},{"forer","armr"},{"handr","forer"},{"clawr0","handr"},{"clawr1","handr"},{"clawr2","handr"},{"clawr3","handr"},{"legr","pelvis"},{"shinr","legr"},{"footr","shinr"},{"arml","torso"},{"forel","arml"},{"handl","forel"},{"clawl0","handl"},{"clawl1","handl"},{"clawl2","handl"},{"clawl3","handl"},{"legl","pelvis"},{"shinl","legl"},{"footl","shinl"}};
        case 1 -> new String[][]{{"torso","root"},{"shoulders","torso"},{"head","torso"},{"mouth","head"},{"petal0","head"},{"petal0tip","petal0"},{"petal0tooth0","petal0"},{"petal0tooth1","petal0"},{"petal1","head"},{"petal1tip","petal1"},{"petal1tooth0","petal1"},{"petal1tooth1","petal1"},{"petal2","head"},{"petal2tip","petal2"},{"petal2tooth0","petal2"},{"petal2tooth1","petal2"},{"petal3","head"},{"petal3tip","petal3"},{"petal3tooth0","petal3"},{"petal3tooth1","petal3"},{"petal4","head"},{"petal4tip","petal4"},{"petal4tooth0","petal4"},{"petal4tooth1","petal4"},{"legrf","torso"},{"legrfshin","legrf"},{"legrfpaw","legrfshin"},{"legrb","torso"},{"legrbshin","legrb"},{"legrbpaw","legrbshin"},{"leglf","torso"},{"leglfshin","leglf"},{"leglfpaw","leglfshin"},{"leglb","torso"},{"leglbshin","leglb"},{"leglbpaw","leglbshin"},{"tail","torso"},{"tailtip","tail"},{"spine0","torso"},{"spine1","torso"},{"spine2","torso"},{"spine3","torso"},{"spine4","torso"}};
        case 2 -> new String[][]{{"torso","root"},{"head","torso"},{"mouth","head"},{"petal0","head"},{"petal0tip","petal0"},{"petal1","head"},{"petal1tip","petal1"},{"petal2","head"},{"petal2tip","petal2"},{"petal3","head"},{"petal3tip","petal3"},{"petal4","head"},{"petal4tip","petal4"},{"wingr","torso"},{"wingtipr","wingr"},{"fingerr","wingtipr"},{"legr","torso"},{"clawr","legr"},{"wingl","torso"},{"wingtipl","wingl"},{"fingerl","wingtipl"},{"legl","torso"},{"clawl","legl"},{"tail","torso"},{"tailtip","tail"},{"barb","tailtip"}};
        default -> throw new IllegalArgumentException();
    };}
    @Override public ModelPart getPart(){return root;}
    private ModelPart p(String name){return parts.get(name);}
    public static TexturedModelData modelData(int kind){
        ModelData data=new ModelData();ModelPartData root=data.getRoot();Map<String,ModelPartData> map=new HashMap<>();map.put("root",root);
        switch(kind){
            case 0 -> {
                map.put("torso",map.get("root").addChild("torso",ModelPartBuilder.create().uv(0,0).cuboid(-5f,-6f,-3f,10f,12f,6f),ModelTransform.of(0f,-2f,0f,0f,0f,0f)));
                map.put("waist",map.get("torso").addChild("waist",ModelPartBuilder.create().uv(34,0).cuboid(-3f,0f,-2f,6f,5f,4f),ModelTransform.of(0f,5f,0f,0f,0f,0f)));
                map.put("pelvis",map.get("waist").addChild("pelvis",ModelPartBuilder.create().uv(56,0).cuboid(-4f,-1f,-2f,8f,4f,4f),ModelTransform.of(0f,4f,0f,0f,0f,0f)));
                map.put("rib0_-1",map.get("torso").addChild("rib0_-1",ModelPartBuilder.create().uv(82,0).cuboid(-3f,0f,-0.8f,3f,1f,1f),ModelTransform.of(-2f,-4f,-3f,0f,0f,-0.16f)));
                map.put("rib0_1",map.get("torso").addChild("rib0_1",ModelPartBuilder.create().uv(92,0).cuboid(0f,0f,-0.8f,3f,1f,1f),ModelTransform.of(2f,-4f,-3f,0f,0f,0.16f)));
                map.put("rib1_-1",map.get("torso").addChild("rib1_-1",ModelPartBuilder.create().uv(102,0).cuboid(-3f,0f,-0.8f,3f,1f,1f),ModelTransform.of(-2f,-1.5f,-3f,0f,0f,-0.16f)));
                map.put("rib1_1",map.get("torso").addChild("rib1_1",ModelPartBuilder.create().uv(112,0).cuboid(0f,0f,-0.8f,3f,1f,1f),ModelTransform.of(2f,-1.5f,-3f,0f,0f,0.16f)));
                map.put("rib2_-1",map.get("torso").addChild("rib2_-1",ModelPartBuilder.create().uv(122,0).cuboid(-3f,0f,-0.8f,3f,1f,1f),ModelTransform.of(-2f,1f,-3f,0f,0f,-0.16f)));
                map.put("rib2_1",map.get("torso").addChild("rib2_1",ModelPartBuilder.create().uv(132,0).cuboid(0f,0f,-0.8f,3f,1f,1f),ModelTransform.of(2f,1f,-3f,0f,0f,0.16f)));
                map.put("rib3_-1",map.get("torso").addChild("rib3_-1",ModelPartBuilder.create().uv(142,0).cuboid(-3f,0f,-0.8f,3f,1f,1f),ModelTransform.of(-2f,3.5f,-3f,0f,0f,-0.16f)));
                map.put("rib3_1",map.get("torso").addChild("rib3_1",ModelPartBuilder.create().uv(152,0).cuboid(0f,0f,-0.8f,3f,1f,1f),ModelTransform.of(2f,3.5f,-3f,0f,0f,0.16f)));
                map.put("neck",map.get("torso").addChild("neck",ModelPartBuilder.create().uv(162,0).cuboid(-2f,-3f,-2f,4f,4f,4f),ModelTransform.of(0f,-6f,0f,0f,0f,0f)));
                map.put("head",map.get("neck").addChild("head",ModelPartBuilder.create().uv(180,0).cuboid(-3f,-4f,-3f,6f,6f,5f),ModelTransform.of(0f,-3f,0f,0f,0f,0f)));
                map.put("mouth",map.get("head").addChild("mouth",ModelPartBuilder.create().uv(204,0).cuboid(-2f,-2f,-1f,4f,4f,1f),ModelTransform.of(0f,-1f,-3f,0f,0f,0f)));
                map.put("petal0",map.get("head").addChild("petal0",ModelPartBuilder.create().uv(216,0).cuboid(-2.2f,-6f,-0.6f,4.4f,6f,1.2f),ModelTransform.of(0f,-1f,-3f,0f,0f,0f)));
                map.put("petal0tip",map.get("petal0").addChild("petal0tip",ModelPartBuilder.create().uv(232,0).cuboid(-1.25f,-2.8f,-0.4f,2.5f,3f,0.8f),ModelTransform.of(0f,-5.7f,0f,0.22f,0f,0f)));
                map.put("petal0tooth0",map.get("petal0").addChild("petal0tooth0",ModelPartBuilder.create().uv(242,0).cuboid(-0.35f,-0.3f,-1f,0.7f,1f,1.4f),ModelTransform.of(-1.5f,-3.6f,-0.9f,0f,0f,0f)));
                map.put("petal0tooth1",map.get("petal0").addChild("petal0tooth1",ModelPartBuilder.create().uv(0,20).cuboid(-0.35f,-0.3f,-1f,0.7f,1f,1.4f),ModelTransform.of(0f,-3.6f,-0.9f,0f,0f,0f)));
                map.put("petal0tooth2",map.get("petal0").addChild("petal0tooth2",ModelPartBuilder.create().uv(8,20).cuboid(-0.35f,-0.3f,-1f,0.7f,1f,1.4f),ModelTransform.of(1.5f,-3.6f,-0.9f,0f,0f,0f)));
                map.put("petal1",map.get("head").addChild("petal1",ModelPartBuilder.create().uv(16,20).cuboid(-2.2f,-6f,-0.6f,4.4f,6f,1.2f),ModelTransform.of(0f,-1f,-3f,0f,0f,1.25664f)));
                map.put("petal1tip",map.get("petal1").addChild("petal1tip",ModelPartBuilder.create().uv(32,20).cuboid(-1.25f,-2.8f,-0.4f,2.5f,3f,0.8f),ModelTransform.of(0f,-5.7f,0f,0.22f,0f,0f)));
                map.put("petal1tooth0",map.get("petal1").addChild("petal1tooth0",ModelPartBuilder.create().uv(42,20).cuboid(-0.35f,-0.3f,-1f,0.7f,1f,1.4f),ModelTransform.of(-1.5f,-3.6f,-0.9f,0f,0f,0f)));
                map.put("petal1tooth1",map.get("petal1").addChild("petal1tooth1",ModelPartBuilder.create().uv(50,20).cuboid(-0.35f,-0.3f,-1f,0.7f,1f,1.4f),ModelTransform.of(0f,-3.6f,-0.9f,0f,0f,0f)));
                map.put("petal1tooth2",map.get("petal1").addChild("petal1tooth2",ModelPartBuilder.create().uv(58,20).cuboid(-0.35f,-0.3f,-1f,0.7f,1f,1.4f),ModelTransform.of(1.5f,-3.6f,-0.9f,0f,0f,0f)));
                map.put("petal2",map.get("head").addChild("petal2",ModelPartBuilder.create().uv(66,20).cuboid(-2.2f,-6f,-0.6f,4.4f,6f,1.2f),ModelTransform.of(0f,-1f,-3f,0f,0f,2.51327f)));
                map.put("petal2tip",map.get("petal2").addChild("petal2tip",ModelPartBuilder.create().uv(82,20).cuboid(-1.25f,-2.8f,-0.4f,2.5f,3f,0.8f),ModelTransform.of(0f,-5.7f,0f,0.22f,0f,0f)));
                map.put("petal2tooth0",map.get("petal2").addChild("petal2tooth0",ModelPartBuilder.create().uv(92,20).cuboid(-0.35f,-0.3f,-1f,0.7f,1f,1.4f),ModelTransform.of(-1.5f,-3.6f,-0.9f,0f,0f,0f)));
                map.put("petal2tooth1",map.get("petal2").addChild("petal2tooth1",ModelPartBuilder.create().uv(100,20).cuboid(-0.35f,-0.3f,-1f,0.7f,1f,1.4f),ModelTransform.of(0f,-3.6f,-0.9f,0f,0f,0f)));
                map.put("petal2tooth2",map.get("petal2").addChild("petal2tooth2",ModelPartBuilder.create().uv(108,20).cuboid(-0.35f,-0.3f,-1f,0.7f,1f,1.4f),ModelTransform.of(1.5f,-3.6f,-0.9f,0f,0f,0f)));
                map.put("petal3",map.get("head").addChild("petal3",ModelPartBuilder.create().uv(116,20).cuboid(-2.2f,-6f,-0.6f,4.4f,6f,1.2f),ModelTransform.of(0f,-1f,-3f,0f,0f,3.76991f)));
                map.put("petal3tip",map.get("petal3").addChild("petal3tip",ModelPartBuilder.create().uv(132,20).cuboid(-1.25f,-2.8f,-0.4f,2.5f,3f,0.8f),ModelTransform.of(0f,-5.7f,0f,0.22f,0f,0f)));
                map.put("petal3tooth0",map.get("petal3").addChild("petal3tooth0",ModelPartBuilder.create().uv(142,20).cuboid(-0.35f,-0.3f,-1f,0.7f,1f,1.4f),ModelTransform.of(-1.5f,-3.6f,-0.9f,0f,0f,0f)));
                map.put("petal3tooth1",map.get("petal3").addChild("petal3tooth1",ModelPartBuilder.create().uv(150,20).cuboid(-0.35f,-0.3f,-1f,0.7f,1f,1.4f),ModelTransform.of(0f,-3.6f,-0.9f,0f,0f,0f)));
                map.put("petal3tooth2",map.get("petal3").addChild("petal3tooth2",ModelPartBuilder.create().uv(158,20).cuboid(-0.35f,-0.3f,-1f,0.7f,1f,1.4f),ModelTransform.of(1.5f,-3.6f,-0.9f,0f,0f,0f)));
                map.put("petal4",map.get("head").addChild("petal4",ModelPartBuilder.create().uv(166,20).cuboid(-2.2f,-6f,-0.6f,4.4f,6f,1.2f),ModelTransform.of(0f,-1f,-3f,0f,0f,5.02655f)));
                map.put("petal4tip",map.get("petal4").addChild("petal4tip",ModelPartBuilder.create().uv(182,20).cuboid(-1.25f,-2.8f,-0.4f,2.5f,3f,0.8f),ModelTransform.of(0f,-5.7f,0f,0.22f,0f,0f)));
                map.put("petal4tooth0",map.get("petal4").addChild("petal4tooth0",ModelPartBuilder.create().uv(192,20).cuboid(-0.35f,-0.3f,-1f,0.7f,1f,1.4f),ModelTransform.of(-1.5f,-3.6f,-0.9f,0f,0f,0f)));
                map.put("petal4tooth1",map.get("petal4").addChild("petal4tooth1",ModelPartBuilder.create().uv(200,20).cuboid(-0.35f,-0.3f,-1f,0.7f,1f,1.4f),ModelTransform.of(0f,-3.6f,-0.9f,0f,0f,0f)));
                map.put("petal4tooth2",map.get("petal4").addChild("petal4tooth2",ModelPartBuilder.create().uv(208,20).cuboid(-0.35f,-0.3f,-1f,0.7f,1f,1.4f),ModelTransform.of(1.5f,-3.6f,-0.9f,0f,0f,0f)));
                map.put("armr",map.get("torso").addChild("armr",ModelPartBuilder.create().uv(216,20).cuboid(-1.8f,-1f,-2f,3.6f,9f,4f),ModelTransform.of(-6f,-4f,0f,0f,0f,-0.12f)));
                map.put("forer",map.get("armr").addChild("forer",ModelPartBuilder.create().uv(234,20).cuboid(-1.6f,0f,-1.7f,3.2f,9f,3.4f),ModelTransform.of(0f,8f,0f,0f,0f,0f)));
                map.put("handr",map.get("forer").addChild("handr",ModelPartBuilder.create().uv(0,35).cuboid(-2f,0f,-1.5f,4f,3f,3f),ModelTransform.of(0f,8f,0f,0f,0f,0f)));
                map.put("clawr0",map.get("handr").addChild("clawr0",ModelPartBuilder.create().uv(16,35).cuboid(-0.4f,0f,-0.4f,0.8f,4f,0.8f),ModelTransform.of(-1.5f,2f,0f,0.25f,0f,-0.15f)));
                map.put("clawr1",map.get("handr").addChild("clawr1",ModelPartBuilder.create().uv(22,35).cuboid(-0.4f,0f,-0.4f,0.8f,4f,0.8f),ModelTransform.of(-0.5f,2f,0f,0.25f,0f,-0.05f)));
                map.put("clawr2",map.get("handr").addChild("clawr2",ModelPartBuilder.create().uv(28,35).cuboid(-0.4f,0f,-0.4f,0.8f,4f,0.8f),ModelTransform.of(0.5f,2f,0f,0.25f,0f,0.05f)));
                map.put("clawr3",map.get("handr").addChild("clawr3",ModelPartBuilder.create().uv(34,35).cuboid(-0.4f,0f,-0.4f,0.8f,4f,0.8f),ModelTransform.of(1.5f,2f,0f,0.25f,0f,0.15f)));
                map.put("legr",map.get("pelvis").addChild("legr",ModelPartBuilder.create().uv(40,35).cuboid(-2f,0f,-2f,4f,10f,4f),ModelTransform.of(-2.3f,1f,0f,0f,0f,0f)));
                map.put("shinr",map.get("legr").addChild("shinr",ModelPartBuilder.create().uv(58,35).cuboid(-1.5f,0f,-1.5f,3f,7f,3f),ModelTransform.of(0f,9f,0f,0f,0f,0f)));
                map.put("footr",map.get("shinr").addChild("footr",ModelPartBuilder.create().uv(72,35).cuboid(-1.8f,0f,-4f,3.6f,2f,6f),ModelTransform.of(0f,6f,0f,0f,0f,0f)));
                map.put("arml",map.get("torso").addChild("arml",ModelPartBuilder.create().uv(94,35).cuboid(-1.8f,-1f,-2f,3.6f,9f,4f),ModelTransform.of(6f,-4f,0f,0f,0f,0.12f)));
                map.put("forel",map.get("arml").addChild("forel",ModelPartBuilder.create().uv(112,35).cuboid(-1.6f,0f,-1.7f,3.2f,9f,3.4f),ModelTransform.of(0f,8f,0f,0f,0f,0f)));
                map.put("handl",map.get("forel").addChild("handl",ModelPartBuilder.create().uv(130,35).cuboid(-2f,0f,-1.5f,4f,3f,3f),ModelTransform.of(0f,8f,0f,0f,0f,0f)));
                map.put("clawl0",map.get("handl").addChild("clawl0",ModelPartBuilder.create().uv(146,35).cuboid(-0.4f,0f,-0.4f,0.8f,4f,0.8f),ModelTransform.of(-1.5f,2f,0f,0.25f,0f,-0.15f)));
                map.put("clawl1",map.get("handl").addChild("clawl1",ModelPartBuilder.create().uv(152,35).cuboid(-0.4f,0f,-0.4f,0.8f,4f,0.8f),ModelTransform.of(-0.5f,2f,0f,0.25f,0f,-0.05f)));
                map.put("clawl2",map.get("handl").addChild("clawl2",ModelPartBuilder.create().uv(158,35).cuboid(-0.4f,0f,-0.4f,0.8f,4f,0.8f),ModelTransform.of(0.5f,2f,0f,0.25f,0f,0.05f)));
                map.put("clawl3",map.get("handl").addChild("clawl3",ModelPartBuilder.create().uv(164,35).cuboid(-0.4f,0f,-0.4f,0.8f,4f,0.8f),ModelTransform.of(1.5f,2f,0f,0.25f,0f,0.15f)));
                map.put("legl",map.get("pelvis").addChild("legl",ModelPartBuilder.create().uv(170,35).cuboid(-2f,0f,-2f,4f,10f,4f),ModelTransform.of(2.3f,1f,0f,0f,0f,0f)));
                map.put("shinl",map.get("legl").addChild("shinl",ModelPartBuilder.create().uv(188,35).cuboid(-1.5f,0f,-1.5f,3f,7f,3f),ModelTransform.of(0f,9f,0f,0f,0f,0f)));
                map.put("footl",map.get("shinl").addChild("footl",ModelPartBuilder.create().uv(202,35).cuboid(-1.8f,0f,-4f,3.6f,2f,6f),ModelTransform.of(0f,6f,0f,0f,0f,0f)));
            }
            case 1 -> {
                map.put("torso",map.get("root").addChild("torso",ModelPartBuilder.create().uv(0,0).cuboid(-4f,-3f,-7f,8f,6f,14f),ModelTransform.of(0f,13f,0f,0f,0f,0f)));
                map.put("shoulders",map.get("torso").addChild("shoulders",ModelPartBuilder.create().uv(46,0).cuboid(-4.5f,-3.5f,-3f,9f,7f,6f),ModelTransform.of(0f,-0.5f,-4f,0f,0f,0f)));
                map.put("head",map.get("torso").addChild("head",ModelPartBuilder.create().uv(78,0).cuboid(-3f,-3f,-4f,6f,6f,5f),ModelTransform.of(0f,-1f,-7f,0f,0f,0f)));
                map.put("mouth",map.get("head").addChild("mouth",ModelPartBuilder.create().uv(102,0).cuboid(-2f,-2f,-1f,4f,4f,1f),ModelTransform.of(0f,0f,-4f,0f,0f,0f)));
                map.put("petal0",map.get("head").addChild("petal0",ModelPartBuilder.create().uv(114,0).cuboid(-1.6f,-4f,-0.5f,3.2f,4f,1f),ModelTransform.of(0f,0f,-4f,0f,0f,0f)));
                map.put("petal0tip",map.get("petal0").addChild("petal0tip",ModelPartBuilder.create().uv(126,0).cuboid(-0.9f,-2f,-0.4f,1.8f,2f,0.8f),ModelTransform.of(0f,-3.8f,0f,0.15f,0f,0f)));
                map.put("petal0tooth0",map.get("petal0").addChild("petal0tooth0",ModelPartBuilder.create().uv(134,0).cuboid(-0.3f,0f,-0.6f,0.6f,1f,1f),ModelTransform.of(-0.8f,-2.8f,-0.7f,0f,0f,0f)));
                map.put("petal0tooth1",map.get("petal0").addChild("petal0tooth1",ModelPartBuilder.create().uv(140,0).cuboid(-0.3f,0f,-0.6f,0.6f,1f,1f),ModelTransform.of(0.8f,-2.8f,-0.7f,0f,0f,0f)));
                map.put("petal1",map.get("head").addChild("petal1",ModelPartBuilder.create().uv(146,0).cuboid(-1.6f,-4f,-0.5f,3.2f,4f,1f),ModelTransform.of(0f,0f,-4f,0f,0f,1.25664f)));
                map.put("petal1tip",map.get("petal1").addChild("petal1tip",ModelPartBuilder.create().uv(158,0).cuboid(-0.9f,-2f,-0.4f,1.8f,2f,0.8f),ModelTransform.of(0f,-3.8f,0f,0.15f,0f,0f)));
                map.put("petal1tooth0",map.get("petal1").addChild("petal1tooth0",ModelPartBuilder.create().uv(166,0).cuboid(-0.3f,0f,-0.6f,0.6f,1f,1f),ModelTransform.of(-0.8f,-2.8f,-0.7f,0f,0f,0f)));
                map.put("petal1tooth1",map.get("petal1").addChild("petal1tooth1",ModelPartBuilder.create().uv(172,0).cuboid(-0.3f,0f,-0.6f,0.6f,1f,1f),ModelTransform.of(0.8f,-2.8f,-0.7f,0f,0f,0f)));
                map.put("petal2",map.get("head").addChild("petal2",ModelPartBuilder.create().uv(178,0).cuboid(-1.6f,-4f,-0.5f,3.2f,4f,1f),ModelTransform.of(0f,0f,-4f,0f,0f,2.51327f)));
                map.put("petal2tip",map.get("petal2").addChild("petal2tip",ModelPartBuilder.create().uv(190,0).cuboid(-0.9f,-2f,-0.4f,1.8f,2f,0.8f),ModelTransform.of(0f,-3.8f,0f,0.15f,0f,0f)));
                map.put("petal2tooth0",map.get("petal2").addChild("petal2tooth0",ModelPartBuilder.create().uv(198,0).cuboid(-0.3f,0f,-0.6f,0.6f,1f,1f),ModelTransform.of(-0.8f,-2.8f,-0.7f,0f,0f,0f)));
                map.put("petal2tooth1",map.get("petal2").addChild("petal2tooth1",ModelPartBuilder.create().uv(204,0).cuboid(-0.3f,0f,-0.6f,0.6f,1f,1f),ModelTransform.of(0.8f,-2.8f,-0.7f,0f,0f,0f)));
                map.put("petal3",map.get("head").addChild("petal3",ModelPartBuilder.create().uv(210,0).cuboid(-1.6f,-4f,-0.5f,3.2f,4f,1f),ModelTransform.of(0f,0f,-4f,0f,0f,3.76991f)));
                map.put("petal3tip",map.get("petal3").addChild("petal3tip",ModelPartBuilder.create().uv(222,0).cuboid(-0.9f,-2f,-0.4f,1.8f,2f,0.8f),ModelTransform.of(0f,-3.8f,0f,0.15f,0f,0f)));
                map.put("petal3tooth0",map.get("petal3").addChild("petal3tooth0",ModelPartBuilder.create().uv(230,0).cuboid(-0.3f,0f,-0.6f,0.6f,1f,1f),ModelTransform.of(-0.8f,-2.8f,-0.7f,0f,0f,0f)));
                map.put("petal3tooth1",map.get("petal3").addChild("petal3tooth1",ModelPartBuilder.create().uv(236,0).cuboid(-0.3f,0f,-0.6f,0.6f,1f,1f),ModelTransform.of(0.8f,-2.8f,-0.7f,0f,0f,0f)));
                map.put("petal4",map.get("head").addChild("petal4",ModelPartBuilder.create().uv(242,0).cuboid(-1.6f,-4f,-0.5f,3.2f,4f,1f),ModelTransform.of(0f,0f,-4f,0f,0f,5.02655f)));
                map.put("petal4tip",map.get("petal4").addChild("petal4tip",ModelPartBuilder.create().uv(0,22).cuboid(-0.9f,-2f,-0.4f,1.8f,2f,0.8f),ModelTransform.of(0f,-3.8f,0f,0.15f,0f,0f)));
                map.put("petal4tooth0",map.get("petal4").addChild("petal4tooth0",ModelPartBuilder.create().uv(8,22).cuboid(-0.3f,0f,-0.6f,0.6f,1f,1f),ModelTransform.of(-0.8f,-2.8f,-0.7f,0f,0f,0f)));
                map.put("petal4tooth1",map.get("petal4").addChild("petal4tooth1",ModelPartBuilder.create().uv(14,22).cuboid(-0.3f,0f,-0.6f,0.6f,1f,1f),ModelTransform.of(0.8f,-2.8f,-0.7f,0f,0f,0f)));
                map.put("legrf",map.get("torso").addChild("legrf",ModelPartBuilder.create().uv(20,22).cuboid(-1.6f,0f,-1.6f,3.2f,5f,3.2f),ModelTransform.of(-3.1f,1f,-5f,0f,0f,0f)));
                map.put("legrfshin",map.get("legrf").addChild("legrfshin",ModelPartBuilder.create().uv(38,22).cuboid(-1.2f,0f,-1.2f,2.4f,5f,2.4f),ModelTransform.of(0f,4f,0f,-0.22f,0f,0f)));
                map.put("legrfpaw",map.get("legrfshin").addChild("legrfpaw",ModelPartBuilder.create().uv(52,22).cuboid(-1.5f,0f,-2.5f,3f,2f,4f),ModelTransform.of(0f,4f,0f,0f,0f,0f)));
                map.put("legrb",map.get("torso").addChild("legrb",ModelPartBuilder.create().uv(68,22).cuboid(-1.6f,0f,-1.6f,3.2f,5f,3.2f),ModelTransform.of(-3.1f,1f,5f,0f,0f,0f)));
                map.put("legrbshin",map.get("legrb").addChild("legrbshin",ModelPartBuilder.create().uv(86,22).cuboid(-1.2f,0f,-1.2f,2.4f,5f,2.4f),ModelTransform.of(0f,4f,0f,0.22f,0f,0f)));
                map.put("legrbpaw",map.get("legrbshin").addChild("legrbpaw",ModelPartBuilder.create().uv(100,22).cuboid(-1.5f,0f,-2.5f,3f,2f,4f),ModelTransform.of(0f,4f,0f,0f,0f,0f)));
                map.put("leglf",map.get("torso").addChild("leglf",ModelPartBuilder.create().uv(116,22).cuboid(-1.6f,0f,-1.6f,3.2f,5f,3.2f),ModelTransform.of(3.1f,1f,-5f,0f,0f,0f)));
                map.put("leglfshin",map.get("leglf").addChild("leglfshin",ModelPartBuilder.create().uv(134,22).cuboid(-1.2f,0f,-1.2f,2.4f,5f,2.4f),ModelTransform.of(0f,4f,0f,-0.22f,0f,0f)));
                map.put("leglfpaw",map.get("leglfshin").addChild("leglfpaw",ModelPartBuilder.create().uv(148,22).cuboid(-1.5f,0f,-2.5f,3f,2f,4f),ModelTransform.of(0f,4f,0f,0f,0f,0f)));
                map.put("leglb",map.get("torso").addChild("leglb",ModelPartBuilder.create().uv(164,22).cuboid(-1.6f,0f,-1.6f,3.2f,5f,3.2f),ModelTransform.of(3.1f,1f,5f,0f,0f,0f)));
                map.put("leglbshin",map.get("leglb").addChild("leglbshin",ModelPartBuilder.create().uv(182,22).cuboid(-1.2f,0f,-1.2f,2.4f,5f,2.4f),ModelTransform.of(0f,4f,0f,0.22f,0f,0f)));
                map.put("leglbpaw",map.get("leglbshin").addChild("leglbpaw",ModelPartBuilder.create().uv(196,22).cuboid(-1.5f,0f,-2.5f,3f,2f,4f),ModelTransform.of(0f,4f,0f,0f,0f,0f)));
                map.put("tail",map.get("torso").addChild("tail",ModelPartBuilder.create().uv(212,22).cuboid(-1f,-1f,0f,2f,2f,6f),ModelTransform.of(0f,0f,6f,0.2f,0f,0f)));
                map.put("tailtip",map.get("tail").addChild("tailtip",ModelPartBuilder.create().uv(230,22).cuboid(-0.6f,-0.6f,0f,1.2f,1.2f,5f),ModelTransform.of(0f,0f,5f,0.3f,0f,0f)));
                map.put("spine0",map.get("torso").addChild("spine0",ModelPartBuilder.create().uv(246,22).cuboid(-0.7f,-2f,-0.7f,1.4f,2f,1.4f),ModelTransform.of(0f,-3f,-5f,0.25f,0f,0f)));
                map.put("spine1",map.get("torso").addChild("spine1",ModelPartBuilder.create().uv(0,33).cuboid(-0.7f,-2f,-0.7f,1.4f,2f,1.4f),ModelTransform.of(0f,-3f,-2.6f,0.25f,0f,0f)));
                map.put("spine2",map.get("torso").addChild("spine2",ModelPartBuilder.create().uv(10,33).cuboid(-0.7f,-2f,-0.7f,1.4f,2f,1.4f),ModelTransform.of(0f,-3f,-0.2f,0.25f,0f,0f)));
                map.put("spine3",map.get("torso").addChild("spine3",ModelPartBuilder.create().uv(20,33).cuboid(-0.7f,-2f,-0.7f,1.4f,2f,1.4f),ModelTransform.of(0f,-3f,2.2f,0.25f,0f,0f)));
                map.put("spine4",map.get("torso").addChild("spine4",ModelPartBuilder.create().uv(30,33).cuboid(-0.7f,-2f,-0.7f,1.4f,2f,1.4f),ModelTransform.of(0f,-3f,4.6f,0.25f,0f,0f)));
            }
            case 2 -> {
                map.put("torso",map.get("root").addChild("torso",ModelPartBuilder.create().uv(0,0).cuboid(-2.3f,-2f,-4f,4.6f,4f,8f),ModelTransform.of(0f,18f,0f,0f,0f,0f)));
                map.put("head",map.get("torso").addChild("head",ModelPartBuilder.create().uv(28,0).cuboid(-2f,-2f,-3f,4f,4f,3f),ModelTransform.of(0f,0f,-4f,0f,0f,0f)));
                map.put("mouth",map.get("head").addChild("mouth",ModelPartBuilder.create().uv(44,0).cuboid(-1.5f,-1f,-0.8f,3f,2f,1f),ModelTransform.of(0f,0.4f,-3f,0f,0f,0f)));
                map.put("petal0",map.get("head").addChild("petal0",ModelPartBuilder.create().uv(54,0).cuboid(-0.7f,-2f,-0.4f,1.4f,2f,0.8f),ModelTransform.of(0f,0f,-3f,0f,0f,0f)));
                map.put("petal0tip",map.get("petal0").addChild("petal0tip",ModelPartBuilder.create().uv(62,0).cuboid(-0.35f,-0.8f,-0.3f,0.7f,1f,0.6f),ModelTransform.of(0f,-1.8f,0f,0f,0f,0f)));
                map.put("petal1",map.get("head").addChild("petal1",ModelPartBuilder.create().uv(68,0).cuboid(-0.7f,-2f,-0.4f,1.4f,2f,0.8f),ModelTransform.of(0f,0f,-3f,0f,0f,1.25664f)));
                map.put("petal1tip",map.get("petal1").addChild("petal1tip",ModelPartBuilder.create().uv(76,0).cuboid(-0.35f,-0.8f,-0.3f,0.7f,1f,0.6f),ModelTransform.of(0f,-1.8f,0f,0f,0f,0f)));
                map.put("petal2",map.get("head").addChild("petal2",ModelPartBuilder.create().uv(82,0).cuboid(-0.7f,-2f,-0.4f,1.4f,2f,0.8f),ModelTransform.of(0f,0f,-3f,0f,0f,2.51327f)));
                map.put("petal2tip",map.get("petal2").addChild("petal2tip",ModelPartBuilder.create().uv(90,0).cuboid(-0.35f,-0.8f,-0.3f,0.7f,1f,0.6f),ModelTransform.of(0f,-1.8f,0f,0f,0f,0f)));
                map.put("petal3",map.get("head").addChild("petal3",ModelPartBuilder.create().uv(96,0).cuboid(-0.7f,-2f,-0.4f,1.4f,2f,0.8f),ModelTransform.of(0f,0f,-3f,0f,0f,3.76991f)));
                map.put("petal3tip",map.get("petal3").addChild("petal3tip",ModelPartBuilder.create().uv(104,0).cuboid(-0.35f,-0.8f,-0.3f,0.7f,1f,0.6f),ModelTransform.of(0f,-1.8f,0f,0f,0f,0f)));
                map.put("petal4",map.get("head").addChild("petal4",ModelPartBuilder.create().uv(110,0).cuboid(-0.7f,-2f,-0.4f,1.4f,2f,0.8f),ModelTransform.of(0f,0f,-3f,0f,0f,5.02655f)));
                map.put("petal4tip",map.get("petal4").addChild("petal4tip",ModelPartBuilder.create().uv(118,0).cuboid(-0.35f,-0.8f,-0.3f,0.7f,1f,0.6f),ModelTransform.of(0f,-1.8f,0f,0f,0f,0f)));
                map.put("wingr",map.get("torso").addChild("wingr",ModelPartBuilder.create().uv(124,0).cuboid(-7f,-0.5f,-1f,7f,1f,8f),ModelTransform.of(-2f,0f,-1f,0f,0f,0f)));
                map.put("wingtipr",map.get("wingr").addChild("wingtipr",ModelPartBuilder.create().uv(156,0).cuboid(-8f,-0.35f,0f,8f,0.7f,6f),ModelTransform.of(-6.5f,0f,0f,0f,-0.1f,0f)));
                map.put("fingerr",map.get("wingtipr").addChild("fingerr",ModelPartBuilder.create().uv(186,0).cuboid(-4f,-0.5f,-0.4f,4f,1f,1f),ModelTransform.of(-5f,0f,0f,0f,0f,0f)));
                map.put("legr",map.get("torso").addChild("legr",ModelPartBuilder.create().uv(198,0).cuboid(-0.5f,0f,-0.5f,1f,4f,1f),ModelTransform.of(-1.3f,1f,2f,0.4f,0f,0f)));
                map.put("clawr",map.get("legr").addChild("clawr",ModelPartBuilder.create().uv(204,0).cuboid(-0.4f,0f,-1f,0.8f,1f,2f),ModelTransform.of(0f,3.5f,0f,0f,0f,0f)));
                map.put("wingl",map.get("torso").addChild("wingl",ModelPartBuilder.create().uv(212,0).cuboid(0f,-0.5f,-1f,7f,1f,8f),ModelTransform.of(2f,0f,-1f,0f,0f,0f)));
                map.put("wingtipl",map.get("wingl").addChild("wingtipl",ModelPartBuilder.create().uv(0,14).cuboid(0f,-0.35f,0f,8f,0.7f,6f),ModelTransform.of(6.5f,0f,0f,0f,0.1f,0f)));
                map.put("fingerl",map.get("wingtipl").addChild("fingerl",ModelPartBuilder.create().uv(30,14).cuboid(0f,-0.5f,-0.4f,4f,1f,1f),ModelTransform.of(5f,0f,0f,0f,0f,0f)));
                map.put("legl",map.get("torso").addChild("legl",ModelPartBuilder.create().uv(42,14).cuboid(-0.5f,0f,-0.5f,1f,4f,1f),ModelTransform.of(1.3f,1f,2f,0.4f,0f,0f)));
                map.put("clawl",map.get("legl").addChild("clawl",ModelPartBuilder.create().uv(48,14).cuboid(-0.4f,0f,-1f,0.8f,1f,2f),ModelTransform.of(0f,3.5f,0f,0f,0f,0f)));
                map.put("tail",map.get("torso").addChild("tail",ModelPartBuilder.create().uv(56,14).cuboid(-0.7f,-0.7f,0f,1.4f,1.4f,7f),ModelTransform.of(0f,0f,3f,0f,0f,0f)));
                map.put("tailtip",map.get("tail").addChild("tailtip",ModelPartBuilder.create().uv(76,14).cuboid(-0.4f,-0.4f,0f,0.8f,0.8f,6f),ModelTransform.of(0f,0f,6f,0f,0f,0f)));
                map.put("barb",map.get("tailtip").addChild("barb",ModelPartBuilder.create().uv(92,14).cuboid(-0.8f,-0.8f,0f,1.6f,1.6f,2f),ModelTransform.of(0f,0f,5f,0f,0f,0f)));
            }
            default -> throw new IllegalArgumentException();
        }
        return TexturedModelData.of(data,256,256);
    }
    @Override public void setAngles(DemoEntity entity,float limbAngle,float limbDistance,float age,float headYaw,float headPitch){
        root.traverse().forEach(ModelPart::resetTransform);
        int action=entity.action(),timer=entity.timer();
        float wind=action==1?1-MathHelper.clamp(timer/(kind==0?22f:kind==1?12f:14f),0,1):action==2?1:action==3?MathHelper.clamp(timer/24f,0,1):0;
        float open=0.07f+wind*0.92f+MathHelper.sin(age*0.13f)*0.035f;
        p("head").yaw=headYaw*0.012f;p("head").pitch=headPitch*0.012f;
        for(int i=0;i<5;i++){
            p("petal"+i).pitch=-open;
            p("petal"+i+"tip").pitch=-open*0.3f+MathHelper.sin(age*0.18f+i)*0.045f;
        }
        float walk=MathHelper.cos(limbAngle*0.6662f)*Math.min(1,limbDistance)*0.75f;
        float breath=MathHelper.sin(age*0.10f);
        p("torso").pitch=0.025f*breath;
        if(kind==0){
            // Biped walk, anticipatory crouch, alternating long arm strike, recovery.
            p("armr").pitch=walk*0.75f-wind*1.45f;p("arml").pitch=-walk*0.75f-wind*1.1f;
            p("forer").pitch=-0.16f-wind*0.48f;p("forel").pitch=-0.12f-wind*0.63f;
            p("legr").pitch=-walk;p("legl").pitch=walk;
            p("shinr").pitch=Math.max(0,walk)*0.62f;p("shinl").pitch=Math.max(0,-walk)*0.62f;
            p("torso").pitch=0.04f*breath+wind*(action==2?0.20f:0.12f);
            p("torso").pivotY=-2+Math.abs(walk)*0.5f+wind*1.2f;
            if(action==2){p("armr").pitch=-2.2f;p("arml").pitch=-1.1f;p("torso").yaw=0.20f;}
        }else if(kind==1){
            for(String side:new String[]{"r","l"})for(String end:new String[]{"f","b"}){
                float phase=(side.equals(end.equals("f")?"r":"l")?1:-1)*walk;
                p("leg"+side+end).pitch=phase+wind*(end.equals("f")?-0.48f:0.46f);
                p("leg"+side+end+"shin").pitch=Math.max(0,-phase)*0.7f+wind*0.32f;
            }
            p("torso").pitch=action==2?-0.23f:wind*0.18f;
            p("torso").pivotY=13+Math.abs(walk)*0.6f+wind;
            p("tail").yaw=MathHelper.sin(age*0.20f)*0.35f;p("tailtip").yaw=MathHelper.sin(age*0.20f-0.8f)*0.45f;
        }else{
            float flap=MathHelper.sin(age*(action==2?0.74f:0.48f));
            for(String side:new String[]{"r","l"}){
                float sign=side.equals("r")?-1:1;
                p("wing"+side).roll=sign*(flap*0.85f+0.12f);
                p("wingtip"+side).roll=sign*MathHelper.sin(age*0.48f-0.6f)*0.45f;
                p("wing"+side).yaw=sign*wind*0.22f;
                p("leg"+side).pitch=0.4f+wind*0.8f;
            }
            p("torso").pitch=action==2?0.4f:0.08f*breath;
            p("tail").yaw=MathHelper.sin(age*0.16f)*0.35f;p("tailtip").yaw=MathHelper.sin(age*0.16f-0.6f)*0.50f;
        }
    }
}
