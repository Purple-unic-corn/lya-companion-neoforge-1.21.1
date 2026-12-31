package cz.lyacompanion.client;

import com.mojang.blaze3d.systems.RenderSystem;
import cz.lyacompanion.LyaInventoryReturnPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** A real server-controlled menu, visually layered over a non-interactive player inventory. */
abstract class LyaOverlayScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    private final InventoryScreen parent;
    private final LocalPlayer parentPlayer;
    private final net.minecraft.client.multiplayer.ClientLevel parentLevel;
    private final boolean fromInventory;
    private boolean returning;

    protected LyaOverlayScreen(T menu,Inventory inventory,Component title,boolean fromInventory){
        super(menu,inventory,title);
        this.fromInventory=fromInventory;
        Minecraft mc=Minecraft.getInstance();
        if(fromInventory&&mc.player!=null&&mc.screen instanceof InventoryScreen original&&original.getMenu()==mc.player.inventoryMenu){
            parent=original;parentPlayer=mc.player;parentLevel=mc.level;
            // Do not show focused-widget tooltips from the background screen.
            original.setFocused(null);
        }else if(fromInventory&&mc.screen instanceof LyaOverlayScreen<?> previous&&previous.validParent()){
            parent=previous.parent;parentPlayer=previous.parentPlayer;parentLevel=previous.parentLevel;
        }else{
            parent=null;parentPlayer=null;parentLevel=null;
        }
    }
    private boolean validParent(){
        Minecraft mc=Minecraft.getInstance();
        return parent!=null&&mc.player==parentPlayer&&mc.level==parentLevel&&parentPlayer.isAlive()&&!parentPlayer.isRemoved()
            &&mc.gameMode!=null&&!mc.gameMode.hasInfiniteItems();
    }
    protected final boolean layered(){return validParent();}
    @Override protected void init(){
        super.init();
        if(layered()){
            if(parent.width!=width||parent.height!=height){
                // RecipeBook.init temporarily assigns the underlying menu. Restore the authoritative modal menu.
                var active=minecraft.player.containerMenu;
                try{parent.resize(minecraft,width,height);}finally{minecraft.player.containerMenu=active;}
            }
            // Offset the modal a little on wide screens, so the dimmed source inventory remains visible.
            if(width>=imageWidth+8)leftPos=Math.clamp(((cz.lyacompanion.mixin.ContainerScreenPositionAccessor)parent).lya$getLeftPos()+34,4,width-imageWidth-4);
            var close=addRenderableWidget(Button.builder(Component.literal("Ă—"),b->onClose())
                .bounds(leftPos+imageWidth-19,topPos+3,16,16).build());
            close.setTooltip(Tooltip.create(Component.translatable("menu.lyacompanion.overlay_close")));
        }
    }
    @Override public void renderBackground(GuiGraphics g,int mx,int my,float partial){
        if(!layered()){super.renderBackground(g,mx,my,partial);return;}
        // Preserve the actual player's screen and recipe state. No mouse/keyboard events are ever routed to it.
        // Resize it only in init(), restoring the active modal menu after RecipeBook.init.
        parent.render(g,-10000,-10000,partial);
        g.flush();
        // Clear only depth (never color) between the two independent inventory render passes.
        RenderSystem.clear(org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT,Minecraft.ON_OSX);
        g.fill(0,0,width,height,0x99000000);
        g.flush();
        RenderSystem.clear(org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT,Minecraft.ON_OSX);
        renderBg(g,partial,mx,my);
    }
    @Override protected boolean hasClickedOutside(double mx,double my,int lx,int ty,int button){
        // Modal background is inert: no outside-click item throws or touch-screen dismissal.
        return !layered()&&super.hasClickedOutside(mx,my,lx,ty,button);
    }
    @Override public void onClose(){
        if(returning)return;
        if(!fromInventory||!layered()||minecraft.player==null||minecraft.getConnection()==null
            ||minecraft.player.containerMenu!=menu||minecraft.screen!=this){
            super.onClose();return;
        }
        returning=true;
        // Close exactly the authoritative server menu and ask it to resync all default inventory slots.
        ClientPlayNetworking.send(new LyaInventoryReturnPayload(menu.containerId));
        minecraft.player.containerMenu=minecraft.player.inventoryMenu;
        minecraft.setScreen(parent);
        // If another screen mod explicitly cancelled the reopen, do not leave a stale active menu GUI.
        if(minecraft.screen==this)minecraft.setScreen(null);
    }
}
