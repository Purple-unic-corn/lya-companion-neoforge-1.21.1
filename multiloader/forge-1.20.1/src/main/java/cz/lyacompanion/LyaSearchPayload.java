package cz.lyacompanion;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public record LyaSearchPayload(int target) {
    public static void handle(LyaSearchPayload packet,Supplier<NetworkEvent.Context> context){
        if(context.get().getSender()!=null)activate(context.get().getSender(),packet.target());
    }
    static boolean activate(ServerPlayer p,int id){
        LyaTrackTarget target=LyaTrackTarget.fromId(id);
        if(target==null||target==LyaTrackTarget.LEGACY||!p.isAlive()||p.isSpectator())return false;
        if(!LyaCharmBinding.valid(p,LyaCharmStorage.get(p))){
            LyaState.message(p,"slot_empty");return false;
        }
        LyaEntity dog=LyaState.active(p);
        if(dog==null||dog.level()!=p.level()||dog.distanceToSqr(p)>24*24){
            LyaState.message(p,"call_first");return false;
        }
        int rank=LyaSkills.rank(p,LyaSkill.SEARCH);
        if(!target.unlocked(rank)){LyaState.message(p,"track_locked",target.rank);return false;}
        if(target==LyaTrackTarget.SAMPLE&&p.getMainHandItem().isEmpty()){
            LyaState.message(p,"track_sample");return false;
        }
        long now=LyaState.now(p);
        if(now<LyaState.data(p).getLong("NextOrderPacket"))return false;
        LyaState.data(p).putLong("NextOrderPacket",now+5);
        // The sample comes from the actual server inventory, never a forged item ID.
        return dog.orders().commandSearch(p,target,target==LyaTrackTarget.SAMPLE?p.getMainHandItem().getItem():null);
    }
}
