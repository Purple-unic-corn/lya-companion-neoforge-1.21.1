package cz.lyacompanion.client;

import cz.lyacompanion.LyaEntity;
import cz.lyacompanion.LyaMod;
import cz.lyacompanion.LyaSearchPayload;
import cz.lyacompanion.LyaTrackTarget;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Second wheel opens on Search; a category opens its native-style list of targets. */
final class LyaTrackScreen extends Screen {
    private static final int[] DX={0,76,76,0,-76,-76},DY={-69,-31,31,69,31,-31};
    private final int dogId;
    private LyaTrackTarget category;
    private boolean sent;
    LyaTrackScreen(int dogId){super(tr("title"));this.dogId=dogId;}
    private static Component tr(String key,Object... values){return Component.translatable("track.lyacompanion."+key,values);}
    private static Component label(LyaTrackTarget target){return tr(target.key());}
    private LyaEntity dog(){
        if(minecraft==null||minecraft.level==null||minecraft.player==null)return null;
        return minecraft.level.getEntity(dogId) instanceof LyaEntity dog&&dog.isAlive()&&
            minecraft.player.getUUID().equals(dog.getOwnerUUID())&&minecraft.player.distanceToSqr(dog)<=24*24?dog:null;
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void tick(){if(dog()==null||minecraft==null||!minecraft.isWindowActive())onClose();}
    private float scale(){return Math.min(1f,Math.min(width/268f,height/228f));}
    private double px(double x){return (x-width/2.0)/scale();}
    private double py(double y){return (y-height/2.0)/scale();}
    private int rank(){LyaEntity dog=dog();return dog==null?0:dog.searchRank();}
    private static String roman(int rank){return switch(rank){case 1->"I";case 2->"II";case 3->"III";default->"0";};}
    private boolean sampleReady(){return minecraft!=null&&minecraft.player!=null&&!minecraft.player.getMainHandItem().isEmpty();}
    private boolean enabled(LyaTrackTarget target){return target.unlocked(rank())&&(target!=LyaTrackTarget.SAMPLE||sampleReady());}
    private void send(LyaTrackTarget target){
        if(!sent&&dog()!=null&&enabled(target)&&minecraft.getConnection()!=null){
            sent=true;ClientPlayNetworking.send(new LyaSearchPayload(target.ordinal()));onClose();
        }
    }
    private List<LyaTrackTarget> targets(){
        var out=new ArrayList<LyaTrackTarget>();out.add(category);out.addAll(category.children());return out;
    }
    private static boolean inside(double x,double y,int left,int top,int w,int h){return x>=left&&x<left+w&&y>=top&&y<top+h;}
    private LyaTrackTarget hovered(double x,double y){
        if(category==null){
            var categories=LyaTrackTarget.categories();
            for(int i=0;i<categories.length;i++)if(inside(x,y,DX[i]-32,DY[i]-18,64,36))return categories[i];
        }else{
            List<LyaTrackTarget> entries=targets();
            for(int i=0;i<entries.size();i++)if(inside(x,y,-124+126*(i%2),-77+27*(i/2),122,25))return entries.get(i);
        }
        return null;
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(button!=0)return false;
        double x=px(mx),y=py(my);
        if(category==null&&inside(x,y,-30,-28,60,56)){onClose();return true;}
        if(category!=null&&inside(x,y,-125,92,65,17)){category=null;return true;}
        var hit=hovered(x,y);
        if(hit==null)return false;
        if(category==null&&hit!=LyaTrackTarget.ALL){category=hit;return true;}
        if(enabled(hit))send(hit);
        return true;
    }
    @Override public boolean keyPressed(int code,int scan,int mods){
        if(code==org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE&&category!=null){category=null;return true;}
        return super.keyPressed(code,scan,mods);
    }
    private void tile(GuiGraphics g,int x,int y,int w,int h,boolean hover,boolean enabled){
        g.fill(x+2,y+2,x+w+2,y+h+2,0xc0202020);g.fill(x,y,x+w,y+h,0xff292929);
        g.fill(x+1,y+1,x+w-1,y+h-1,!enabled?0xff969696:hover?0xffd4dea8:0xffc6c6c6);
        g.fill(x+1,y+1,x+w-1,y+2,hover&&enabled?0xffefffb0:0xffeeeeee);
        g.fill(x+1,y+1,x+2,y+h-1,hover&&enabled?0xffefffb0:0xffeeeeee);
        g.fill(x+1,y+h-2,x+w-1,y+h-1,hover&&enabled?0xff748b53:0xff555555);
        g.fill(x+w-2,y+1,x+w-1,y+h-1,hover&&enabled?0xff748b53:0xff555555);
    }
    private void txt(GuiGraphics g,Component text,int x,int y,int max,int color,boolean center){
        int w=font.width(text);float s=Math.min(1f,max/(float)Math.max(1,w));
        g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(s,s,1);
        g.drawString(font,text,center?-w/2:0,0,color,false);g.pose().popPose();
    }
    private void icon(GuiGraphics g,LyaTrackTarget t,int x,int y){
        ItemStack item=t==LyaTrackTarget.SAMPLE&&sampleReady()?minecraft.player.getMainHandItem():new ItemStack(t.icon);
        g.renderItem(item,x,y);
    }
    private void lock(GuiGraphics g,int x,int y){
        g.blit(ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"textures/gui/skills/lock.png"),x,y,10,10,0,0,16,16,16,16);
    }
    private Component description(LyaTrackTarget h){
        if(h==null)return tr(category==null?"choose_category":"choose_target");
        if(!h.unlocked(rank()))return tr("locked",roman(h.rank));
        if(h==LyaTrackTarget.SAMPLE)return sampleReady()?tr("sample_description",minecraft.player.getMainHandItem().getHoverName()):tr("sample_empty");
        if(category==null&&h!=LyaTrackTarget.ALL)return tr("open_category");
        return tr("start",h==category?tr("any"):label(h));
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        g.fill(0,0,width,height,0x77000000);
        double x=px(mx),y=py(my);
        LyaTrackTarget h=hovered(x,y);
        g.pose().pushPose();g.pose().translate(width/2f,height/2f,0);g.pose().scale(scale(),scale(),1);
        txt(g,category==null?getTitle():label(category),0,-108,254,0xffffffff,true);
        txt(g,tr("rank",roman(rank())),0,-96,250,0xffdbebaf,true);
        if(category==null){
            for(int i=0;i<DX.length;i++){
                int steps=Math.max(Math.abs(DX[i]),Math.abs(DY[i]));
                for(int j=0;j<=steps;j++){int bx=DX[i]*j/steps,by=DY[i]*j/steps;g.fill(bx,by,bx+2,by+2,0xbbc5c5c5);}
            }
            tile(g,-30,-28,60,56,inside(x,y,-30,-28,60,56),true);
            g.blit(ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"textures/gui/inventory_paw_glyph.png"),-14,-23,28,28,0,0,16,16,16,16);
            txt(g,Component.literal("Lya"),0,6,56,0xff292929,true);txt(g,tr("cancel"),0,17,56,0xff555555,true);
            var cats=LyaTrackTarget.categories();
            for(int i=0;i<cats.length;i++){
                var t=cats[i];int bx=DX[i],by=DY[i];
                tile(g,bx-32,by-18,64,36,h==t,true);icon(g,t,bx-8,by-14);
                txt(g,label(t),bx,by+6,60,0xff292929,true);
            }
            txt(g,description(h),0,99,260,0xffffffff,true);
        }else{
            tile(g,-130,-86,260,177,false,true);
            List<LyaTrackTarget> entries=targets();
            for(int i=0;i<entries.size();i++){
                var t=entries.get(i);int bx=-124+126*(i%2),by=-77+27*(i/2);
                boolean on=enabled(t);
                tile(g,bx,by,122,25,h==t,on);icon(g,t,bx+4,by+4);
                txt(g,t==category?tr("any"):label(t),bx+24,by+4,91,on?0xff252525:0xff4b4b4b,false);
                txt(g,t.rank==0?tr("available"):tr("rank",roman(t.rank)),bx+24,by+15,78,0xff535353,false);
                if(!on)lock(g,bx+108,by+12);
            }
            tile(g,-125,92,65,17,inside(x,y,-125,92,65,17),true);
            txt(g,tr("back"),-93,96,60,0xff292929,true);
            txt(g,description(h),35,96,185,0xffffffff,true);
        }
        g.pose().popPose();
    }
}
