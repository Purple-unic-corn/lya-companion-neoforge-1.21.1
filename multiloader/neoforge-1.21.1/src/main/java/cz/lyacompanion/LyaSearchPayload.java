package cz.lyacompanion;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record LyaSearchPayload(int target) implements CustomPacketPayload {
    public static final Type<LyaSearchPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"search_target"));
    public static final StreamCodec<RegistryFriendlyByteBuf,LyaSearchPayload> CODEC=StreamCodec.composite(
        ByteBufCodecs.VAR_INT,LyaSearchPayload::target,LyaSearchPayload::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(LyaSearchPayload packet,IPayloadContext context){
        if(context.player() instanceof ServerPlayer p)activate(p,packet.target());
    }
    static boolean activate(ServerPlayer p,int id){
        LyaTrackTarget target=LyaTrackTarget.fromId(id);
        if(target==null||target==LyaTrackTarget.LEGACY||!p.isAlive()||p.isSpectator())return false;
        if(!LyaCharmBinding.valid(p,p.getData(LyaMod.CHARM_EQUIPMENT))){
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
