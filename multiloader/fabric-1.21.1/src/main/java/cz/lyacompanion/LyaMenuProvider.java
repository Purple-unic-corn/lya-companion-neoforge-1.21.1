package cz.lyacompanion;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuConstructor;
/** Fabric native extended-menu data; one visual companion session. */
record LyaMenuProvider<D>(MenuConstructor constructor,Component title,D data) implements ExtendedScreenHandlerFactory<D>{
    @Override public Component getDisplayName(){return title;}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inventory,Player player){return constructor.createMenu(id,inventory,player);}
    @Override public D getScreenOpeningData(ServerPlayer player){return data;}
}
