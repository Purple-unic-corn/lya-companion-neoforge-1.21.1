package cz.lyacompanion;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public record LyaInventoryPayload(boolean fromInventory) implements CustomPacketPayload {
    public LyaInventoryPayload(){this(false);}
    public static final Type<LyaInventoryPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"inventory"));
    public static final StreamCodec<RegistryFriendlyByteBuf,LyaInventoryPayload> CODEC=StreamCodec.composite(net.minecraft.network.codec.ByteBufCodecs.BOOL,LyaInventoryPayload::fromInventory,LyaInventoryPayload::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(LyaInventoryPayload payload,ServerPlayNetworking.Context context){
        ServerPlayer p=context.player(); if(!p.isAlive() || p.isSpectator()) return;
        if(!LyaPlayerData.charm(p).is(LyaMod.CHARM.get())){
            LyaState.message(p,"slot_empty"); return;
        }
        if(LyaState.status(p)==LyaState.NONE){LyaState.message(p,"need_egg");return;}
        if(!LyaCharmBinding.valid(p,LyaPlayerData.charm(p))){LyaState.message(p,"charm_invalid");return;}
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
        p.openMenu(new LyaMenuProvider<>((id,inv,player)->new LyaInventoryMenu(id,inv,p,entityId,fromInventory),
            Component.translatable("menu.lyacompanion.inventory"),new LyaMenuOpenData(entityId,fromInventory)));
    }
}
