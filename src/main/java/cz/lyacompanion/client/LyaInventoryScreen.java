package cz.lyacompanion.client;

import cz.lyacompanion.LyaEntity;
import cz.lyacompanion.LyaInventoryMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.resources.ResourceLocation;
import cz.lyacompanion.LyaMod;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class LyaInventoryScreen extends AbstractContainerScreen<LyaInventoryMenu> {
    private Button stanceButton,skillsTab;
    private static final int HEADER=LyaInventoryMenu.HEADER;
    private int displayedStance=-1;
    private static final ResourceLocation MOUTH_ICON=ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"textures/gui/mouth_slot.png");
    private static final ResourceLocation BAG_ICON=ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"textures/gui/bag_slot.png");
    public LyaInventoryScreen(LyaInventoryMenu menu,Inventory inventory,Component title){
        super(menu,inventory,title);
        imageWidth=LyaInventoryMenu.WIDTH;imageHeight=LyaInventoryMenu.HEIGHT;
        titleLabelX=9;titleLabelY=10;inventoryLabelX=17;inventoryLabelY=127;
    }
    private Component stanceLabel(){
        return Component.translatable("menu.lyacompanion.stance."+menu.stance()).withStyle(style->style.withColor(
            menu.stance()==1?0x55ff55:menu.stance()==2?0xff6666:0xffffff));
    }
    @Override protected void init(){
        super.init();
        stanceButton=addRenderableWidget(Button.builder(stanceLabel(),button->{
            if(minecraft.gameMode!=null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);
        }).bounds(leftPos+91,topPos+5+HEADER,96,20).build());
        var gearTab=addRenderableWidget(Button.builder(Component.translatable("skills.lyacompanion.equipment"),b->{}).bounds(leftPos+7,topPos+2,69,16).build());
        gearTab.active=false;
        skillsTab=addRenderableWidget(Button.builder(Component.translatable("skills.lyacompanion.tab"),b->{
            if(minecraft.gameMode!=null&&menu.getCarried().isEmpty())minecraft.gameMode.handleInventoryButtonClick(menu.containerId,1);
        }).bounds(leftPos+77,topPos+2,84,16).build());
        displayedStance=-1;
        updateStance();
    }
    private void updateStance(){
        if(stanceButton==null || displayedStance==menu.stance()) return;
        displayedStance=menu.stance();
        stanceButton.setMessage(stanceLabel());
        stanceButton.setTooltip(Tooltip.create(Component.translatable("menu.lyacompanion.stance_help."+displayedStance)));
    }
    @Override protected void containerTick(){
        super.containerTick();
        updateStance();
        if(skillsTab!=null)skillsTab.active=menu.getCarried().isEmpty();
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        super.render(g,mx,my,partial);
        renderTooltip(g,mx,my);
        if(menu.getCarried().isEmpty()){
            int gx=mx-leftPos, gy=my-topPos-HEADER;
            if((gy>=95&&gy<104&&gx>=6&&gx<103)||(menu.maxHealth()>24&&gy>=105&&gy<114&&gx>=6&&gx<6+8*((menu.maxHealth()+1)/2-12)+1))
                g.renderTooltip(font,Component.translatable("menu.lyacompanion.health_hint",menu.health(),menu.maxHealth()),mx,my);
            else if(gy>=95&&gy<104&&gx>=107&&gx<188)
                g.renderTooltip(font,Component.translatable("menu.lyacompanion.food_hint",menu.food(),20),mx,my);
            else if(gy>=105&&gy<121&&gx>=6&&gx<188)
                g.renderTooltip(font,Component.translatable("menu.lyacompanion.xp_hint",menu.xpLevel(),menu.xp(),menu.xpNeeded()),mx,my);
            else if(mx>=leftPos+9&&mx<leftPos+27&&my>=topPos+HEADER+36&&my<topPos+HEADER+54&&!menu.slots.get(0).hasItem())
                g.renderTooltip(font,Component.translatable("menu.lyacompanion.mouth_hint"),mx,my);
            else if(mx>=leftPos+164&&mx<leftPos+182&&my>=topPos+HEADER+54&&my<topPos+HEADER+72&&!menu.hasBag())
                g.renderTooltip(font,Component.translatable("menu.lyacompanion.bag_hint"),mx,my);
            else if(!menu.hasBag()&&mx>=leftPos+82&&mx<leftPos+154&&my>=topPos+HEADER+36&&my<topPos+HEADER+90)
                g.renderTooltip(font,Component.translatable("menu.lyacompanion.locked"),mx,my);
            else if(menu.hasBag()&&mx>=leftPos+164&&mx<leftPos+182&&my>=topPos+HEADER+54&&my<topPos+HEADER+72&&!menu.slots.get(1).mayPickup(minecraft.player))
                g.renderTooltip(font,Component.translatable("menu.lyacompanion.empty_first"),mx,my);
        }
    }
    private static void box(GuiGraphics g,int x,int y,int w,int h,int fill){
        g.fill(x,y,x+w,y+h,fill);
        g.fill(x,y,x+w,y+1,0xff373737);g.fill(x,y,x+1,y+h,0xff373737);
        g.fill(x,y+h-1,x+w,y+h,0xffffffff);g.fill(x+w-1,y,x+w,y+h,0xffffffff);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        int x=leftPos,y=topPos;
        g.fill(x,y,x+imageWidth,y+imageHeight,0xff222222);
        g.fill(x+1,y+1,x+imageWidth-1,y+imageHeight-1,0xffc6c6c6);
        g.fill(x+2,y+2,x+imageWidth-2,y+4,0xffeeeeee);
        g.fill(x+2,y+4,x+4,y+imageHeight-2,0xffeeeeee);
        g.fill(x+2,y+imageHeight-4,x+imageWidth-2,y+imageHeight-2,0xff565656);
        g.fill(x+imageWidth-4,y+4,x+imageWidth-2,y+imageHeight-4,0xff565656);
        box(g,x+28,y+36+HEADER,51,54,0xff28221e);
        for(var slot:menu.slots){
            boolean locked=slot.index>=2&&slot.index<14&&!menu.hasBag();
            box(g,x+slot.x-1,y+slot.y-1,18,18,locked?0xffb3b0aa:0xff8b8b8b);
            if(!slot.hasItem() && (slot.index==0 || slot.index==1)){
                if(slot.index==0) g.blit(MOUTH_ICON,x+slot.x,y+slot.y,16,16,0,0,32,32,32,32);
                else g.blit(BAG_ICON,x+slot.x,y+slot.y,0,0,16,16,16,16);
            }
            if(locked){
                int cx=x+slot.x+5,cy=y+slot.y+4;
                g.fill(cx,cy,cx+6,cy+3,0xff837f78);
                g.fill(cx-1,cy+3,cx+7,cy+9,0xff837f78);
                g.fill(cx+1,cy+1,cx+5,cy+3,0xffb3b0aa);
            }
        }
        if(minecraft.level!=null&&minecraft.level.getEntity(menu.entityId) instanceof LyaEntity dog)
            InventoryScreen.renderEntityInInventoryFollowsMouse(g,x+29,y+37+HEADER,x+78,y+89+HEADER,23,0.12f,mx,my,dog);
        else g.drawCenteredString(font,Component.translatable("menu.lyacompanion.away"),x+53,y+59+HEADER,0xffe6d9cd);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        g.pose().pushPose();g.pose().translate(0,HEADER,0);
        Component heading=title;
        // The title may be slightly longer in some languages. Keep a clean margin from the stance button.
        if(font.width(heading)>79){
            g.pose().pushPose();
            g.pose().translate(titleLabelX,titleLabelY,0);
            float scale=79f/font.width(heading);
            g.pose().scale(scale,scale,1);
            g.drawString(font,heading,0,0,0xff404040,false);
            g.pose().popPose();
        }else g.drawString(font,heading,titleLabelX,titleLabelY,0xff404040,false);
        g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0xff404040,false);
        g.drawString(font,Component.translatable("menu.lyacompanion.mouth"),8,27,0xff404040,false);
        g.drawString(font,Component.translatable("menu.lyacompanion.cargo"),83,27,0xff404040,false);
        Component bagLabel=Component.translatable("menu.lyacompanion.bag");
        g.drawString(font,bagLabel,174-font.width(bagLabel)/2,44,0xff404040,false);
        renderVitals(g);
        g.pose().popPose();
    }

    private static ResourceLocation hud(String sprite){
        return ResourceLocation.withDefaultNamespace("hud/"+sprite);
    }
    private static final ResourceLocation HEART_EMPTY=hud("heart/container"), HEART_FULL=hud("heart/full"), HEART_HALF=hud("heart/half"),
        FOOD_EMPTY=hud("food_empty"), FOOD_FULL=hud("food_full"), FOOD_HALF=hud("food_half");

    private void renderVitals(GuiGraphics g){
        // Use the game's atlas sprites, including resource-pack replacements.
        int hp=Math.clamp(menu.health(),0,menu.maxHealth()), food=Math.clamp(menu.food(),0,20);
        for(int i=0;i<(menu.maxHealth()+1)/2;i++){
            int x=6+(i%12)*8, y=95+(i/12)*10;
            g.blitSprite(HEART_EMPTY,x,y,9,9);
            int points=hp-i*2;
            if(points>0) g.blitSprite(points>=2?HEART_FULL:HEART_HALF,x,y,9,9);
        }
        for(int i=0;i<10;i++){
            int x=179-i*8;
            g.blitSprite(FOOD_EMPTY,x,95,9,9);
            int points=food-i*2;
            if(points>0) g.blitSprite(points>=2?FOOD_FULL:FOOD_HALF,x,95,9,9);
        }
        LyaHudGraphics.experience(g,font,6,116,menu.xpLevel(),menu.xp(),menu.xpNeeded());
    }
}
