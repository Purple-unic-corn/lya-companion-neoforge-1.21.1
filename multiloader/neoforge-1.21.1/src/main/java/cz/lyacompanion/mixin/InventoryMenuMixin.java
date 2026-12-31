package cz.lyacompanion.mixin;

import cz.lyacompanion.LyaCharmSlot;
import cz.lyacompanion.LyaMod;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=InventoryMenu.class,remap=false)
public abstract class InventoryMenuMixin extends AbstractContainerMenu {
    protected InventoryMenuMixin(MenuType<?> type,int id){super(type,id);}

    // On both logical sides, append after the four armor slots, normal inventory and off-hand.
    @Inject(method="<init>",at=@At("RETURN"))
    private void lya$addCharmSlot(Inventory inventory,boolean active,Player owner,CallbackInfo ci){
        if(LyaCharmSlot.find(this)==null) addSlot(new LyaCharmSlot(owner));
    }

    @Inject(method="quickMoveStack",at=@At("HEAD"),cancellable=true)
    private void lya$quickMove(Player player,int index,CallbackInfoReturnable<ItemStack> cir){
        LyaCharmSlot charm=LyaCharmSlot.find(this);
        if(charm==null || index<0 || index>=slots.size()) return;
        Slot source=slots.get(index);
        if(!source.hasItem() || !source.mayPickup(player)) return;
        ItemStack stack=source.getItem();
        boolean unequip=source==charm;
        boolean equip=index>=9 && index<=45 && stack.is(LyaMod.CHARM.get()) && !charm.hasItem();
        if(!unequip && !equip) return;
        ItemStack original=stack.copy();
        boolean moved=unequip
            ?moveItemStackTo(stack,9,45,false)
            :moveItemStackTo(stack,charm.index,charm.index+1,false);
        if(!moved || stack.getCount()==original.getCount()){
            cir.setReturnValue(ItemStack.EMPTY); return;
        }
        if(stack.isEmpty()) source.setByPlayer(ItemStack.EMPTY,original);
        else source.setChanged();
        source.onTake(player,stack);
        cir.setReturnValue(original);
    }
}
