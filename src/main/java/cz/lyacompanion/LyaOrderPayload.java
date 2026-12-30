package cz.lyacompanion;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record LyaOrderPayload(int order) implements CustomPacketPayload {
    public static final Type<LyaOrderPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"order"));
    public static final StreamCodec<RegistryFriendlyByteBuf,LyaOrderPayload> CODEC=StreamCodec.composite(
        ByteBufCodecs.VAR_INT,LyaOrderPayload::order,LyaOrderPayload::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(LyaOrderPayload packet,IPayloadContext context){
        if(context.player() instanceof ServerPlayer p)activate(p,packet.order());
    }
    static boolean activate(ServerPlayer p,int id){
        LyaOrder order=LyaOrder.fromId(id);
        if(order==null||!p.isAlive()||p.isSpectator())return false;
        if(!LyaCharmBinding.valid(p,p.getData(LyaMod.CHARM_EQUIPMENT))){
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
