package cz.lyacompanion.client;

import cz.lyacompanion.LyaEntity;
import cz.lyacompanion.LyaAge;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

/** Original blocky, bobtail Australian Shepherd. Texture atlas in textures/entity/lya.png. */
public final class LyaModel extends HierarchicalModel<LyaEntity> {
    private final ModelPart root,head,body,leftFront,rightFront,leftBack,rightBack,saddlebag;
    private final LyaAge stage;
    public LyaModel(ModelPart root,LyaAge stage) {
        this.root=root;this.stage=stage;
        head=root.getChild("head"); body=root.getChild("body");
        leftFront=root.getChild("left_front"); rightFront=root.getChild("right_front");
        leftBack=root.getChild("left_back"); rightBack=root.getChild("right_back");
        saddlebag=body.getChild("saddlebag");
    }
    @Override public ModelPart root(){ return root; }
    public static LayerDefinition createLayer(LyaAge age,int capacity){return LyaModelGeometry.layer(age,capacity);}
    public void mouthPose(com.mojang.blaze3d.vertex.PoseStack pose){
        root.translateAndRotate(pose);
        head.translateAndRotate(pose);
        pose.translate(0,(stage==LyaAge.PUPPY?1.9:2.4)/16.0,(stage==LyaAge.PUPPY?-7.7:stage==LyaAge.TEEN?-8.9:-9.6)/16.0);
    }
    @Override public void setupAnim(LyaEntity e,float limbSwing,float limbSwingAmount,float age,float yaw,float pitch){
        root.getAllParts().forEach(ModelPart::resetPose);
        saddlebag.visible=e.hasSaddlebag();
        float size=stage.scale;
        head.yRot=yaw*Mth.DEG_TO_RAD;
        head.xRot=pitch*Mth.DEG_TO_RAD;
        if(e.isInSittingPose()){
            body.y+=3*size; body.xRot=-0.28F;
            head.y+=2*size;
            // Front legs remain at their age-specific standing pivot.
            leftFront.xRot=-0.15F; rightFront.xRot=-0.15F;
            leftBack.y+=5*size; rightBack.y+=5*size;
            leftBack.z+=size; rightBack.z+=size;
            leftBack.xRot=-1.05F; rightBack.xRot=-1.05F;
        }else if(e.idlePose()==LyaEntity.IDLE_REST){
            // Belly down, forepaws stretched, hind legs tucked. Breathing remains subtle.
            body.y+=(6.3f+Mth.sin(age*.12f)*.16f)*size;
            head.y+=(7.3f+Mth.sin(age*.12f)*.10f)*size;
            head.xRot=.18f+Mth.sin(age*.08f)*.03f;
            head.yRot=Mth.clamp(head.yRot,-.35f,.35f);
            leftFront.y+=5.8f*size;rightFront.y+=5.8f*size;
            leftFront.xRot=-1.38f;rightFront.xRot=-1.38f;
            leftBack.y+=5.6f*size;rightBack.y+=5.6f*size;
            leftBack.z-=size;rightBack.z-=size;
            leftBack.xRot=1.38f;rightBack.xRot=1.38f;
            leftBack.zRot=-.15f;rightBack.zRot=.15f;
        }else if(e.idlePose()==LyaEntity.IDLE_STRETCH){
            // A natural play-bow stretch: chest low, rear upright and forepaws extended.
            body.y+=2.5f*size;body.xRot=-.28f;head.y+=5*size;head.xRot=.24f;
            leftFront.y+=4.5f*size;rightFront.y+=4.5f*size;
            leftFront.xRot=-1.05f;rightFront.xRot=-1.05f;
            leftBack.xRot=.18f;rightBack.xRot=.18f;
        }else{
            float s=Mth.cos(limbSwing*0.6662F/size)*1.3F*limbSwingAmount;
            leftFront.xRot=s; rightBack.xRot=s;
            rightFront.xRot=-s; leftBack.xRot=-s;
            if(e.idlePose()==LyaEntity.IDLE_SNIFF||e.currentOrder()==cz.lyacompanion.LyaOrder.SEARCH){
                // Lower the muzzle and make small scanning motions, even while walking.
                head.y+=(2.4f+Mth.sin(age*.45f)*.28f)*size;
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
