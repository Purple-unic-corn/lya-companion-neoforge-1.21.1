package cz.lyacompanion;

import java.util.function.Function;
import java.util.function.ToIntFunction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.DataSlot;

/** Vanilla menu DataSlot wire values are signed shorts. Split the uncapped long level into four limbs. */
final class LyaMenuData {
    private final DataSlot[] levelParts=new DataSlot[4];
    private final DataSlot progress,needed;
    LyaMenuData(Player p,Function<DataSlot,DataSlot> add){
        for(int i=0;i<4;i++){final int shift=16*i;levelParts[i]=stat(p,add,0,owner->(int)(LyaProgress.level(owner)>>>shift)&65535);}
        progress=stat(p,add,0,LyaProgress::experience);
        needed=stat(p,add,7,owner->LyaProgress.required(LyaProgress.level(owner)));
    }
    static DataSlot stat(Player p,Function<DataSlot,DataSlot> add,int initial,ToIntFunction<ServerPlayer> getter){
        return add.apply(new DataSlot(){
            private int value=initial;
            @Override public int get(){return p instanceof ServerPlayer server?getter.applyAsInt(server):value;}
            @Override public void set(int v){value=v;}
        });
    }
    long level(){
        long result=0;
        for(int i=0;i<4;i++)result|=(levelParts[i].get()&65535L)<<(16*i);
        return Math.max(0,result);
    }
    int xp(){return progress.get();}
    int needed(){return needed.get();}
}
