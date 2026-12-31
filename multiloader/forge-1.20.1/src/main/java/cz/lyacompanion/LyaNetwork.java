package cz.lyacompanion;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.simple.SimpleChannel;
public final class LyaNetwork {
    private static final String VERSION="forge1201-1";
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(LyaMod.ID,"main"),()->VERSION,VERSION::equals,VERSION::equals);
    private LyaNetwork(){}
    static void register(){
        CHANNEL.messageBuilder(LyaCharmKeyPayload.class,0,NetworkDirection.PLAY_TO_SERVER).encoder((m,b)->b.writeBoolean(m.search())).decoder(b->new LyaCharmKeyPayload(b.readBoolean())).consumerMainThread(LyaCharmKeyPayload::handle).add();
        CHANNEL.messageBuilder(LyaInventoryPayload.class,1,NetworkDirection.PLAY_TO_SERVER).encoder(LyaInventoryPayload::encode).decoder(LyaInventoryPayload::decode).consumerMainThread(LyaInventoryPayload::handle).add();
        CHANNEL.messageBuilder(LyaInventoryReturnPayload.class,2,NetworkDirection.PLAY_TO_SERVER).encoder((m,b)->b.writeVarInt(m.menuId())).decoder(b->new LyaInventoryReturnPayload(b.readVarInt())).consumerMainThread(LyaInventoryReturnPayload::handle).add();
        CHANNEL.messageBuilder(LyaOrderPayload.class,3,NetworkDirection.PLAY_TO_SERVER).encoder((m,b)->b.writeVarInt(m.order())).decoder(b->new LyaOrderPayload(b.readVarInt())).consumerMainThread(LyaOrderPayload::handle).add();
        CHANNEL.messageBuilder(LyaSearchPayload.class,4,NetworkDirection.PLAY_TO_SERVER).encoder((m,b)->b.writeVarInt(m.target())).decoder(b->new LyaSearchPayload(b.readVarInt())).consumerMainThread(LyaSearchPayload::handle).add();
    }
    public static <T> void sendToServer(T packet){CHANNEL.sendToServer(packet);}
}
