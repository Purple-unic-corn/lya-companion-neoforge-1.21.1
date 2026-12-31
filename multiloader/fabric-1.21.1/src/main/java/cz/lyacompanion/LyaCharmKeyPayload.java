package cz.lyacompanion;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public record LyaCharmKeyPayload(boolean search) implements CustomPacketPayload {
    public static final Type<LyaCharmKeyPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"charm_key"));
    public static final StreamCodec<RegistryFriendlyByteBuf,LyaCharmKeyPayload> CODEC=StreamCodec.composite(
        ByteBufCodecs.BOOL,LyaCharmKeyPayload::search,LyaCharmKeyPayload::new);

    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(LyaCharmKeyPayload payload,ServerPlayNetworking.Context context){
        ServerPlayer player=context.player();  activate(player,payload.search());
    }
    static void activate(ServerPlayer player,boolean search){
        if(player.isSpectator() || !player.isAlive()) return;
        if(!LyaPlayerData.charm(player).is(LyaMod.CHARM.get())){
            LyaState.message(player,"slot_empty"); return;
        }
        LyaCharm.activate(player,LyaPlayerData.charm(player),search);
    }
}
