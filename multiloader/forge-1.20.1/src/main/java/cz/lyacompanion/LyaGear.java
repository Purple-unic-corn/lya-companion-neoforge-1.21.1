package cz.lyacompanion;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

/** Player-owned data, not entity drops: survives recall, death, and dimension changes. */
final class LyaGear extends SimpleContainer {
    static final int MOUTH=0, BAG=1, FIRST=2, SIZE=14;
    static final int NORMAL=0, PEACEFUL=1, AGGRESSIVE=2;
    private final ServerPlayer owner;
    private boolean loading;

    LyaGear(ServerPlayer owner) {
        super(SIZE);
        this.owner=owner;
        loading=true;
        NonNullList<ItemStack> loaded=NonNullList.withSize(SIZE,ItemStack.EMPTY);
        ContainerHelper.loadAllItems(LyaState.data(owner).getCompound("Gear"),loaded);
        for(int i=0;i<SIZE;i++)super.setItem(i,loaded.get(i));
        loading=false;
    }
    static int stance(ServerPlayer owner) {
        return Math.max(NORMAL,Math.min(AGGRESSIVE,LyaState.data(owner).getInt("Stance")));
    }
    static void setStance(ServerPlayer owner,int stance) {
        if(stance<NORMAL || stance>AGGRESSIVE) return;
        LyaState.data(owner).putInt("Stance",stance);
        sync(owner);
    }
    int capacity(){return Math.min(LyaBagItem.capacity(getItem(BAG)),LyaGrowth.age(owner).maxBag);}
    boolean hasBag(){return capacity()>0;}
    static boolean emptyCargo(net.minecraft.world.Container c) {
        for(int i=FIRST;i<SIZE;i++) if(!c.getItem(i).isEmpty()) return false;
        return true;
    }
    @Override public void setChanged(){
        super.setChanged();
        if(loading||owner==null)return;
        NonNullList<ItemStack> saved=NonNullList.withSize(SIZE,ItemStack.EMPTY);
        for(int i=0;i<SIZE;i++)saved.set(i,getItem(i));
        LyaState.data(owner).put("Gear",ContainerHelper.saveAllItems(new CompoundTag(),saved));
        LyaEntity dog=LyaState.active(owner);
        if(dog!=null){dog.applySkills(owner,true);dog.applyGear(getItem(MOUTH),capacity(),stance(owner));}
    }
    static void sync(ServerPlayer owner){
        LyaEntity dog=LyaState.active(owner);
        if(dog!=null){
            LyaGear gear=new LyaGear(owner);
            dog.applySkills(owner,true);
            dog.applyGear(gear.getItem(MOUTH),gear.capacity(),stance(owner));
        }
    }
}
