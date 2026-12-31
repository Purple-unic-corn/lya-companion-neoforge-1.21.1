package cz.lyacompanion.client;

import cz.lyacompanion.LyaMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import cz.lyacompanion.LyaEntity;
import cz.lyacompanion.LyaAge;
import java.util.HashMap;
import java.util.Map;
import cz.lyacompanion.LyaCharmKeyPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import org.lwjgl.glfw.GLFW;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
public final class LyaClient implements ClientModInitializer {
    private static int renderCapacity(LyaEntity e){
        int capacity=e.bagCapacity();
        return capacity==4||capacity==8||capacity==12?Math.min(capacity,e.ageStage().maxBag):e.ageStage().maxBag;
    }
    private static String modelKey(LyaAge age,int capacity){return age.key()+"_"+capacity;}
    private static ModelLayerLocation layer(LyaAge age,int capacity){return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"lya_"+modelKey(age,capacity)),"main");}
    private static final KeyMapping CHARM_KEY=new KeyMapping("key.lyacompanion.charm",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_R,"key.categories.lyacompanion");
    private static final KeyMapping ORDER_KEY=new KeyMapping("key.lyacompanion.orders",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_G,"key.categories.lyacompanion");
    private static final KeyMapping INVENTORY_KEY=new KeyMapping("key.lyacompanion.inventory",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_B,"key.categories.lyacompanion");
    @Override public void onInitializeClient(){
        layers();
        EntityRendererRegistry.register(LyaMod.LYA.get(),Renderer::new);
        KeyBindingHelper.registerKeyBinding(CHARM_KEY);
        KeyBindingHelper.registerKeyBinding(INVENTORY_KEY);
        KeyBindingHelper.registerKeyBinding(ORDER_KEY);
        MenuScreens.register(LyaMod.INVENTORY_MENU.get(),LyaInventoryScreen::new);
        MenuScreens.register(LyaMod.SKILLS_MENU.get(),LyaSkillsScreen::new);
        ClientTickEvents.END_CLIENT_TICK.register(mc->keyTick());
    }
    private void keyTick(){
        Minecraft mc=Minecraft.getInstance();
        boolean canSend=mc.player!=null && mc.getConnection()!=null && mc.screen==null;
        while(ORDER_KEY.consumeClick()){
            if(!canSend||!ORDER_KEY.isDown()||mc.level==null)continue;
            var dogs=mc.level.getEntitiesOfClass(LyaEntity.class,mc.player.getBoundingBox().inflate(24),
                d->d.isAlive()&&mc.player.getUUID().equals(d.getOwnerUUID())&&d.distanceToSqr(mc.player)<=24*24);
            var dog=dogs.stream().min(java.util.Comparator.comparingDouble(mc.player::distanceToSqr)).orElse(null);
            if(dog==null)mc.player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.lyacompanion.call_first"),true);
            else {mc.setScreen(new LyaOrderScreen(ORDER_KEY,dog));canSend=false;}
        }
        while(INVENTORY_KEY.consumeClick()) if(canSend) ClientPlayNetworking.send(new cz.lyacompanion.LyaInventoryPayload());
        boolean searched=false;
        while(CHARM_KEY.consumeClick()){
            if(canSend && !searched){
                ClientPlayNetworking.send(new LyaCharmKeyPayload(mc.player.isShiftKeyDown()));
                searched=true;
            }
        }
    }
    private void layers(){
        for(LyaAge age:LyaAge.values())for(int capacity=4;capacity<=age.maxBag;capacity+=4){
            final int size=capacity;EntityModelLayerRegistry.registerModelLayer(layer(age,size),()->LyaModel.createLayer(age,size));
        }
    }
    private static final class Renderer extends MobRenderer<LyaEntity,LyaModel> {
        private final Map<String,LyaModel> models=new HashMap<>();
        Renderer(EntityRendererProvider.Context ctx) {
            super(ctx,new LyaModel(ctx.bakeLayer(layer(LyaAge.ADULT,12)),LyaAge.ADULT),0.5F);
            models.put(modelKey(LyaAge.ADULT,12),model);
            for(LyaAge age:LyaAge.values())for(int capacity=4;capacity<=age.maxBag;capacity+=4){
                if(age==LyaAge.ADULT&&capacity==12)continue;
                models.put(modelKey(age,capacity),new LyaModel(ctx.bakeLayer(layer(age,capacity)),age));
            }
            addLayer(new net.minecraft.client.renderer.entity.layers.RenderLayer<LyaEntity,LyaModel>(this){
                @Override public void render(com.mojang.blaze3d.vertex.PoseStack pose,net.minecraft.client.renderer.MultiBufferSource buffers,int light,LyaEntity dog,float limb,float amount,float partial,float age,float yaw,float pitch){
                    if(dog.mouthItem().isEmpty()) return;
                    pose.pushPose();
                    getParentModel().mouthPose(pose);
                    pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90));
                    pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(20));
                    float itemScale=.55f*dog.ageStage().scale;pose.scale(itemScale,itemScale,itemScale);
                    ctx.getItemInHandRenderer().renderItem(dog,dog.mouthItem(),net.minecraft.world.item.ItemDisplayContext.GROUND,false,pose,buffers,light);
                    pose.popPose();
                }
            }); }
        @Override public void render(LyaEntity e,float yaw,float partial,com.mojang.blaze3d.vertex.PoseStack pose,net.minecraft.client.renderer.MultiBufferSource buffers,int light){
            model=models.get(modelKey(e.ageStage(),renderCapacity(e)));
            super.render(e,yaw,partial,pose,buffers,light);
            LyaWarningRenderer.render(e,partial,pose,buffers);
        }
        @Override protected float getShadowRadius(LyaEntity e){return super.getShadowRadius(e)*e.ageStage().scale;}
        @Override protected void scale(LyaEntity e,com.mojang.blaze3d.vertex.PoseStack pose,float partial){ pose.scale(.8F,.8F,.8F); }
        @Override protected boolean shouldShowName(LyaEntity e){
            var mc=Minecraft.getInstance();
            if(mc.player!=null && mc.player.isShiftKeyDown() && mc.crosshairPickEntity==e && mc.player.distanceToSqr(e)<64) return true;
            return super.shouldShowName(e);
        }
        @Override protected void renderNameTag(LyaEntity e,net.minecraft.network.chat.Component name,com.mojang.blaze3d.vertex.PoseStack pose,net.minecraft.client.renderer.MultiBufferSource buffers,int light,float partial){
            if(e.prestigeBadge()>0)name=name.copy().append(net.minecraft.network.chat.Component.literal(" ★ P"+e.prestigeBadge()).withStyle(style->style.withColor(0xffcc66)));
            super.renderNameTag(e,name,pose,buffers,light,partial);
            var mc=Minecraft.getInstance();
            if(mc.player==null||!mc.player.isShiftKeyDown()||mc.crosshairPickEntity!=e||mc.player.distanceToSqr(e)>=64) return;
            var hearts=net.minecraft.network.chat.Component.empty();
            int hp=(int)Math.ceil(e.getHealth()), total=(int)Math.ceil(e.getMaxHealth()/2);
            for(int i=0;i<total;i++){
                String symbol=hp>=i*2+2?"♥":hp==i*2+1?"♥":"♡";
                int color=hp>=i*2+2?0xff454e:hp==i*2+1?0xffa0a4:0x9a9a9a;
                hearts.append(net.minecraft.network.chat.Component.literal(symbol).withStyle(style->style.withColor(color)));
            }
            hearts.append(net.minecraft.network.chat.Component.literal(" "+hp+"/"+(int)e.getMaxHealth()).withStyle(style->style.withColor(0xffffff)));
            pose.pushPose(); pose.translate(0,.27,0);
            super.renderNameTag(e,hearts,pose,buffers,light,partial);
            pose.popPose();
        }
        @Override public ResourceLocation getTextureLocation(LyaEntity e){return ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"textures/entity/lya_"+modelKey(e.ageStage(),renderCapacity(e))+".png");}
    }
}
