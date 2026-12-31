package cz.lyacompanion.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Both companion screens use the same vanilla HUD atlas sprites and level outline. */
final class LyaHudGraphics {
    private static final ResourceLocation XP_EMPTY=ResourceLocation.withDefaultNamespace("hud/experience_bar_background");
    private static final ResourceLocation XP_FULL=ResourceLocation.withDefaultNamespace("hud/experience_bar_progress");
    private LyaHudGraphics() {}
    static void experience(GuiGraphics g,Font font,int x,int y,long level,int xp,int xpNeeded){
        g.blitSprite(XP_EMPTY,x,y,182,5);
        int width=Math.clamp((int)(182L*xp/Math.max(1,xpNeeded)),0,182);
        if(width>0)g.blitSprite(XP_FULL,182,5,0,0,x,y,width,5);
        String label=Long.toString(level);
        float scale=Math.min(1f,64f/Math.max(1,font.width(label)));
        g.pose().pushPose();g.pose().translate(x+91,y-11,0);g.pose().scale(scale,scale,1);
        int cx=-font.width(label)/2;
        g.drawString(font,label,cx+1,0,0xff000000,false);
        g.drawString(font,label,cx-1,0,0xff000000,false);
        g.drawString(font,label,cx,1,0xff000000,false);
        g.drawString(font,label,cx,-1,0xff000000,false);
        g.drawString(font,label,cx,0,0xff80ff20,false);
        g.pose().popPose();
    }
}
