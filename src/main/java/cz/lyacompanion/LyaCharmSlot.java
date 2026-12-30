package cz.lyacompanion;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;

public final class LyaCharmSlot extends Slot {
    public static final int SURVIVAL_X=77, SURVIVAL_Y=44;
    public static final int CREATIVE_X=35, CREATIVE_Y=38;
    public LyaCharmSlot(Player player){
        super(new LyaCharmContainer(player),0,SURVIVAL_X,SURVIVAL_Y);
    }
    @Override public boolean mayPlace(ItemStack stack){return stack.is(LyaMod.CHARM.get());}
    @Override public int getMaxStackSize(){return 1;}
    public static LyaCharmSlot find(AbstractContainerMenu menu){
        for(Slot slot: menu.slots) if(slot instanceof LyaCharmSlot charm) return charm;
        return null;
    }
}
