package cz.lyacompanion.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import cz.lyacompanion.LyaMod;

public final class CharmSlotGraphics {
    private static final ResourceLocation PAW=ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"textures/gui/paw_placeholder.png");
    private CharmSlotGraphics(){}
    public static void draw(GuiGraphics g,int x,int y,boolean empty) {
        // Match the native 18 × 18 recessed vanilla equipment-slot frame.
        g.fill(x-1,y-1,x+17,y+17,0xFF8B8B8B);
        g.fill(x-1,y-1,x+17,y,0xFF373737);
        g.fill(x-1,y,x,y+17,0xFF373737);
        g.fill(x,y+16,x+17,y+17,0xFFFFFFFF);
        g.fill(x+16,y,x+17,y+16,0xFFFFFFFF);
        if(empty) g.blit(PAW,x,y,16,16,0,0,16,16,16,16);
    }
}
