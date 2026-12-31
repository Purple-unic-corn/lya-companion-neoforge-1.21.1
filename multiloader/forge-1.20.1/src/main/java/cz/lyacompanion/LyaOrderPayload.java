package cz.lyacompanion;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public record LyaOrderPayload(int order) {
    public static void handle(LyaOrderPayload packet,Supplier<NetworkEvent.Context> context){
        if(context.get().getSender()!=null)activate(context.get().getSender(),packet.order());
    }
    static boolean activate(ServerPlayer p,int id){
        LyaOrder order=LyaOrder.fromId(id);
        if(order==null||!p.isAlive()||p.isSpectator())return false;
        if(!LyaCharmBinding.valid(p,LyaCharmStorage.get(p))){
            LyaState.message(p,"slot_empty");return false;
        }
        LyaEntity dog=LyaState.active(p);
        if(dog==null||dog.level()!=p.level()||dog.distanceToSqr(p)>24*24){
            LyaState.message(p,"call_first");return false;
        }
        long now=LyaState.now(p);
        if(now<LyaState.data(p).getLong("NextOrderPacket"))return false;
        LyaState.data(p).putLong("NextOrderPacket",now+5);
        return dog.orders().command(p,order);
    }
}
