package cz.lyacompanion.client;

import cz.lyacompanion.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import java.util.ArrayList;
import java.util.List;

/** Skill-tree tab matching the approved 288x224 mockup. All purchases are validated by the server. */
public final class LyaSkillsScreen extends LyaOverlayScreen<LyaSkillsMenu> {
    private static final int HEADER_GRAY=0xff777777, CARD_GRAY=0xffc6c6c6, MUTED_GRAY=0xffb8b8b8;
    private boolean prestigeView;
    public LyaSkillsScreen(LyaSkillsMenu menu,Inventory inventory,Component title){
        super(menu,inventory,title,menu.fromInventory());imageWidth=LyaSkillsMenu.WIDTH;imageHeight=LyaSkillsMenu.HEIGHT;
    }
    private static net.minecraft.network.chat.MutableComponent tr(String key,Object...args){return Component.translatable("skills.lyacompanion."+key,args);}
    private static Component skillName(LyaSkill s){return Component.translatable("skill.lyacompanion."+s.key());}
    private static net.minecraft.network.chat.MutableComponent masterName(LyaMastery m){return Component.translatable("master.lyacompanion."+m.key());}
    @Override protected void init(){
        super.init();
        addRenderableWidget(Button.builder(tr("equipment"),b->press(LyaSkillsMenu.BACK)).bounds(leftPos+7,topPos+5,63,18).build());
        var active=addRenderableWidget(Button.builder(tr("tab"),b->{}).bounds(leftPos+70,topPos+3,79,20).build());
        active.active=false;
    }
    private void press(int id){if(minecraft.gameMode!=null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){}
    private static void box(GuiGraphics g,int x,int y,int w,int h,int fill,int border,int shine,int shade){
        g.fill(x,y,x+w,y+h,border);g.fill(x+1,y+1,x+w-1,y+h-1,fill);
        g.fill(x+1,y+1,x+w-1,y+2,shine);g.fill(x+1,y+1,x+2,y+h-1,shine);
        g.fill(x+1,y+h-2,x+w-1,y+h-1,shade);g.fill(x+w-2,y+1,x+w-1,y+h-1,shade);
    }
    private static void slot(GuiGraphics g,int x,int y,int size){
        g.fill(x,y,x+size,y+size,0xff8b8b8b);
        g.fill(x,y,x+size,y+1,0xff373737);g.fill(x,y,x+1,y+size,0xff373737);
        g.fill(x,y+size-1,x+size,y+size,0xffffffff);g.fill(x+size-1,y,x+size,y+size,0xffffffff);
    }
    private static void skillIcon(GuiGraphics g,String name,boolean muted,int x,int y,int size){
        g.blit(icon(name,muted),x,y,size,size,0,0,32,32,32,32);
    }
    private void text(GuiGraphics g,Component text,int x,int y,int max,int color,boolean center){
        int w=font.width(text);
        float scale=Math.min(1f,max/(float)Math.max(1,w));
        g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(scale,scale,1);
        g.drawString(font,text,center?-w/2:0,0,color,false);g.pose().popPose();
    }
    private static ResourceLocation icon(String name,boolean muted){
        return ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"textures/gui/skills/"+name+(muted?"_muted":"")+".png");
    }
    private static boolean inside(int x,int y,int w,int h,double mx,double my){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
    private enum Area { NORMAL, MASTER, FOOTER, NONE }
    private int cardX(LyaSkill s){return leftPos+8+s.branch()*69;}
    private int cardY(LyaSkill s){return topPos+73+(s.ordinal()%4)*32;}
    private int masterX(LyaMastery m){return leftPos+8+(m.ordinal()%2)*138;}
    private int masterY(LyaMastery m){return topPos+85+(m.ordinal()/2)*50;}
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        if(!menu.complete())prestigeView=false;
        box(g,leftPos,topPos,imageWidth,imageHeight,0xffc6c6c6,0xff222222,0xffeeeeee,0xff565656);
        g.fill(leftPos+71,topPos+22,leftPos+148,topPos+24,0xffeeeeee);
        text(g,Component.literal("Lya"),leftPos+imageWidth-(layered()?25:8)-font.width("Lya"),topPos+8,124,0xff404040,false);
        text(g,tr("xp",menu.xp(),menu.xpNeeded()),leftPos+8,topPos+30,56,0xff404040,false);
        LyaHudGraphics.experience(g,font,leftPos+8,topPos+41,menu.level(),menu.xp(),menu.xpNeeded());
        box(g,leftPos+193,topPos+28,87,20,0xffbdbdbd,0xff565656,0xffeeeeee,0xff8b8b8b);
        text(g,prestigeView?tr("prestige_points",menu.prestigePoints()):tr("points",menu.freePoints()),leftPos+236,topPos+34,81,0xff404040,true);
        if(prestigeView){renderMastery(g,mx,my);return;}
        for(int c=0;c<4;c++){
            int x=leftPos+8+c*69;
            g.fill(x,topPos+55,x+64,topPos+70,0xff373737);
            g.fill(x+1,topPos+56,x+63,topPos+69,HEADER_GRAY);
            text(g,tr("branch."+c),x+32,topPos+59,60,0xffffffff,true);
        }
        for(LyaSkill s:LyaSkill.values()){
            int x=cardX(s),y=cardY(s),rank=menu.rank(s);
            boolean hover=inside(x,y,64,29,mx,my);
            int fill=hover?0xffdddddd:rank>0?CARD_GRAY:MUTED_GRAY;
            box(g,x,y,64,29,fill,hover?HEADER_GRAY:0xff8b8b8b,0xffeeeeee,0xff8b8b8b);
            g.fill(x+2,y+2,x+4,y+27,rank>0?HEADER_GRAY:0xffa0a0a0);
            slot(g,x+6,y+5,18);
            skillIcon(g,s.icon,rank==0,x+7,y+6,16);
            String[] lines=Component.translatable("skill.lyacompanion."+s.key()+".short").getString().split("\n");
            for(int j=0;j<lines.length;j++)text(g,Component.literal(lines[j]),x+27,y+(lines.length>1?4+j*8:7),35,0xff404040,false);
            for(int i=0;i<3;i++){
                int px=x+27+7*i,py=y+20;g.fill(px,py,px+6,py+6,0xff373737);
                g.fill(px+1,py+1,px+5,py+5,i<rank?0xff80ba3a:0xff8b8b8b);
                if(i<rank)g.fill(px+1,py+1,px+5,py+2,0xffb9eb6b);
            }
            text(g,Component.literal(rank+"/3"),x+49,y+20,13,0xff404040,false);
        }
        g.fill(leftPos+8,topPos+204,leftPos+280,topPos+205,0xff8b8b8b);
        if(menu.complete()){
            box(g,leftPos+8,topPos+206,145,14,0xffbdbdbd,0xff565656,0xffeeeeee,0xff8b8b8b);
            text(g,tr("open_prestige",menu.prestige()),leftPos+80,topPos+209,140,0xff404040,true);
        }else{
            skillIcon(g,"lock",false,leftPos+8,topPos+206,12);
            text(g,tr("prestige_locked",menu.spent()),leftPos+22,topPos+209,122,0xff404040,false);
        }
        text(g,tr("costs"),leftPos+213,topPos+209,132,0xff404040,true);
    }
    public static String titleTier(long prestige){return prestige>=100?"100":prestige>=50?"50":prestige>=25?"25":prestige>=10?"10":prestige>=5?"5":prestige>=1?"1":"0";}
    private void renderMastery(GuiGraphics g,int mx,int my){
        box(g,leftPos+8,topPos+55,272,24,0xff777777,0xff373737,0xffeeeeee,0xff565656);
        skillIcon(g,"critical",false,leftPos+13,topPos+59,16);
        text(g,tr("master_title",menu.prestige()),leftPos+34,topPos+60,240,0xffffffff,false);
        text(g,tr("title."+titleTier(menu.prestige())),leftPos+202,topPos+70,140,0xffeeeeee,true);
        
        for(LyaMastery m:LyaMastery.values()){
            int x=masterX(m),y=masterY(m),accent=HEADER_GRAY;
            boolean learned=menu.learned(m),hover=inside(x,y,134,46,mx,my);
            box(g,x,y,134,46,learned||hover?0xffc6c6c6:0xffb8b8b8,learned||hover?accent:0xff8b8b8b,0xffeeeeee,0xff8b8b8b);
            g.fill(x+2,y+2,x+5,y+44,accent);
            slot(g,x+7,y+9,24);
            skillIcon(g,m.icon,!learned,x+9,y+11,20);
            text(g,masterName(m),x+36,y+5,94,0xff404040,false);
            String[] lines=Component.translatable("master.lyacompanion."+m.key()+".short").getString().split("\n");
            for(int i=0;i<lines.length;i++)text(g,Component.literal(lines[i]),x+36,y+17+i*8,94,0xff404040,false);
            text(g,learned?tr("learned"):tr("cost",1),x+104,y+36,50,learned?0xff4e7952:0xff404040,true);
        }
        box(g,leftPos+8,topPos+187,272,16,0xffbdbdbd,0xff565656,0xffeeeeee,0xff8b8b8b);
        long next=menu.level()>=Long.MAX_VALUE-10?Long.MAX_VALUE:menu.level()+10-(menu.level()-96)%10;
        text(g,tr("next_prestige",next),leftPos+13,topPos+191,260,0xff404040,false);
        box(g,leftPos+8,topPos+207,83,13,0xffa0a0a0,0xff565656,0xffeeeeee,0xff565656);
        text(g,tr("back_tree"),leftPos+49,topPos+210,80,0xff404040,true);
        text(g,tr("keep_skills"),leftPos+188,topPos+210,182,0xff404040,true);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        super.render(g,mx,my,partial);
        if(prestigeView){
            for(LyaMastery m:LyaMastery.values())if(inside(masterX(m),masterY(m),134,46,mx,my)){
                g.renderComponentTooltip(font,List.of(masterName(m).withStyle(style->style.withColor(0xffcc66)),
                    Component.translatable("master.lyacompanion."+m.key()+".description"),
                    menu.learned(m)?tr("learned"):tr("cost",1),tr("prestige_points",menu.prestigePoints())),mx,my);return;
            }
        }else{
            for(LyaSkill s:LyaSkill.values())if(inside(cardX(s),cardY(s),64,29,mx,my)){
                int rank=menu.rank(s);List<Component> tip=new ArrayList<>();
                tip.add(skillName(s).copy().append("  "+rank+"/3").withStyle(style->style.withColor(0x9cdb92)));
                tip.add(tr("current",Component.translatable("skill.lyacompanion."+s.key()+".rank."+rank)));
                if(rank<3){tip.add(tr("next",Component.translatable("skill.lyacompanion."+s.key()+".rank."+(rank+1))));
                    tip.add(tr("cost",LyaSkill.nextCost(rank)).withStyle(style->style.withColor(menu.freePoints()>=LyaSkill.nextCost(rank)?0xffd783:0xff6666)));
                    tip.add(menu.freePoints()>=LyaSkill.nextCost(rank)?tr("click_upgrade"):tr("not_enough"));}
                else tip.add(tr("maxed"));
                g.renderComponentTooltip(font,tip,mx,my);return;
            }
            if(!menu.complete()&&inside(leftPos+8,topPos+206,145,14,mx,my))
                g.renderTooltip(font,tr("prestige_hint"),mx,my);
        }
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(button==0){
            if(prestigeView){
                if(inside(leftPos+8,topPos+207,83,13,mx,my)){prestigeView=false;return true;}
                for(LyaMastery m:LyaMastery.values())if(inside(masterX(m),masterY(m),134,46,mx,my)){
                    if(!menu.learned(m)&&menu.prestigePoints()>0)press(LyaSkillsMenu.MASTER_FIRST+m.ordinal());return true;
                }
            }else{
                if(menu.complete()&&inside(leftPos+8,topPos+206,145,14,mx,my)){prestigeView=true;return true;}
                for(LyaSkill s:LyaSkill.values())if(inside(cardX(s),cardY(s),64,29,mx,my)){
                    if(menu.rank(s)<3&&menu.freePoints()>=LyaSkill.nextCost(menu.rank(s)))press(LyaSkillsMenu.BUY_FIRST+s.ordinal());return true;
                }
            }
        }
        return super.mouseClicked(mx,my,button);
    }
}
