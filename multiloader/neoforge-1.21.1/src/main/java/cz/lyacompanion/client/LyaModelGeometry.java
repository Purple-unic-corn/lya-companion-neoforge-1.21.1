package cz.lyacompanion.client;

import cz.lyacompanion.LyaAge;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Age-specific geometry from the approved editable Blockbench assets. */
final class LyaModelGeometry {
    static LayerDefinition layer(LyaAge age,int capacity){
        MeshDefinition mesh=new MeshDefinition();
        PartDefinition root=mesh.getRoot();
        PartDefinition body=switch(age){case PUPPY->puppy(root);case TEEN->teen(root);case ADULT->adult(root);};
        PartDefinition bag=body.addOrReplaceChild("saddlebag",CubeListBuilder.create(),PartPose.ZERO);
        switch(age){
            case PUPPY -> gear_puppy_4(bag);
            case TEEN -> {if(capacity==4)gear_teen_4(bag);else gear_teen_8(bag);}
            case ADULT -> {if(capacity==4)gear_adult_4(bag);else if(capacity==8)gear_adult_8(bag);else gear_adult_12(bag);}
        }
        return LayerDefinition.create(mesh,256,128);
    }

    private static PartDefinition puppy(PartDefinition root){
        PartDefinition body=root.addOrReplaceChild("body",CubeListBuilder.create().texOffs(0,0).addBox(-3.5f,-4f,-5f,7f,6f,10f),PartPose.offset(0f,17f,1f));
        PartDefinition p1=body.addOrReplaceChild("ruff",CubeListBuilder.create().texOffs(0,26).addBox(-4f,-4f,-2.5f,8f,7f,5f),PartPose.offset(0f,-0.5f,-4f));
        PartDefinition p2=body.addOrReplaceChild("chest_fluff",CubeListBuilder.create().texOffs(0,43).addBox(-3f,-1.5f,-1.5f,6f,4f,3f),PartPose.offset(0f,2f,-4.8f));
        PartDefinition p3=body.addOrReplaceChild("hip_fluff",CubeListBuilder.create().texOffs(92,0).addBox(-4f,-3f,-2.5f,8f,6f,5f),PartPose.offset(0f,0f,3.1f));
        PartDefinition p7=root.addOrReplaceChild("head",CubeListBuilder.create().texOffs(56,0).addBox(-3.5f,-4.5f,-3.5f,7f,7f,7f),PartPose.offset(0f,12f,-6.8f));
        PartDefinition p8=p7.addOrReplaceChild("muzzle",CubeListBuilder.create().texOffs(56,18).addBox(-2f,-0.8f,-6.8f,4f,3f,4f),PartPose.ZERO);
        PartDefinition p9=p7.addOrReplaceChild("nose",CubeListBuilder.create().texOffs(80,18).addBox(-1.5f,-0.7f,-7.7f,3f,2f,2f),PartPose.ZERO);
        PartDefinition p10=p7.addOrReplaceChild("left_ear",CubeListBuilder.create().texOffs(56,32).addBox(-1f,-3f,-1.5f,3f,4f,3f),PartPose.offsetAndRotation(2.6f,-3.3f,0f,0.07f,0f,-0.3f));
        PartDefinition p11=p7.addOrReplaceChild("right_ear",CubeListBuilder.create().texOffs(72,32).addBox(-2f,-3f,-1.5f,3f,4f,3f),PartPose.offsetAndRotation(-2.6f,-3.3f,0f,0.07f,0f,0.3f));
        PartDefinition p12=p7.addOrReplaceChild("left_ear_tip",CubeListBuilder.create().texOffs(88,32).addBox(-1.5f,-1f,-1.5f,3f,2f,3f),PartPose.offsetAndRotation(3.3f,-5.7f,-0.8f,0.72f,0f,-0.3f));
        PartDefinition p13=p7.addOrReplaceChild("right_ear_tip",CubeListBuilder.create().texOffs(104,32).addBox(-1.5f,-1f,-1.5f,3f,2f,3f),PartPose.offsetAndRotation(-3.3f,-5.7f,-0.8f,0.72f,0f,0.3f));
        PartDefinition p14=root.addOrReplaceChild("left_front",CubeListBuilder.create().texOffs(0,64).addBox(-1.5f,0f,-1.5f,3f,4f,3f),PartPose.offset(-2.35f,19f,-3.6f));
        PartDefinition p15=p14.addOrReplaceChild("paw",CubeListBuilder.create().texOffs(0,82).addBox(-1.5f,0f,-2.5f,3f,2f,4f),PartPose.offset(0f,3f,0f));
        PartDefinition p16=root.addOrReplaceChild("right_front",CubeListBuilder.create().texOffs(20,64).addBox(-1.5f,0f,-1.5f,3f,4f,3f),PartPose.offset(2.35f,19f,-3.6f));
        PartDefinition p17=p16.addOrReplaceChild("paw",CubeListBuilder.create().texOffs(20,82).addBox(-1.5f,0f,-2.5f,3f,2f,4f),PartPose.offset(0f,3f,0f));
        PartDefinition p18=root.addOrReplaceChild("left_back",CubeListBuilder.create().texOffs(40,64).addBox(-1.5f,0f,-1.5f,3f,4f,3f),PartPose.offset(-2.35f,19f,4.1f));
        PartDefinition p19=p18.addOrReplaceChild("paw",CubeListBuilder.create().texOffs(40,82).addBox(-1.5f,0f,-2.5f,3f,2f,4f),PartPose.offset(0f,3f,0f));
        PartDefinition p20=root.addOrReplaceChild("right_back",CubeListBuilder.create().texOffs(60,64).addBox(-1.5f,0f,-1.5f,3f,4f,3f),PartPose.offset(2.35f,19f,4.1f));
        PartDefinition p21=p20.addOrReplaceChild("paw",CubeListBuilder.create().texOffs(60,82).addBox(-1.5f,0f,-2.5f,3f,2f,4f),PartPose.offset(0f,3f,0f));
        return body;
    }
    private static PartDefinition teen(PartDefinition root){
        PartDefinition body=root.addOrReplaceChild("body",CubeListBuilder.create().texOffs(0,0).addBox(-4.5f,-4.5f,-7f,9f,8f,14f),PartPose.offset(0f,15f,1f));
        PartDefinition p1=body.addOrReplaceChild("ruff",CubeListBuilder.create().texOffs(0,26).addBox(-5f,-4f,-2.5f,10f,8f,5f),PartPose.offset(0f,-0.75f,-5.2f));
        PartDefinition p2=body.addOrReplaceChild("chest_fluff",CubeListBuilder.create().texOffs(0,43).addBox(-3.5f,-1.8f,-2f,7f,5f,4f),PartPose.offset(0f,2.7f,-6.1f));
        PartDefinition p3=body.addOrReplaceChild("hip_fluff",CubeListBuilder.create().texOffs(92,0).addBox(-5f,-3.5f,-3f,10f,7f,6f),PartPose.offset(0f,0.2f,4.3f));
        PartDefinition p7=root.addOrReplaceChild("head",CubeListBuilder.create().texOffs(56,0).addBox(-4f,-5f,-4f,8f,8f,8f),PartPose.offset(0f,10f,-8.7f));
        PartDefinition p8=p7.addOrReplaceChild("muzzle",CubeListBuilder.create().texOffs(56,18).addBox(-2.5f,-1f,-7.8f,5f,4f,4f),PartPose.ZERO);
        PartDefinition p9=p7.addOrReplaceChild("nose",CubeListBuilder.create().texOffs(80,18).addBox(-2f,-0.7f,-8.9f,4f,2f,2f),PartPose.ZERO);
        PartDefinition p10=p7.addOrReplaceChild("left_ear",CubeListBuilder.create().texOffs(56,32).addBox(-1f,-4f,-1.5f,3f,5f,3f),PartPose.offsetAndRotation(3f,-3.8f,0f,0.07f,0f,-0.3f));
        PartDefinition p11=p7.addOrReplaceChild("right_ear",CubeListBuilder.create().texOffs(72,32).addBox(-2f,-4f,-1.5f,3f,5f,3f),PartPose.offsetAndRotation(-3f,-3.8f,0f,0.07f,0f,0.3f));
        PartDefinition p12=p7.addOrReplaceChild("left_ear_tip",CubeListBuilder.create().texOffs(88,32).addBox(-1.5f,-1.5f,-1.5f,3f,3f,3f),PartPose.offsetAndRotation(3.8f,-6.5f,-1f,0.55f,0f,-0.3f));
        PartDefinition p13=p7.addOrReplaceChild("right_ear_tip",CubeListBuilder.create().texOffs(104,32).addBox(-1.5f,-1.5f,-1.5f,3f,3f,3f),PartPose.offsetAndRotation(-3.8f,-6.5f,-1f,0.55f,0f,0.3f));
        PartDefinition p14=root.addOrReplaceChild("left_front",CubeListBuilder.create().texOffs(0,64).addBox(-1.5f,0f,-1.5f,3f,6f,3f),PartPose.offset(-2.85f,17f,-4.9f));
        PartDefinition p15=p14.addOrReplaceChild("paw",CubeListBuilder.create().texOffs(0,82).addBox(-1.5f,0f,-2.7f,3f,2f,4f),PartPose.offset(0f,5f,0f));
        PartDefinition p16=root.addOrReplaceChild("right_front",CubeListBuilder.create().texOffs(20,64).addBox(-1.5f,0f,-1.5f,3f,6f,3f),PartPose.offset(2.85f,17f,-4.9f));
        PartDefinition p17=p16.addOrReplaceChild("paw",CubeListBuilder.create().texOffs(20,82).addBox(-1.5f,0f,-2.7f,3f,2f,4f),PartPose.offset(0f,5f,0f));
        PartDefinition p18=root.addOrReplaceChild("left_back",CubeListBuilder.create().texOffs(40,64).addBox(-1.5f,0f,-1.5f,3f,6f,3f),PartPose.offset(-2.85f,17f,5.2f));
        PartDefinition p19=p18.addOrReplaceChild("paw",CubeListBuilder.create().texOffs(40,82).addBox(-1.5f,0f,-2.7f,3f,2f,4f),PartPose.offset(0f,5f,0f));
        PartDefinition p20=root.addOrReplaceChild("right_back",CubeListBuilder.create().texOffs(60,64).addBox(-1.5f,0f,-1.5f,3f,6f,3f),PartPose.offset(2.85f,17f,5.2f));
        PartDefinition p21=p20.addOrReplaceChild("paw",CubeListBuilder.create().texOffs(60,82).addBox(-1.5f,0f,-2.7f,3f,2f,4f),PartPose.offset(0f,5f,0f));
        return body;
    }
    private static PartDefinition adult(PartDefinition root){
        PartDefinition body=root.addOrReplaceChild("body",CubeListBuilder.create().texOffs(0,0).addBox(-5f,-5f,-8f,10f,9f,16f),PartPose.offset(0f,13f,1f));
        PartDefinition p1=body.addOrReplaceChild("ruff",CubeListBuilder.create().texOffs(0,26).addBox(-5.5f,-5f,-3f,11f,10f,6f),PartPose.offset(0f,-0.5f,-6f));
        PartDefinition p2=body.addOrReplaceChild("chest_fluff",CubeListBuilder.create().texOffs(0,43).addBox(-4f,-2f,-2f,8f,6f,4f),PartPose.offset(0f,3f,-7.2f));
        PartDefinition p3=body.addOrReplaceChild("hip_fluff",CubeListBuilder.create().texOffs(92,0).addBox(-5.5f,-4f,-3.5f,11f,8f,7f),PartPose.offset(0f,0.25f,5f));
        PartDefinition p7=root.addOrReplaceChild("head",CubeListBuilder.create().texOffs(56,0).addBox(-4f,-5f,-4f,8f,8f,8f),PartPose.offset(0f,8f,-10f));
        PartDefinition p8=p7.addOrReplaceChild("muzzle",CubeListBuilder.create().texOffs(56,18).addBox(-2.5f,-1f,-8.5f,5f,4f,5f),PartPose.ZERO);
        PartDefinition p9=p7.addOrReplaceChild("nose",CubeListBuilder.create().texOffs(80,18).addBox(-2f,-0.7f,-9.6f,4f,2f,2f),PartPose.ZERO);
        PartDefinition p10=p7.addOrReplaceChild("left_ear",CubeListBuilder.create().texOffs(56,32).addBox(-1f,-4f,-1.5f,3f,5f,3f),PartPose.offsetAndRotation(3.1f,-4f,0f,0.07f,0f,-0.3f));
        PartDefinition p11=p7.addOrReplaceChild("right_ear",CubeListBuilder.create().texOffs(72,32).addBox(-2f,-4f,-1.5f,3f,5f,3f),PartPose.offsetAndRotation(-3.1f,-4f,0f,0.07f,0f,0.3f));
        PartDefinition p12=p7.addOrReplaceChild("left_ear_tip",CubeListBuilder.create().texOffs(88,32).addBox(-1.5f,-1.5f,-1.5f,3f,3f,3f),PartPose.offsetAndRotation(4f,-7f,-1f,0.55f,0f,-0.3f));
        PartDefinition p13=p7.addOrReplaceChild("right_ear_tip",CubeListBuilder.create().texOffs(104,32).addBox(-1.5f,-1.5f,-1.5f,3f,3f,3f),PartPose.offsetAndRotation(-4f,-7f,-1f,0.55f,0f,0.3f));
        PartDefinition p14=root.addOrReplaceChild("left_front",CubeListBuilder.create().texOffs(0,64).addBox(-2f,0f,-2f,4f,8f,4f),PartPose.offset(-3.25f,15f,-5.8f));
        PartDefinition p15=p14.addOrReplaceChild("paw",CubeListBuilder.create().texOffs(0,82).addBox(-2f,0f,-3f,4f,2f,5f),PartPose.offset(0f,7f,0f));
        PartDefinition p16=root.addOrReplaceChild("right_front",CubeListBuilder.create().texOffs(20,64).addBox(-2f,0f,-2f,4f,8f,4f),PartPose.offset(3.25f,15f,-5.8f));
        PartDefinition p17=p16.addOrReplaceChild("paw",CubeListBuilder.create().texOffs(20,82).addBox(-2f,0f,-3f,4f,2f,5f),PartPose.offset(0f,7f,0f));
        PartDefinition p18=root.addOrReplaceChild("left_back",CubeListBuilder.create().texOffs(40,64).addBox(-2f,0f,-2f,4f,8f,4f),PartPose.offset(-3.25f,15f,6f));
        PartDefinition p19=p18.addOrReplaceChild("paw",CubeListBuilder.create().texOffs(40,82).addBox(-2f,0f,-3f,4f,2f,5f),PartPose.offset(0f,7f,0f));
        PartDefinition p20=root.addOrReplaceChild("right_back",CubeListBuilder.create().texOffs(60,64).addBox(-2f,0f,-2f,4f,8f,4f),PartPose.offset(3.25f,15f,6f));
        PartDefinition p21=p20.addOrReplaceChild("paw",CubeListBuilder.create().texOffs(60,82).addBox(-2f,0f,-3f,4f,2f,5f),PartPose.offset(0f,7f,0f));
        return body;
    }
    private static void gear_puppy_4(PartDefinition bag){
        PartDefinition bag_left=bag.addOrReplaceChild("bag_left",CubeListBuilder.create(),PartPose.ZERO);
        PartDefinition bag_right=bag.addOrReplaceChild("bag_right",CubeListBuilder.create(),PartPose.ZERO);
        PartDefinition bag_straps=bag.addOrReplaceChild("bag_straps",CubeListBuilder.create(),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_pouch",CubeListBuilder.create().texOffs(128,0).addBox(-5.32f,-2.6f,-0.8f,2f,4f,5f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_flap_top",CubeListBuilder.create().texOffs(143,0).addBox(-6.12f,-3.6f,-1.3f,3f,1f,6f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_flap_outer",CubeListBuilder.create().texOffs(162,0).addBox(-6.07f,-2.6f,-0.8f,1f,2f,5f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_outer_pocket",CubeListBuilder.create().texOffs(175,0).addBox(-6.22f,-0.7f,0.2f,1f,2f,3f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_closure_strap",CubeListBuilder.create().texOffs(184,0).addBox(-6.92f,-2.3f,1.2f,1f,3f,1f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_brass_buckle",CubeListBuilder.create().texOffs(189,0).addBox(-7.12f,-1.6f,0.85f,1f,1f,2f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_harness_link",CubeListBuilder.create().texOffs(196,0).addBox(-4.25f,-4.55f,0.7f,1f,2f,2f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_pouch",CubeListBuilder.create().texOffs(203,0).addBox(3.32f,-2.6f,-0.8f,2f,4f,5f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_flap_top",CubeListBuilder.create().texOffs(218,0).addBox(3.12f,-3.6f,-1.3f,3f,1f,6f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_flap_outer",CubeListBuilder.create().texOffs(237,0).addBox(5.07f,-2.6f,-0.8f,1f,2f,5f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_outer_pocket",CubeListBuilder.create().texOffs(128,10).addBox(5.22f,-0.7f,0.2f,1f,2f,3f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_closure_strap",CubeListBuilder.create().texOffs(137,10).addBox(5.92f,-2.3f,1.2f,1f,3f,1f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_brass_buckle",CubeListBuilder.create().texOffs(142,10).addBox(6.12f,-1.6f,0.85f,1f,1f,2f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_harness_link",CubeListBuilder.create().texOffs(149,10).addBox(3.25f,-4.55f,0.7f,1f,2f,2f),PartPose.ZERO);
        bag_straps.addOrReplaceChild("top_harness",CubeListBuilder.create().texOffs(156,10).addBox(-4f,-4.82f,0.7f,8f,1f,2f),PartPose.ZERO);
        bag_straps.addOrReplaceChild("rear_harness",CubeListBuilder.create().texOffs(177,10).addBox(-4f,-4.7f,3.25f,8f,1f,1f),PartPose.ZERO);
    }
    private static void gear_teen_4(PartDefinition bag){
        PartDefinition bag_left=bag.addOrReplaceChild("bag_left",CubeListBuilder.create(),PartPose.ZERO);
        PartDefinition bag_right=bag.addOrReplaceChild("bag_right",CubeListBuilder.create(),PartPose.ZERO);
        PartDefinition bag_straps=bag.addOrReplaceChild("bag_straps",CubeListBuilder.create(),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_pouch",CubeListBuilder.create().texOffs(128,0).addBox(-6.32f,-3.1f,-0.6f,2f,4f,5f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_flap_top",CubeListBuilder.create().texOffs(143,0).addBox(-7.12f,-4.1f,-1.1f,3f,1f,6f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_flap_outer",CubeListBuilder.create().texOffs(162,0).addBox(-7.07f,-3.1f,-0.6f,1f,3f,5f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_outer_pocket",CubeListBuilder.create().texOffs(175,0).addBox(-7.22f,-1.2f,0.4f,1f,2f,3f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_closure_strap",CubeListBuilder.create().texOffs(184,0).addBox(-7.92f,-2.8f,1.4f,1f,3f,1f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_brass_buckle",CubeListBuilder.create().texOffs(189,0).addBox(-8.12f,-1.1f,1.05f,1f,2f,2f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_harness_link",CubeListBuilder.create().texOffs(196,0).addBox(-5.25f,-5.05f,0.9f,1f,2f,2f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_pouch",CubeListBuilder.create().texOffs(203,0).addBox(4.32f,-3.1f,-0.6f,2f,4f,5f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_flap_top",CubeListBuilder.create().texOffs(218,0).addBox(4.12f,-4.1f,-1.1f,3f,1f,6f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_flap_outer",CubeListBuilder.create().texOffs(237,0).addBox(6.07f,-3.1f,-0.6f,1f,3f,5f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_outer_pocket",CubeListBuilder.create().texOffs(128,10).addBox(6.22f,-1.2f,0.4f,1f,2f,3f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_closure_strap",CubeListBuilder.create().texOffs(137,10).addBox(6.92f,-2.8f,1.4f,1f,3f,1f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_brass_buckle",CubeListBuilder.create().texOffs(142,10).addBox(7.12f,-1.1f,1.05f,1f,2f,2f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_harness_link",CubeListBuilder.create().texOffs(149,10).addBox(4.25f,-5.05f,0.9f,1f,2f,2f),PartPose.ZERO);
        bag_straps.addOrReplaceChild("top_harness",CubeListBuilder.create().texOffs(156,10).addBox(-5f,-5.32f,0.9f,10f,1f,2f),PartPose.ZERO);
        bag_straps.addOrReplaceChild("rear_harness",CubeListBuilder.create().texOffs(181,10).addBox(-5f,-5.2f,3.45f,10f,1f,2f),PartPose.ZERO);
    }
    private static void gear_teen_8(PartDefinition bag){
        PartDefinition bag_left=bag.addOrReplaceChild("bag_left",CubeListBuilder.create(),PartPose.ZERO);
        PartDefinition bag_right=bag.addOrReplaceChild("bag_right",CubeListBuilder.create(),PartPose.ZERO);
        PartDefinition bag_straps=bag.addOrReplaceChild("bag_straps",CubeListBuilder.create(),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_pouch",CubeListBuilder.create().texOffs(128,0).addBox(-7.32f,-3.1f,-1.6f,3f,5f,7f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_flap_top",CubeListBuilder.create().texOffs(149,0).addBox(-8.12f,-4.1f,-2.1f,4f,1f,8f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_flap_outer",CubeListBuilder.create().texOffs(174,0).addBox(-8.07f,-3.1f,-1.6f,1f,3f,7f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_outer_pocket",CubeListBuilder.create().texOffs(191,0).addBox(-8.22f,-0.2f,-0.1f,1f,2f,4f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_closure_strap",CubeListBuilder.create().texOffs(202,0).addBox(-8.92f,-2.8f,1.4f,1f,4f,1f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_brass_buckle",CubeListBuilder.create().texOffs(207,0).addBox(-9.12f,-1.1f,1.05f,1f,2f,2f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_harness_link",CubeListBuilder.create().texOffs(214,0).addBox(-5.25f,-5.05f,0.9f,1f,2f,2f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_pouch",CubeListBuilder.create().texOffs(221,0).addBox(4.32f,-3.1f,-1.6f,3f,5f,7f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_flap_top",CubeListBuilder.create().texOffs(128,13).addBox(4.12f,-4.1f,-2.1f,4f,1f,8f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_flap_outer",CubeListBuilder.create().texOffs(153,13).addBox(7.07f,-3.1f,-1.6f,1f,3f,7f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_outer_pocket",CubeListBuilder.create().texOffs(170,13).addBox(7.22f,-0.2f,-0.1f,1f,2f,4f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_closure_strap",CubeListBuilder.create().texOffs(181,13).addBox(7.92f,-2.8f,1.4f,1f,4f,1f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_brass_buckle",CubeListBuilder.create().texOffs(186,13).addBox(8.12f,-1.1f,1.05f,1f,2f,2f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_harness_link",CubeListBuilder.create().texOffs(193,13).addBox(4.25f,-5.05f,0.9f,1f,2f,2f),PartPose.ZERO);
        bag_straps.addOrReplaceChild("top_harness",CubeListBuilder.create().texOffs(200,13).addBox(-5f,-5.32f,0.9f,10f,1f,2f),PartPose.ZERO);
        bag_straps.addOrReplaceChild("rear_harness",CubeListBuilder.create().texOffs(225,13).addBox(-5f,-5.2f,3.45f,10f,1f,2f),PartPose.ZERO);
    }
    private static void gear_adult_4(PartDefinition bag){
        PartDefinition bag_left=bag.addOrReplaceChild("bag_left",CubeListBuilder.create(),PartPose.ZERO);
        PartDefinition bag_right=bag.addOrReplaceChild("bag_right",CubeListBuilder.create(),PartPose.ZERO);
        PartDefinition bag_straps=bag.addOrReplaceChild("bag_straps",CubeListBuilder.create(),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_pouch",CubeListBuilder.create().texOffs(128,0).addBox(-6.82f,-3.6f,-0.7f,2f,4f,5f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_flap_top",CubeListBuilder.create().texOffs(143,0).addBox(-7.62f,-4.6f,-1.2f,3f,1f,6f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_flap_outer",CubeListBuilder.create().texOffs(162,0).addBox(-7.57f,-3.6f,-0.7f,1f,3f,5f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_outer_pocket",CubeListBuilder.create().texOffs(175,0).addBox(-7.72f,-1.7f,0.3f,1f,2f,3f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_closure_strap",CubeListBuilder.create().texOffs(184,0).addBox(-8.42f,-3.3f,1.3f,1f,3f,1f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_brass_buckle",CubeListBuilder.create().texOffs(189,0).addBox(-8.62f,-1.6f,0.95f,1f,2f,2f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_harness_link",CubeListBuilder.create().texOffs(196,0).addBox(-5.75f,-5.55f,0.8f,1f,2f,2f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_pouch",CubeListBuilder.create().texOffs(203,0).addBox(4.82f,-3.6f,-0.7f,2f,4f,5f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_flap_top",CubeListBuilder.create().texOffs(218,0).addBox(4.62f,-4.6f,-1.2f,3f,1f,6f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_flap_outer",CubeListBuilder.create().texOffs(237,0).addBox(6.57f,-3.6f,-0.7f,1f,3f,5f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_outer_pocket",CubeListBuilder.create().texOffs(128,10).addBox(6.72f,-1.7f,0.3f,1f,2f,3f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_closure_strap",CubeListBuilder.create().texOffs(137,10).addBox(7.42f,-3.3f,1.3f,1f,3f,1f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_brass_buckle",CubeListBuilder.create().texOffs(142,10).addBox(7.62f,-1.6f,0.95f,1f,2f,2f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_harness_link",CubeListBuilder.create().texOffs(149,10).addBox(4.75f,-5.55f,0.8f,1f,2f,2f),PartPose.ZERO);
        bag_straps.addOrReplaceChild("top_harness",CubeListBuilder.create().texOffs(156,10).addBox(-5.5f,-5.82f,0.8f,11f,1f,2f),PartPose.ZERO);
        bag_straps.addOrReplaceChild("rear_harness",CubeListBuilder.create().texOffs(183,10).addBox(-5.5f,-5.7f,3.35f,11f,1f,2f),PartPose.ZERO);
    }
    private static void gear_adult_8(PartDefinition bag){
        PartDefinition bag_left=bag.addOrReplaceChild("bag_left",CubeListBuilder.create(),PartPose.ZERO);
        PartDefinition bag_right=bag.addOrReplaceChild("bag_right",CubeListBuilder.create(),PartPose.ZERO);
        PartDefinition bag_straps=bag.addOrReplaceChild("bag_straps",CubeListBuilder.create(),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_pouch",CubeListBuilder.create().texOffs(128,0).addBox(-7.82f,-3.6f,-1.7f,3f,5f,7f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_flap_top",CubeListBuilder.create().texOffs(149,0).addBox(-8.62f,-4.6f,-2.2f,4f,1f,8f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_flap_outer",CubeListBuilder.create().texOffs(174,0).addBox(-8.57f,-3.6f,-1.7f,1f,3f,7f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_outer_pocket",CubeListBuilder.create().texOffs(191,0).addBox(-8.72f,-0.7f,-0.2f,1f,2f,4f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_closure_strap",CubeListBuilder.create().texOffs(202,0).addBox(-9.42f,-3.3f,1.3f,1f,4f,1f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_brass_buckle",CubeListBuilder.create().texOffs(207,0).addBox(-9.62f,-1.6f,0.95f,1f,2f,2f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_harness_link",CubeListBuilder.create().texOffs(214,0).addBox(-5.75f,-5.55f,0.8f,1f,2f,2f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_pouch",CubeListBuilder.create().texOffs(221,0).addBox(4.82f,-3.6f,-1.7f,3f,5f,7f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_flap_top",CubeListBuilder.create().texOffs(128,13).addBox(4.62f,-4.6f,-2.2f,4f,1f,8f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_flap_outer",CubeListBuilder.create().texOffs(153,13).addBox(7.57f,-3.6f,-1.7f,1f,3f,7f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_outer_pocket",CubeListBuilder.create().texOffs(170,13).addBox(7.72f,-0.7f,-0.2f,1f,2f,4f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_closure_strap",CubeListBuilder.create().texOffs(181,13).addBox(8.42f,-3.3f,1.3f,1f,4f,1f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_brass_buckle",CubeListBuilder.create().texOffs(186,13).addBox(8.62f,-1.6f,0.95f,1f,2f,2f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_harness_link",CubeListBuilder.create().texOffs(193,13).addBox(4.75f,-5.55f,0.8f,1f,2f,2f),PartPose.ZERO);
        bag_straps.addOrReplaceChild("top_harness",CubeListBuilder.create().texOffs(200,13).addBox(-5.5f,-5.82f,0.8f,11f,1f,2f),PartPose.ZERO);
        bag_straps.addOrReplaceChild("rear_harness",CubeListBuilder.create().texOffs(227,13).addBox(-5.5f,-5.7f,3.35f,11f,1f,2f),PartPose.ZERO);
    }
    private static void gear_adult_12(PartDefinition bag){
        PartDefinition bag_left=bag.addOrReplaceChild("bag_left",CubeListBuilder.create(),PartPose.ZERO);
        PartDefinition bag_right=bag.addOrReplaceChild("bag_right",CubeListBuilder.create(),PartPose.ZERO);
        PartDefinition bag_straps=bag.addOrReplaceChild("bag_straps",CubeListBuilder.create(),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_pouch",CubeListBuilder.create().texOffs(128,0).addBox(-7.82f,-3.6f,-2.2f,3f,6f,8f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_flap_top",CubeListBuilder.create().texOffs(151,0).addBox(-8.62f,-4.6f,-2.7f,4f,1f,9f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_flap_outer",CubeListBuilder.create().texOffs(178,0).addBox(-8.57f,-3.6f,-2.2f,1f,3f,8f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_outer_pocket",CubeListBuilder.create().texOffs(197,0).addBox(-8.72f,0.3f,-0.7f,1f,2f,5f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_closure_strap",CubeListBuilder.create().texOffs(210,0).addBox(-9.42f,-3.3f,1.3f,1f,4f,1f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_brass_buckle",CubeListBuilder.create().texOffs(215,0).addBox(-9.62f,-1.6f,0.95f,1f,2f,2f),PartPose.ZERO);
        bag_left.addOrReplaceChild("left_harness_link",CubeListBuilder.create().texOffs(222,0).addBox(-5.75f,-5.55f,0.3f,1f,2f,3f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_pouch",CubeListBuilder.create().texOffs(231,0).addBox(4.82f,-3.6f,-2.2f,3f,6f,8f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_flap_top",CubeListBuilder.create().texOffs(128,15).addBox(4.62f,-4.6f,-2.7f,4f,1f,9f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_flap_outer",CubeListBuilder.create().texOffs(155,15).addBox(7.57f,-3.6f,-2.2f,1f,3f,8f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_outer_pocket",CubeListBuilder.create().texOffs(174,15).addBox(7.72f,0.3f,-0.7f,1f,2f,5f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_closure_strap",CubeListBuilder.create().texOffs(187,15).addBox(8.42f,-3.3f,1.3f,1f,4f,1f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_brass_buckle",CubeListBuilder.create().texOffs(192,15).addBox(8.62f,-1.6f,0.95f,1f,2f,2f),PartPose.ZERO);
        bag_right.addOrReplaceChild("right_harness_link",CubeListBuilder.create().texOffs(199,15).addBox(4.75f,-5.55f,0.3f,1f,2f,3f),PartPose.ZERO);
        bag_straps.addOrReplaceChild("top_harness",CubeListBuilder.create().texOffs(208,15).addBox(-5.5f,-5.82f,0.3f,11f,1f,3f),PartPose.ZERO);
        bag_straps.addOrReplaceChild("rear_harness",CubeListBuilder.create().texOffs(128,27).addBox(-5.5f,-5.7f,3.85f,11f,1f,2f),PartPose.ZERO);
    }
}
