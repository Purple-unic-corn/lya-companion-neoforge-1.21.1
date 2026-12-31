package cz.lyacompanion;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public record LyaInventoryPayload(boolean fromInventory) {
    public LyaInventoryPayload(){this(false);}
    static void encode(LyaInventoryPayload payload,FriendlyByteBuf buf){buf.writeBoolean(payload.fromInventory);}
    static LyaInventoryPayload decode(FriendlyByteBuf buf){return new LyaInventoryPayload(buf.readBoolean());}
    public static void handle(LyaInventoryPayload payload,Supplier<NetworkEvent.Context> context){
        ServerPlayer p=context.get().getSender();
        if(p==null || !p.isAlive() || p.isSpectator()) return;
        if(!LyaCharmStorage.get(p).is(LyaMod.CHARM.get())){
            LyaState.message(p,"slot_empty"); return;
        }
        if(LyaState.status(p)==LyaState.NONE){LyaState.message(p,"need_egg");return;}
        if(!LyaCharmBinding.valid(p,LyaCharmStorage.get(p))){LyaState.message(p,"charm_invalid");return;}
        if(!canRequest(p))return;
        openEquipment(p,payload.fromInventory());
    }
    static boolean canRequest(ServerPlayer p){
        return p.containerMenu==p.inventoryMenu&&p.inventoryMenu.getCarried().isEmpty()&&LyaInventoryMenu.canOpen(p);
    }
    static void openEquipment(ServerPlayer p){openEquipment(p,false);}
    static void openEquipment(ServerPlayer p,boolean fromInventory){
        if(!LyaInventoryMenu.canOpen(p))return;
        if(!p.containerMenu.getCarried().isEmpty())return;
        LyaEntity dog=LyaState.active(p);
        int entityId=dog!=null && dog.level()==p.level()?dog.getId():-1;
        net.minecraftforge.network.NetworkHooks.openScreen(p,new LyaMenuProvider((id,inv,player)->new LyaInventoryMenu(id,inv,p,entityId,fromInventory),
            Component.translatable("menu.lyacompanion.inventory")),buf->{buf.writeVarInt(entityId);buf.writeBoolean(fromInventory);});
    }
}
