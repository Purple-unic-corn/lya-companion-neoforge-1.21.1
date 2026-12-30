package cz.lyacompanion.mixin;

import cz.lyacompanion.LyaCharmSlot;
import cz.lyacompanion.LyaMod;
import cz.lyacompanion.client.InventoryPawButton;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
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

    @Inject(method="init",at=@At("TAIL"))
    private void lya$addInventoryButton(CallbackInfo ci){
        if(minecraft==null || minecraft.gameMode==null || minecraft.gameMode.hasInfiniteItems()) return;
        lya$inventoryButton=addRenderableWidget(new InventoryPawButton(leftPos+LyaCharmSlot.SURVIVAL_X-1,topPos+LyaCharmSlot.SURVIVAL_Y-19));
        lya$updateInventoryButton();
    }

    @Unique private void lya$updateInventoryButton(){
        if(lya$inventoryButton==null) return;
        LyaCharmSlot slot=LyaCharmSlot.find(menu);
        boolean show=slot!=null && slot.getItem().is(LyaMod.CHARM.get())
            && !(widthTooNarrow && recipeBookComponent.isVisible());
        lya$inventoryButton.visible=show;
        lya$inventoryButton.active=show && menu.getCarried().isEmpty();
        if(slot!=null) lya$inventoryButton.setPosition(leftPos+slot.x-1,topPos+slot.y-19);
    }

    @Inject(method="render",at=@At("HEAD"))
    private void lya$syncButtonRender(GuiGraphics gui,int mouseX,int mouseY,float partial,CallbackInfo ci){lya$updateInventoryButton();}

    @Inject(method="mouseClicked",at=@At("HEAD"))
    private void lya$syncButtonClick(double mouseX,double mouseY,int button,CallbackInfoReturnable<Boolean> ci){lya$updateInventoryButton();}

    protected InventoryScreenMixin(InventoryMenu menu,Inventory inventory,Component title){super(menu,inventory,title);}
    @Inject(method="renderBg",at=@At("TAIL"))
    private void lya$drawSlot(GuiGraphics gui,float partial,int mouseX,int mouseY,CallbackInfo ci){
        LyaCharmSlot slot=LyaCharmSlot.find(menu);
        if(slot!=null) CharmSlotGraphics.draw(gui,leftPos+slot.x,topPos+slot.y,!slot.hasItem());
    }
}
