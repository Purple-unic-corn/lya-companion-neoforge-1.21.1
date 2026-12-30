package cz.lyacompanion.client;

import cz.lyacompanion.LyaMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import cz.lyacompanion.LyaEntity;
import cz.lyacompanion.LyaCharmKeyPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@Mod(value=LyaMod.ID, dist=Dist.CLIENT)
public final class LyaClient {
    public static final ModelLayerLocation LAYER=new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"lya"),"main");
    private static final KeyMapping CHARM_KEY=new KeyMapping("key.lyacompanion.charm",KeyConflictContext.IN_GAME,InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_R,"key.categories.lyacompanion");
    private static final KeyMapping SEARCH_KEY=new KeyMapping("key.lyacompanion.search",KeyConflictContext.IN_GAME,KeyModifier.SHIFT,InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_R,"key.categories.lyacompanion");
    private static final KeyMapping ORDER_KEY=new KeyMapping("key.lyacompanion.orders",KeyConflictContext.IN_GAME,InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_G,"key.categories.lyacompanion");
    private static final KeyMapping INVENTORY_KEY=new KeyMapping("key.lyacompanion.inventory",KeyConflictContext.IN_GAME,InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_B,"key.categories.lyacompanion");
    public LyaClient(IEventBus bus) {
        bus.addListener(this::layers);
        bus.addListener(this::renderers);
        bus.addListener(this::keys);
        bus.addListener((net.neoforged.neoforge.client.event.RegisterMenuScreensEvent e)->{
            e.register(LyaMod.INVENTORY_MENU.get(),LyaInventoryScreen::new);
            e.register(LyaMod.SKILLS_MENU.get(),LyaSkillsScreen::new);
        });
        NeoForge.EVENT_BUS.addListener(this::keyTick);
        NeoForge.EVENT_BUS.addListener(LyaWarningRenderer::render);
    }
    private void keys(RegisterKeyMappingsEvent event){event.register(CHARM_KEY);event.register(SEARCH_KEY);event.register(INVENTORY_KEY);event.register(ORDER_KEY);}
    private void keyTick(ClientTickEvent.Post event){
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
        while(INVENTORY_KEY.consumeClick()) if(canSend) PacketDistributor.sendToServer(new cz.lyacompanion.LyaInventoryPayload());
        boolean searched=false;
        while(SEARCH_KEY.consumeClick()){
            if(canSend && !searched){PacketDistributor.sendToServer(new LyaCharmKeyPayload(true));searched=true;}
        }
        while(CHARM_KEY.consumeClick()){
            if(canSend && !searched){
                PacketDistributor.sendToServer(new LyaCharmKeyPayload(mc.player.isShiftKeyDown()));
                searched=true;
            }
        }
    }
    private void layers(EntityRenderersEvent.RegisterLayerDefinitions e){ e.registerLayerDefinition(LAYER,LyaModel::createLayer); }
    private void renderers(EntityRenderersEvent.RegisterRenderers e){ e.registerEntityRenderer(LyaMod.LYA.get(),Renderer::new); }
    private static final class Renderer extends MobRenderer<LyaEntity,LyaModel> {
        private static final ResourceLocation TEX=ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"textures/entity/lya.png");
        Renderer(EntityRendererProvider.Context ctx) { super(ctx,new LyaModel(ctx.bakeLayer(LAYER)),0.5F);
            addLayer(new net.minecraft.client.renderer.entity.layers.RenderLayer<LyaEntity,LyaModel>(this){
                @Override public void render(com.mojang.blaze3d.vertex.PoseStack pose,net.minecraft.client.renderer.MultiBufferSource buffers,int light,LyaEntity dog,float limb,float amount,float partial,float age,float yaw,float pitch){
                    if(dog.mouthItem().isEmpty()) return;
                    pose.pushPose();
                    getParentModel().mouthPose(pose);
                    pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90));
                    pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(20));
                    pose.scale(.55f,.55f,.55f);
                    ctx.getItemInHandRenderer().renderItem(dog,dog.mouthItem(),net.minecraft.world.item.ItemDisplayContext.GROUND,false,pose,buffers,light);
                    pose.popPose();
                }
            }); }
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
        @Override public ResourceLocation getTextureLocation(LyaEntity e){ return TEX; }
    }
}
