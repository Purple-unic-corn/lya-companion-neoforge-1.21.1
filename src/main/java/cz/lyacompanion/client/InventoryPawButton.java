package cz.lyacompanion.client;

import com.mojang.blaze3d.systems.RenderSystem;
import cz.lyacompanion.LyaInventoryPayload;
import cz.lyacompanion.LyaMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** A native-style, narration-friendly button using the same open packet as B. */
public final class InventoryPawButton extends Button {
    private static final ResourceLocation NORMAL=texture("inventory_button"), HOVER=texture("inventory_button_hover"), GLYPH=texture("inventory_paw_glyph");
    private static ResourceLocation texture(String name){return ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"textures/gui/"+name+".png");}
    public InventoryPawButton(int x,int y){
        super(x,y,18,18,Component.translatable("menu.lyacompanion.open_inventory"),
            button->PacketDistributor.sendToServer(new LyaInventoryPayload()),DEFAULT_NARRATION);
        setTooltip(Tooltip.create(Component.translatable("menu.lyacompanion.open_inventory")));
    }
    @Override protected void renderWidget(GuiGraphics g,int mx,int my,float partial){
        if(!active){super.renderWidget(g,mx,my,partial);return;}
        g.setColor(1f,1f,1f,alpha);
        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        g.blit(isHoveredOrFocused()?HOVER:NORMAL,getX(),getY(),18,18,0,0,32,32,32,32);
        g.setColor(1f,1f,1f,1f);
    }
    @Override public void renderString(GuiGraphics g,Font font,int color){
        // Native disabled widget background, with the supplied standalone glyph.
        float c=active?1f:0.65f;
        g.setColor(c,c,c,alpha);
        g.blit(GLYPH,getX()+1,getY()+1,16,16,0,0,32,32,32,32);
        g.setColor(1f,1f,1f,1f);
    }
}
