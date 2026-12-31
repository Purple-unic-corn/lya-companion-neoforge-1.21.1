package cz.lyacompanion.mixin;

import cz.lyacompanion.LyaCharmSlot;
import cz.lyacompanion.LyaMod;
import cz.lyacompanion.LyaPawLayout;
import cz.lyacompanion.client.InventoryPawButton;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ImageButton;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import cz.lyacompanion.client.CharmSlotGraphics;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=InventoryScreen.class,remap=false)
public abstract class InventoryScreenMixin extends AbstractContainerScreen<InventoryMenu> {
    @Shadow @Final private RecipeBookComponent recipeBookComponent;
    @Shadow private boolean widthTooNarrow;
    @Unique private InventoryPawButton lya$inventoryButton;
    @Unique private AbstractWidget lya$recipeButton;
    @Unique private int lya$consumedPawButton=-1;

    @Inject(method="init",at=@At("TAIL"))
    private void lya$addInventoryButton(CallbackInfo ci){
        if(minecraft==null||minecraft.gameMode==null||minecraft.gameMode.hasInfiniteItems())return;
        lya$recipeButton=null;lya$consumedPawButton=-1;
        for(var child:children())if(child instanceof ImageButton button&&button.getWidth()==20&&button.getHeight()==18
            &&button.getX()==leftPos+104&&button.getY()==height/2-22){lya$recipeButton=button;break;}
        lya$inventoryButton=addRenderableWidget(new InventoryPawButton(leftPos+127,height/2-22));
        lya$updateInventoryButton();
    }

    @Unique private void lya$updateInventoryButton(){
        if(lya$inventoryButton==null)return;
        var slot=LyaCharmSlot.find(menu);
        lya$inventoryButton.updateState(slot!=null&&slot.getItem().is(LyaMod.CHARM.get()),menu.getCarried().isEmpty());
        boolean bookVisible=recipeBookComponent.isVisible(),bookOnly=bookVisible&&widthTooNarrow;
        var inv=new LyaPawLayout.Rect(leftPos,topPos,imageWidth,imageHeight);
        var bookPanel=new LyaPawLayout.Rect((width-147)/2-(widthTooNarrow?0:86),(height-166)/2,147,166);
        var recipe=lya$recipeButton!=null
            ?new LyaPawLayout.Rect(lya$recipeButton.getX(),lya$recipeButton.getY(),lya$recipeButton.getWidth(),lya$recipeButton.getHeight())
            :new LyaPawLayout.Rect(leftPos+104,height/2-22,20,18);
        var occupied=new java.util.ArrayList<LyaPawLayout.Rect>();
        // Actual visible widget bounds include buttons added by other mods through ScreenEvent.Init.
        if(!bookOnly){
            for(var child:children())if(child instanceof AbstractWidget button&&button!=lya$inventoryButton&&button.visible)
                occupied.add(new LyaPawLayout.Rect(button.getX(),button.getY(),button.getWidth(),button.getHeight()));
            for(var itemSlot:menu.slots)if(itemSlot.isActive())
                occupied.add(new LyaPawLayout.Rect(leftPos+itemSlot.x-1,topPos+itemSlot.y-1,18,18));
            occupied.add(recipe);
            if(minecraft.player!=null&&!minecraft.player.getActiveEffects().isEmpty())
                occupied.add(new LyaPawLayout.Rect(leftPos+imageWidth+2,topPos,Math.max(0,width-leftPos-imageWidth-2),imageHeight));
        }
        // The panel's recipe tabs also occupy a strip on its left.
        if(bookVisible)occupied.add(new LyaPawLayout.Rect(bookPanel.x()-30,bookPanel.y(),bookPanel.w()+30,bookPanel.h()));
        var chosen=LyaPawLayout.choose(width,height,bookOnly?bookPanel:inv,recipe,bookOnly,occupied);
        lya$inventoryButton.visible=chosen!=null;
        if(chosen!=null)lya$inventoryButton.setPosition(chosen.x(),chosen.y());
    }

    @Inject(method="render",at=@At("HEAD"))
    private void lya$syncButtonRender(GuiGraphics gui,int mouseX,int mouseY,float partial,CallbackInfo ci){lya$updateInventoryButton();}

    @Inject(method="render",at=@At("TAIL"))
    private void lya$renderNarrowRecipeBookButton(GuiGraphics gui,int mouseX,int mouseY,float partial,CallbackInfo ci){
        // Vanilla skips its renderables when the narrow recipe book covers the inventory.
        if(lya$inventoryButton!=null&&widthTooNarrow&&recipeBookComponent.isVisible())
            lya$inventoryButton.render(gui,mouseX,mouseY,partial);
    }

    @Inject(method="mouseClicked",at=@At("HEAD"),cancellable=true)
    private void lya$syncButtonClick(double mouseX,double mouseY,int button,CallbackInfoReturnable<Boolean> ci){
        lya$updateInventoryButton();
        if(lya$inventoryButton!=null&&lya$inventoryButton.covers(mouseX,mouseY)){
            // Consume even a disabled paw click. It is not a slot or the recipe book.
            lya$consumedPawButton=button;
            if(button==0&&lya$inventoryButton.active)lya$inventoryButton.mouseClicked(mouseX,mouseY,button);
            ci.setReturnValue(true);
        }else lya$consumedPawButton=-1;
    }
    @Inject(method="mouseReleased",at=@At("HEAD"),cancellable=true)
    private void lya$consumePawRelease(double mouseX,double mouseY,int button,CallbackInfoReturnable<Boolean> ci){
        if(lya$consumedPawButton==button){lya$consumedPawButton=-1;ci.setReturnValue(true);}
    }

    protected InventoryScreenMixin(InventoryMenu menu,Inventory inventory,Component title){super(menu,inventory,title);}
    @Inject(method="renderBg",at=@At("TAIL"))
    private void lya$drawSlot(GuiGraphics gui,float partial,int mouseX,int mouseY,CallbackInfo ci){
        LyaCharmSlot slot=LyaCharmSlot.find(menu);
        if(slot!=null)CharmSlotGraphics.draw(gui,leftPos+slot.x,topPos+slot.y,!slot.hasItem());
    }
}
