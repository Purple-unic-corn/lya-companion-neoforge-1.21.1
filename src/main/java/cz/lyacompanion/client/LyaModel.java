package cz.lyacompanion.client;

import cz.lyacompanion.LyaEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

/** Original blocky, bobtail Australian Shepherd. Texture atlas in textures/entity/lya.png. */
public final class LyaModel extends HierarchicalModel<LyaEntity> {
    private final ModelPart root,head,body,leftFront,rightFront,leftBack,rightBack,bagLeft,bagRight,bagStrap;
    public LyaModel(ModelPart root) {
        this.root=root;
        head=root.getChild("head"); body=root.getChild("body");
        leftFront=root.getChild("left_front"); rightFront=root.getChild("right_front");
        leftBack=root.getChild("left_back"); rightBack=root.getChild("right_back");
        bagLeft=body.getChild("bag_left");bagRight=body.getChild("bag_right");bagStrap=body.getChild("bag_strap");
    }
    @Override public ModelPart root(){ return root; }
    public static LayerDefinition createLayer(){
        MeshDefinition mesh=new MeshDefinition();
        PartDefinition root=mesh.getRoot();
        PartDefinition body=root.addOrReplaceChild("body",CubeListBuilder.create().texOffs(0,0).addBox(-5,-5,-8,10,9,16),PartPose.offset(0,13,1));
        body.addOrReplaceChild("ruff",CubeListBuilder.create().texOffs(0,26).addBox(-5.5F,-5,-3,11,10,6),PartPose.offset(0,-0.5F,-6));
        body.addOrReplaceChild("chest_fluff",CubeListBuilder.create().texOffs(0,43).addBox(-4,-2,-2,8,6,4),PartPose.offset(0,3,-7.2F));
        body.addOrReplaceChild("hip_fluff",CubeListBuilder.create().texOffs(92,0).addBox(-5.5F,-4,-3.5F,11,8,7),PartPose.offset(0,0.25F,5));
        body.addOrReplaceChild("bag_left",CubeListBuilder.create().texOffs(0,96).addBox(-7,-3,-3,3,7,9),PartPose.ZERO);
        body.addOrReplaceChild("bag_right",CubeListBuilder.create().texOffs(24,96).addBox(4,-3,-3,3,7,9),PartPose.ZERO);
        body.addOrReplaceChild("bag_strap",CubeListBuilder.create().texOffs(48,96).addBox(-5.4F,-5.5F,-1,10.8F,1,3),PartPose.ZERO);
        PartDefinition head=root.addOrReplaceChild("head",CubeListBuilder.create().texOffs(56,0).addBox(-4,-5,-4,8,8,8),PartPose.offset(0,8,-10));
        head.addOrReplaceChild("muzzle",CubeListBuilder.create().texOffs(56,18).addBox(-2.5F,-1,-8.5F,5,4,5),PartPose.ZERO);
        head.addOrReplaceChild("nose",CubeListBuilder.create().texOffs(80,18).addBox(-2,-0.7F,-9.6F,4,2,2),PartPose.ZERO);
        head.addOrReplaceChild("left_ear",CubeListBuilder.create().texOffs(56,32).addBox(-1,-4,-1.5F,3,5,3),PartPose.offsetAndRotation(3.1F,-4,0,0.07F,0,-0.30F));
        head.addOrReplaceChild("right_ear",CubeListBuilder.create().texOffs(72,32).addBox(-2,-4,-1.5F,3,5,3),PartPose.offsetAndRotation(-3.1F,-4,0,0.07F,0,0.30F));
        // Folded ear tips and cheek fluff provide the silhouette rather than a wolf tail.
        head.addOrReplaceChild("left_ear_tip",CubeListBuilder.create().texOffs(88,32).addBox(-1.5F,-1.5F,-1.5F,3,3,3),PartPose.offsetAndRotation(4.0F,-7,-1,0.55F,0,-0.3F));
        head.addOrReplaceChild("right_ear_tip",CubeListBuilder.create().texOffs(104,32).addBox(-1.5F,-1.5F,-1.5F,3,3,3),PartPose.offsetAndRotation(-4.0F,-7,-1,0.55F,0,0.3F));
        leg(root,"left_front",-3.25F,-5.8F,0,64,0,82);
        leg(root,"right_front",3.25F,-5.8F,20,64,20,82);
        leg(root,"left_back",-3.25F,6,40,64,40,82);
        leg(root,"right_back",3.25F,6,60,64,60,82);
        return LayerDefinition.create(mesh,128,128);
    }
    private static void leg(PartDefinition root,String name,float x,float z,int u,int v,int pu,int pv){
        PartDefinition leg=root.addOrReplaceChild(name,CubeListBuilder.create().texOffs(u,v).addBox(-2,0,-2,4,8,4),PartPose.offset(x,15,z));
        leg.addOrReplaceChild("paw",CubeListBuilder.create().texOffs(pu,pv).addBox(-2,0,-3,4,2,5),PartPose.offset(0,7,0));
    }
    public void mouthPose(com.mojang.blaze3d.vertex.PoseStack pose){
        root.translateAndRotate(pose);
        head.translateAndRotate(pose);
        pose.translate(0,2.4/16.0,-9.6/16.0);
    }
    @Override public void setupAnim(LyaEntity e,float limbSwing,float limbSwingAmount,float age,float yaw,float pitch){
        root.getAllParts().forEach(ModelPart::resetPose);
        bagLeft.visible=bagRight.visible=bagStrap.visible=e.hasSaddlebag();
        head.yRot=yaw*Mth.DEG_TO_RAD;
        head.xRot=pitch*Mth.DEG_TO_RAD;
        if(e.isInSittingPose()){
            body.y=16; body.xRot=-0.28F;
            head.y=10;
            leftFront.y=15; rightFront.y=15;
            leftFront.xRot=-0.15F; rightFront.xRot=-0.15F;
            leftBack.y=20; rightBack.y=20;
            leftBack.z=7; rightBack.z=7;
            leftBack.xRot=-1.05F; rightBack.xRot=-1.05F;
        }else if(e.idlePose()==LyaEntity.IDLE_REST){
            // Belly down, forepaws stretched, hind legs tucked. Breathing remains subtle.
            body.y=19.3f+Mth.sin(age*.12f)*.16f;
            head.y=15.3f+Mth.sin(age*.12f)*.10f;
            head.xRot=.18f+Mth.sin(age*.08f)*.03f;
            head.yRot=Mth.clamp(head.yRot,-.35f,.35f);
            leftFront.y=20.8f;rightFront.y=20.8f;
            leftFront.xRot=-1.38f;rightFront.xRot=-1.38f;
            leftBack.y=20.6f;rightBack.y=20.6f;
            leftBack.z=5.0f;rightBack.z=5.0f;
            leftBack.xRot=1.38f;rightBack.xRot=1.38f;
            leftBack.zRot=-.15f;rightBack.zRot=.15f;
        }else if(e.idlePose()==LyaEntity.IDLE_STRETCH){
            // A natural play-bow stretch: chest low, rear upright and forepaws extended.
            body.y=15.5f;body.xRot=-.28f;head.y=13.0f;head.xRot=.24f;
            leftFront.y=19.5f;rightFront.y=19.5f;
            leftFront.xRot=-1.05f;rightFront.xRot=-1.05f;
            leftBack.xRot=.18f;rightBack.xRot=.18f;
        }else{
            float s=Mth.cos(limbSwing*0.6662F)*1.3F*limbSwingAmount;
            leftFront.xRot=s; rightBack.xRot=s;
            rightFront.xRot=-s; leftBack.xRot=-s;
            if(e.idlePose()==LyaEntity.IDLE_SNIFF||e.currentOrder()==cz.lyacompanion.LyaOrder.SEARCH){
                // Lower the muzzle and make small scanning motions, even while walking.
                head.y=10.4f+Mth.sin(age*.45f)*.28f;
                head.xRot=.55f+Mth.sin(age*.33f)*.10f;
                head.yRot=Mth.sin(age*.16f)*.30f;
            }else if(e.idlePose()==LyaEntity.IDLE_TILT){head.zRot=.25f*Mth.sin(age*.12f);head.xRot=-.12f;}
            else if(limbSwingAmount<.05F) head.zRot=Mth.sin(age*0.06F)*0.035F;
        }
        if(e.happyPose()&&limbSwingAmount<.15f&&e.idlePose()!=LyaEntity.IDLE_REST){
            head.zRot=.20f*Mth.sin(age*.28f);head.xRot-=.10f;
        }
    }
}
