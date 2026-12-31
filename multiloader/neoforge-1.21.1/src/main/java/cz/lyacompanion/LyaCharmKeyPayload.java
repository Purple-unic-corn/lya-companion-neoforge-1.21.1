package cz.lyacompanion;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record LyaCharmKeyPayload(boolean search) implements CustomPacketPayload {
    public static final Type<LyaCharmKeyPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"charm_key"));
    public static final StreamCodec<RegistryFriendlyByteBuf,LyaCharmKeyPayload> CODEC=StreamCodec.composite(
        ByteBufCodecs.BOOL,LyaCharmKeyPayload::search,LyaCharmKeyPayload::new);

    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(LyaCharmKeyPayload payload,IPayloadContext context){
        if(context.player() instanceof ServerPlayer player) activate(player,payload.search());
    }
    static void activate(ServerPlayer player,boolean search){
        if(player.isSpectator() || !player.isAlive()) return;
        if(!player.getData(LyaMod.CHARM_EQUIPMENT).is(LyaMod.CHARM.get())){
            LyaState.message(player,"slot_empty"); return;
        }
        LyaCharm.activate(player,player.getData(LyaMod.CHARM_EQUIPMENT),search);
    }
}
