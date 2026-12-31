package cz.lyacompanion;

import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuConstructor;

/** Switching companion tabs is one visual session. Vanilla server cleanup still occurs. */
record LyaMenuProvider(MenuConstructor constructor,Component title) implements MenuProvider {
    @Override public Component getDisplayName(){return title;}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inventory,Player player){return constructor.createMenu(id,inventory,player);}
    @Override public boolean shouldTriggerClientSideContainerClosingOnOpen(){return false;}
}
