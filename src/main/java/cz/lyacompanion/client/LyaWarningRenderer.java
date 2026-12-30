package cz.lyacompanion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import cz.lyacompanion.LyaEntity;
import cz.lyacompanion.LyaMod;
import cz.lyacompanion.LyaWarnings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import org.joml.Matrix4f;

/** One depth-tested world-space speech bubble. No font/emoji pack required. */
final class LyaWarningRenderer {
    private static ResourceLocation texture(String name){
        return ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"textures/gui/status/"+name+".png");
    }
    private static final ResourceLocation[][] BUBBLES=new ResourceLocation[3][3];
    static {
        for(int health=0;health<3;health++) for(int hunger=0;hunger<3;hunger++)
            if(health!=0 || hunger!=0) BUBBLES[health][hunger]=texture("bubble_"+health+"_"+hunger);
    }
    private static final double MAX_DISTANCE_SQUARED=24*24;
    private LyaWarningRenderer(){}

    static void render(RenderLivingEvent.Post<?,?> event){
        if(!(event.getEntity() instanceof LyaEntity dog) || !dog.isAlive()) return;
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null || mc.level!=dog.level() || mc.screen!=null || mc.options.hideGui
            || !mc.player.getUUID().equals(dog.getOwnerUUID()) || dog.isInvisibleTo(mc.player)
            || mc.player.distanceToSqr(dog)>MAX_DISTANCE_SQUARED) return;
        int hunger=dog.hungerWarning(), health=dog.healthWarning();
        if(hunger==LyaWarnings.NONE && health==LyaWarnings.NONE) return;
        if(!mc.player.hasLineOfSight(dog)) return;

        Vec3 anchor=dog.getAttachments().getNullable(EntityAttachment.NAME_TAG,0,dog.getViewYRot(event.getPartialTick()));
        if(anchor==null) anchor=new Vec3(0,dog.getBbHeight(),0);
        boolean detailed=mc.player.isShiftKeyDown() && mc.crosshairPickEntity==dog && mc.player.distanceToSqr(dog)<64;
        PoseStack pose=event.getPoseStack();
        pose.pushPose();
        // Clear the ordinary nameplate and the additional Shift health row.
        pose.translate(anchor.x,anchor.y+(detailed?.86:.59),anchor.z);
        pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        pose.scale(.025f,-.025f,.025f);
        Matrix4f matrix=pose.last().pose();
        MultiBufferSource buffers=event.getMultiBufferSource();
        int width=health!=LyaWarnings.NONE&&hunger!=LyaWarnings.NONE?38:22;
        bubble(matrix,buffers,BUBBLES[health][hunger],width);
        pose.popPose();
    }

    private static void bubble(Matrix4f matrix,MultiBufferSource buffers,ResourceLocation texture,int width){
        VertexConsumer vertices=buffers.getBuffer(RenderType.text(texture));
        float x=-width/2f;
        vertex(vertices,matrix,x,0,0,1);
        vertex(vertices,matrix,x+width,0,1,1);
        vertex(vertices,matrix,x+width,-20,1,0);
        vertex(vertices,matrix,x,-20,0,0);
    }
    private static void vertex(VertexConsumer buffer,Matrix4f matrix,float x,float y,float u,float v){
        buffer.addVertex(matrix,x,y,0).setColor(255,255,255,255).setUv(u,v).setLight(LightTexture.FULL_BRIGHT);
    }
}
