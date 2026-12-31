package cz.lyacompanion;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public record LyaCharmKeyPayload(boolean search) {
    public static void handle(LyaCharmKeyPayload payload,Supplier<NetworkEvent.Context> context){
        if(context.get().getSender()!=null) activate(context.get().getSender(),payload.search());
    }
    static void activate(ServerPlayer player,boolean search){
        if(player.isSpectator() || !player.isAlive()) return;
        if(!LyaCharmStorage.get(player).is(LyaMod.CHARM.get())){
            LyaState.message(player,"slot_empty"); return;
        }
        LyaCharm.activate(player,LyaCharmStorage.get(player),search);
    }
}
