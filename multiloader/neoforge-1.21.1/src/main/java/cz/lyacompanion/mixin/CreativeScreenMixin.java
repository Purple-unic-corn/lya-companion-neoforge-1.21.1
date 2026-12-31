package cz.lyacompanion.mixin;

import cz.lyacompanion.LyaCharmContainer;
import cz.lyacompanion.LyaCharmSlot;
import cz.lyacompanion.client.CharmSlotGraphics;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value=CreativeModeInventoryScreen.class,remap=false)
public abstract class CreativeScreenMixin extends AbstractContainerScreen<AbstractContainerMenu> {
    @Shadow private static CreativeModeTab selectedTab;
    protected CreativeScreenMixin(AbstractContainerMenu menu,Inventory inv,Component title){super(menu,inv,title);}

    // Creative's inventory tab creates a wrapper of each real InventoryMenu slot.
    // Prevent vanilla's default grid positioning for the extra index from overlapping the hotbar.
    @ModifyArgs(method="selectTab",at=@At(value="INVOKE",target=
        "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;<init>(Lnet/minecraft/world/inventory/Slot;III)V"))
    private void lya$positionSlot(Args args) {
        Slot wrapped=args.get(0);
        if(wrapped instanceof LyaCharmSlot){
            args.set(2,LyaCharmSlot.CREATIVE_X); args.set(3,LyaCharmSlot.CREATIVE_Y);
        }
    }
    @Inject(method="renderBg",at=@At("TAIL"))
    private void lya$drawSlot(GuiGraphics gui,float partial,int mouseX,int mouseY,CallbackInfo ci) {
        if(selectedTab.getType()!=CreativeModeTab.Type.INVENTORY) return;
        for(Slot slot: menu.slots) if(slot.container instanceof LyaCharmContainer){
            CharmSlotGraphics.draw(gui,leftPos+slot.x,topPos+slot.y,!slot.hasItem()); break;
        }
    }
}
