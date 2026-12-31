package cz.lyacompanion;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** A single, player-owned, serialized equipment slot. No synthetic copy of the charm. */
public final class LyaCharmContainer implements Container {
    private final Player owner;
    public LyaCharmContainer(Player owner) { this.owner=owner; }

    @Override public int getContainerSize(){ return 1; }
    @Override public int getMaxStackSize(){ return 1; }
    @Override public boolean isEmpty(){ return getItem(0).isEmpty(); }
    @Override public ItemStack getItem(int slot){
        return slot==0?owner.getData(LyaMod.CHARM_EQUIPMENT):ItemStack.EMPTY;
    }
    @Override public boolean canPlaceItem(int slot,ItemStack stack){
        return slot==0 && stack.is(LyaMod.CHARM.get());
    }
    @Override public ItemStack removeItem(int slot,int amount) {
        if(slot!=0 || amount<=0) return ItemStack.EMPTY;
        ItemStack old=getItem(0);
        if(old.isEmpty()) return ItemStack.EMPTY;
        ItemStack taken=old.split(amount);
        if(old.isEmpty()) owner.setData(LyaMod.CHARM_EQUIPMENT,ItemStack.EMPTY);
        return taken;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) {
        if(slot!=0) return ItemStack.EMPTY;
        ItemStack old=getItem(0);
        owner.setData(LyaMod.CHARM_EQUIPMENT,ItemStack.EMPTY);
        return old;
    }
    @Override public void setItem(int slot,ItemStack stack){
        if(slot!=0) return;
        if(stack.isEmpty()) owner.setData(LyaMod.CHARM_EQUIPMENT,ItemStack.EMPTY);
        else if(canPlaceItem(slot,stack)) owner.setData(LyaMod.CHARM_EQUIPMENT,stack.copyWithCount(1));
    }
    @Override public void setChanged(){/* The entity attachment is serialized with the player's data. */}
    @Override public boolean stillValid(Player player){return owner==player;}
    @Override public void clearContent(){owner.setData(LyaMod.CHARM_EQUIPMENT,ItemStack.EMPTY);}
}
