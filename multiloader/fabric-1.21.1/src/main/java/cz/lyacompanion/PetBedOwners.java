package cz.lyacompanion;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Persist a bed's owner across multiplayer logouts; old unclaimed beds remain usable. */
final class PetBedOwners extends SavedData {
    private static final Factory<PetBedOwners> FACTORY=new Factory<>(PetBedOwners::new,PetBedOwners::load,null);
    private final Map<Long,UUID> owners=new HashMap<>();
    private static PetBedOwners get(ServerLevel level){
        return level.getDataStorage().computeIfAbsent(FACTORY,"lyacompanion_bed_owners");
    }
    private static PetBedOwners load(CompoundTag tag,HolderLookup.Provider lookup){
        var result=new PetBedOwners();
        var entries=tag.getCompound("Owners");
        for(String key:entries.getAllKeys())try{
            if(entries.hasUUID(key))result.owners.put(Long.parseLong(key),entries.getUUID(key));
        }catch(IllegalArgumentException ignored){}
        return result;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider lookup){
        var entries=new CompoundTag();
        owners.forEach((pos,owner)->entries.putUUID(Long.toString(pos),owner));
        tag.put("Owners",entries);return tag;
    }
    static boolean canClaim(ServerLevel level,BlockPos pos,UUID owner){
        UUID existing=get(level).owners.get(pos.asLong());
        return existing==null||existing.equals(owner);
    }
    static boolean claim(ServerLevel level,BlockPos pos,UUID owner){
        var data=get(level);
        if(!canClaim(level,pos,owner))return false;
        if(!owner.equals(data.owners.put(pos.asLong(),owner)))data.setDirty();
        return true;
    }
    static void remove(ServerLevel level,BlockPos pos){
        var data=get(level);
        if(data.owners.remove(pos.asLong())!=null)data.setDirty();
    }
}
