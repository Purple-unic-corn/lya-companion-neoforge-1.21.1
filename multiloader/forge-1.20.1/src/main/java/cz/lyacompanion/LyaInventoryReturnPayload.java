package cz.lyacompanion;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

/** Return from the modal companion menu to the real player inventory; no client-supplied items. */
public record LyaInventoryReturnPayload(int menuId) {
    public static void handle(LyaInventoryReturnPayload msg,Supplier<NetworkEvent.Context> context){
        if(context.get().getSender()!=null)close(context.get().getSender(),msg.menuId());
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
