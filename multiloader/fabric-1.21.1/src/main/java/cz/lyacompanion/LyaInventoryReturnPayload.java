package cz.lyacompanion;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/** Return from the modal companion menu to the real player inventory; no client-supplied items. */
public record LyaInventoryReturnPayload(int menuId) implements CustomPacketPayload {
    public static final Type<LyaInventoryReturnPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"inventory_return"));
    public static final StreamCodec<RegistryFriendlyByteBuf,LyaInventoryReturnPayload> CODEC=StreamCodec.composite(
        ByteBufCodecs.VAR_INT,LyaInventoryReturnPayload::menuId,LyaInventoryReturnPayload::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(LyaInventoryReturnPayload msg,ServerPlayNetworking.Context context){
        ServerPlayer p=context.player(); close(p,msg.menuId());
    }
    static boolean close(ServerPlayer p,int menuId){
        var menu=p.containerMenu;
        boolean overlay=menu instanceof LyaInventoryMenu equipment&&equipment.fromInventory()
            ||menu instanceof LyaSkillsMenu skills&&skills.fromInventory();
        if(!overlay||menu.containerId!=menuId)return false;
        // The server's normal removed() returns the carried stack or drops overflow safely.
        p.doCloseContainer();
        // Full sync repairs the default crafting result and all slots after the client switched screens.
        p.inventoryMenu.sendAllDataToRemote();
        return true;
    }
}
