package cz.lyacompanion.client;

import cz.lyacompanion.LyaEntity;
import cz.lyacompanion.LyaAge;
import cz.lyacompanion.LyaBagItem;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;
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

public final class LyaInventoryScreen extends LyaOverlayScreen<LyaInventoryMenu> {
    private Button stanceButton,skillsTab;
    private static final int HEADER=LyaInventoryMenu.HEADER;
    private int displayedStance=-1;
    private static final ResourceLocation MOUTH_ICON=new ResourceLocation(LyaMod.ID,"textures/gui/mouth_slot.png");
    private static final ResourceLocation BAG_ICON=new ResourceLocation(LyaMod.ID,"textures/gui/bag_slot.png");
    public LyaInventoryScreen(LyaInventoryMenu menu,Inventory inventory,Component title){
        super(menu,inventory,title,menu.fromInventory());
        imageWidth=LyaInventoryMenu.WIDTH;imageHeight=LyaInventoryMenu.HEIGHT;
        titleLabelX=9;titleLabelY=5;inventoryLabelX=17;inventoryLabelY=127;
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
            if(gy>=15&&gy<25&&gx>=7&&gx<89)g.renderComponentTooltip(font,growthTooltip(),mx,my);
            else if((gy>=95&&gy<104&&gx>=6&&gx<103)||(menu.maxHealth()>24&&gy>=105&&gy<114&&gx>=6&&gx<6+8*((menu.maxHealth()+1)/2-12)+1))
                g.renderTooltip(font,Component.translatable("menu.lyacompanion.health_hint",menu.health(),menu.maxHealth()),mx,my);
            else if(gy>=95&&gy<104&&gx>=107&&gx<188)
                g.renderTooltip(font,Component.translatable("menu.lyacompanion.food_hint",menu.food(),20),mx,my);
            else if(gy>=105&&gy<121&&gx>=6&&gx<188)
                g.renderTooltip(font,Component.translatable("menu.lyacompanion.xp_hint",menu.xpLevel(),menu.xp(),menu.xpNeeded()),mx,my);
            else if(mx>=leftPos+9&&mx<leftPos+27&&my>=topPos+HEADER+36&&my<topPos+HEADER+54&&!menu.slots.get(0).hasItem())
                g.renderTooltip(font,Component.translatable("menu.lyacompanion.mouth_hint"),mx,my);
            else if(mx>=leftPos+164&&mx<leftPos+182&&my>=topPos+HEADER+54&&my<topPos+HEADER+72&&!menu.hasBag())
                g.renderTooltip(font,Component.translatable("menu.lyacompanion.bag_hint"),mx,my);
            else if(gx>=82&&gx<154&&gy>=36&&gy<90){
                int cargo=(gy-36)/18*4+(gx-82)/18;
                if(cargo>=menu.cargoCapacity()){
                    int required=(cargo/4+1)*4;
                    if(!menu.hasBag()&&required==4)g.renderTooltip(font,Component.translatable("menu.lyacompanion.locked"),mx,my);
                    else g.renderComponentTooltip(font,List.of(Component.translatable("menu.lyacompanion.locked_size",Component.translatable("bag.lyacompanion."+LyaBagItem.sizeKey(required))),
                        Component.translatable("tooltip.lyacompanion.bag_requires",LyaAge.requiredForBag(required).label()).withStyle(required>menu.age().maxBag?ChatFormatting.RED:ChatFormatting.GRAY)),mx,my);
                }
            }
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
            boolean locked=slot.index>=2&&slot.index<14&&!menu.cargoUnlocked(slot.index);
            box(g,x+slot.x-1,y+slot.y-1,18,18,locked?0xffb3b0aa:0xff8b8b8b);
            if(!slot.hasItem() && (slot.index==0 || slot.index==1)){
                if(slot.index==0) g.blit(MOUTH_ICON,x+slot.x,y+slot.y,16,16,0,0,16,16,16,16);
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
            InventoryScreen.renderEntityInInventoryFollowsMouse(g,x+53,y+89+HEADER,23,x+53-mx,y+52+HEADER-my,dog);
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
        g.drawString(font,Component.translatable("menu.lyacompanion.cargo_capacity",menu.cargoCapacity()),83,27,0xff404040,false);
        Component ageLabel=menu.age().next()==null?Component.translatable("menu.lyacompanion.age_max",menu.age().label()):
            Component.translatable("menu.lyacompanion.age_to",menu.age().label(),menu.age().next().label());
        int color=menu.age()==LyaAge.PUPPY?0xff78472f:menu.age()==LyaAge.TEEN?0xff56672a:0xff225b57;
        drawFitted(g,ageLabel,9,16,75,color);
        if(menu.age().next()!=null)g.drawString(font,"i",85,16,0xff706a54,false);
        Component bagLabel=Component.translatable("menu.lyacompanion.bag");
        g.drawString(font,bagLabel,174-font.width(bagLabel)/2,44,0xff404040,false);
        if(menu.hasBag()){
            Component size=Component.translatable("bag.lyacompanion."+LyaBagItem.sizeKey(menu.cargoCapacity()));
            float scale=Math.min(1f,32f/Math.max(1,font.width(size)));
            g.pose().pushPose();g.pose().translate(174,75,0);g.pose().scale(scale,scale,1);
            g.drawString(font,size,-font.width(size)/2,0,0xff404040,false);g.pose().popPose();
        }
        renderVitals(g);
        g.pose().popPose();
    }

    private void drawFitted(GuiGraphics g,Component text,int x,int y,int width,int color){
        float scale=Math.min(1f,(float)width/Math.max(1,font.width(text)));
        g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(scale,scale,1);
        g.drawString(font,text,0,0,color,false);g.pose().popPose();
    }
    private List<Component> growthTooltip(){
        List<Component> lines=new ArrayList<>();
        LyaAge next=menu.age().next();
        if(next==null){lines.add(Component.translatable("menu.lyacompanion.age_max",menu.age().label()).withStyle(ChatFormatting.GOLD));return lines;}
        lines.add(Component.translatable("menu.lyacompanion.age_to",menu.age().label(),next.label()).withStyle(ChatFormatting.GOLD));
        growthLine(lines,"growth_level",menu.xpLevel(),next.requiredLevel());
        growthLine(lines,"growth_walk",menu.walked(),next.requiredWalk());
        growthLine(lines,"growth_care",menu.care(),next.requiredCare());
        boolean ready=menu.xpLevel()>=next.requiredLevel()&&menu.walked()>=next.requiredWalk()&&menu.care()>=next.requiredCare();
        lines.add(Component.translatable(ready?"menu.lyacompanion.growth_ready":"menu.lyacompanion.growth_all").withStyle(ChatFormatting.GRAY));
        return lines;
    }
    private static void growthLine(List<Component> lines,String key,long progress,int required){
        long capped=Math.min(progress,required);
        lines.add(Component.translatable("menu.lyacompanion."+key,capped,required));
        int done=(int)(10*capped/required);
        lines.add(Component.literal("■".repeat(done)).withStyle(done==10?ChatFormatting.GREEN:ChatFormatting.GOLD)
            .append(Component.literal("■".repeat(10-done)).withStyle(ChatFormatting.DARK_GRAY)));
    }
    @Override protected List<Component> getTooltipFromContainerItem(ItemStack stack){
        var lines=new ArrayList<>(super.getTooltipFromContainerItem(stack));
        if(LyaBagItem.capacity(stack)>menu.age().maxBag){
            Component required=Component.translatable("tooltip.lyacompanion.bag_requires",LyaAge.requiredForBag(LyaBagItem.capacity(stack)).label());
            lines.removeIf(line->line.getContents().equals(required.getContents()));
            lines.add(required.copy().withStyle(ChatFormatting.RED));
        }
        return lines;
    }

    private static ResourceLocation hud(String sprite){
        return new ResourceLocation("minecraft","hud/"+sprite);
    }
    private static final ResourceLocation HEART_EMPTY=hud("heart/container"), HEART_FULL=hud("heart/full"), HEART_HALF=hud("heart/half"),
        FOOD_EMPTY=hud("food_empty"), FOOD_FULL=hud("food_full"), FOOD_HALF=hud("food_half");

    private void renderVitals(GuiGraphics g){
        // Use the game's atlas sprites, including resource-pack replacements.
        int hp=cz.lyacompanion.LyaCompat.clamp(menu.health(),0,menu.maxHealth()), food=cz.lyacompanion.LyaCompat.clamp(menu.food(),0,20);
        for(int i=0;i<(menu.maxHealth()+1)/2;i++){
            int x=6+(i%12)*8, y=95+(i/12)*10;
            g.blit(new ResourceLocation("minecraft","textures/gui/icons.png"),x,y,16,0,9,9);
            int points=hp-i*2;
            if(points>0) g.blit(new ResourceLocation("minecraft","textures/gui/icons.png"),x,y,points>=2?52:61,0,9,9);
        }
        for(int i=0;i<10;i++){
            int x=179-i*8;
            g.blit(new ResourceLocation("minecraft","textures/gui/icons.png"),x,95,16,27,9,9);
            int points=food-i*2;
            if(points>0) g.blit(new ResourceLocation("minecraft","textures/gui/icons.png"),x,95,points>=2?52:61,27,9,9);
        }
        LyaHudGraphics.experience(g,font,6,116,menu.xpLevel(),menu.xp(),menu.xpNeeded());
    }
}
