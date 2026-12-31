package cz.lyacompanion;

import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

/** Server-wide death journal for companions whose owners are disconnected.
 * Keyed by both owner and entity so a retired/unloaded copy cannot kill the current companion. */
final class LyaOfflineDeaths extends SavedData {
    private static final Factory<LyaOfflineDeaths> FACTORY=new Factory<>(LyaOfflineDeaths::new,LyaOfflineDeaths::load,null);
    private CompoundTag deaths=new CompoundTag();

    static LyaOfflineDeaths get(MinecraftServer server){
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY,"lyacompanion_offline_deaths");
    }
    static LyaOfflineDeaths load(CompoundTag tag,HolderLookup.Provider lookup){
        var result=new LyaOfflineDeaths();
        result.deaths=tag.getCompound("Deaths").copy();
        return result;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider lookup){
        tag.put("Deaths",deaths.copy());return tag;
    }
    void record(UUID owner,UUID entity,long tick){
        String key=owner.toString(), id=entity.toString();
        CompoundTag entries=deaths.getCompound(key);
        if(entries.contains(id))return; // Preserve the actual first death time.
        entries.putLong(id,tick);
        deaths.put(key,entries);
        setDirty();
    }
    Long consume(UUID owner,UUID current){
        String key=owner.toString();
        if(!deaths.contains(key))return null;
        CompoundTag entries=deaths.getCompound(key);
        String id=current==null?null:current.toString();
        Long tick=id!=null&&entries.contains(id)?entries.getLong(id):null;
        // The authoritative owner is back; discard all obsolete records for that owner.
        deaths.remove(key);setDirty();
        return tick;
    }
    static void reconcile(ServerPlayer player){
        CompoundTag state=LyaState.data(player);
        UUID entity=LyaState.status(player)==LyaState.ACTIVE&&state.hasUUID("Entity")?state.getUUID("Entity"):null;
        Long death=get(player.getServer()).consume(player.getUUID(),entity);
        if(death!=null)LyaState.beginRecovery(player,entity,death);
    }
}
