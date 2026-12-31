package cz.lyacompanion.client;

import cz.lyacompanion.LyaEntity;
import cz.lyacompanion.LyaMod;
import cz.lyacompanion.LyaOrder;
import cz.lyacompanion.LyaOrderPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import org.lwjgl.glfw.GLFW;

/** Non-pausing, hold-and-release radial commands with vanilla-style pixel buttons. */
final class LyaOrderScreen extends Screen {
    private static final float BASE_W=258, BASE_H=228;
    private static final int[] DX={0,76,76,0,-76,-76};
    private static final int[] DY={-69,-31,31,69,31,-31};
    private final KeyMapping key;
    private final int dogId;
    private boolean centered, sent;
    LyaOrderScreen(KeyMapping key,LyaEntity dog){
        super(Component.translatable("command.lyacompanion.title"));this.key=key;dogId=dog.getId();
    }
    private LyaEntity dog(){
        if(minecraft==null||minecraft.level==null||minecraft.player==null)return null;
        return minecraft.level.getEntity(dogId) instanceof LyaEntity e&&e.isAlive()&&
            minecraft.player.getUUID().equals(e.getOwnerUUID())&&minecraft.player.distanceToSqr(e)<=24*24?e:null;
    }
    private float scale(){return Math.min(1f,Math.min(width/BASE_W,height/BASE_H));}
    @Override protected void init(){
        if(!centered&&minecraft!=null){
            centered=true;var window=minecraft.getWindow();
            GLFW.glfwSetCursorPos(window.getWindow(),window.getScreenWidth()/2.0,window.getScreenHeight()/2.0);
        }
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void tick(){if(dog()==null||minecraft==null||!minecraft.isWindowActive())onClose();}
    private static Component tr(String name,Object... args){return Component.translatable("command.lyacompanion."+name,args);}
    private LyaOrder selected(double mx,double my){return LyaOrder.fromDirection((mx-width/2.0)/scale(),(my-height/2.0)/scale());}
    private void confirm(){
        if(!sent&&dog()!=null&&minecraft!=null&&minecraft.getConnection()!=null){
            var window=minecraft.getWindow();
            double mx=minecraft.mouseHandler.xpos()*width/window.getScreenWidth();
            double my=minecraft.mouseHandler.ypos()*height/window.getScreenHeight();
            LyaOrder chosen=selected(mx,my);
            if(chosen==LyaOrder.SEARCH){
                sent=true;minecraft.setScreen(new LyaTrackScreen(dogId));return;
            }
            if(chosen!=null){sent=true;ClientPlayNetworking.send(new LyaOrderPayload(chosen.ordinal()));}
        }
        onClose();
    }
    @Override public boolean keyReleased(int code,int scan,int mods){
        if(key.matches(code,scan)){confirm();return true;}
        return super.keyReleased(code,scan,mods);
    }
    @Override public boolean mouseReleased(double x,double y,int button){
        if(key.matchesMouse(button)){confirm();return true;}
        return super.mouseReleased(x,y,button);
    }
    private void tile(GuiGraphics g,int x,int y,int w,int h,boolean highlight){
        g.fill(x+2,y+2,x+w+2,y+h+2,0xc0202020);
        g.fill(x,y,x+w,y+h,0xff292929);
        g.fill(x+1,y+1,x+w-1,y+h-1,highlight?0xffd4dea8:0xffc6c6c6);
        g.fill(x+1,y+1,x+w-1,y+2,highlight?0xffefffb0:0xffffffff);
        g.fill(x+1,y+1,x+2,y+h-1,highlight?0xffefffb0:0xffffffff);
        g.fill(x+1,y+h-2,x+w-1,y+h-1,highlight?0xff748b53:0xff555555);
        g.fill(x+w-2,y+1,x+w-1,y+h-1,highlight?0xff748b53:0xff555555);
    }
    private void icon(GuiGraphics g,String path,int x,int y,int size){
        int textureSize = path.equals("commands/stay") ? 32 : 16;
        g.blit(ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"textures/gui/"+path+".png"),x,y,size,size,0,0,textureSize,textureSize,textureSize,textureSize);
    }
    private void centeredText(GuiGraphics g,Component text,int x,int y,int limit,int color){
        int w=font.width(text);
        float s=Math.min(1f,limit/(float)Math.max(1,w));
        g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(s,s,1);
        g.drawString(font,text,-w/2,0,color,false);g.pose().popPose();
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        g.fill(0,0,width,height,0x77000000);
        LyaOrder hovered=selected(mx,my);
        LyaEntity dog=dog();
        g.pose().pushPose();g.pose().translate(width/2f,height/2f,0);g.pose().scale(scale(),scale(),1);
        // Pixel-spoke connectors sit behind the buttons.
        for(int i=0;i<DX.length;i++){
            int steps=Math.max(Math.abs(DX[i]),Math.abs(DY[i]));
            for(int j=0;j<=steps;j++){int x=DX[i]*j/steps,y=DY[i]*j/steps;g.fill(x,y,x+2,y+2,0xbbc5c5c5);}
        }
        centeredText(g,getTitle(),0,-108,240,0xffffffff);
        tile(g,-30,-28,60,56,hovered==null);
        icon(g,"inventory_paw_glyph",-14,-23,28);
        centeredText(g,Component.literal("Lya"),0,6,56,0xff292929);
        centeredText(g,dog==null?tr("unavailable"):tr(dog.currentOrder().key),0,17,56,0xff315b2d);
        for(LyaOrder order:LyaOrder.values()){
            int i=order.ordinal(),x=DX[i],y=DY[i];
            tile(g,x-30,y-18,60,36,hovered==order);
            icon(g,order.icon,x-10,y-15,20);
            centeredText(g,tr(order.key),x,y+8,55,0xff222222);
        }
        centeredText(g,hovered==null?tr("cancel"):tr(hovered.key+".desc"),0,91,251,0xffffffff);
        centeredText(g,tr("release",key.getTranslatedKeyMessage()),0,103,251,0xffeeeeee);
        g.pose().popPose();
    }
}
