package cz.lyacompanion;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Player-scoped NBT and companion equipment; data persisted by PlayerDataMixin. */
public interface LyaPlayerData {
    CompoundTag lya$persistent();
    ItemStack lya$charm();
    void lya$charm(ItemStack stack);
    static CompoundTag persistent(Player player){return ((LyaPlayerData)player).lya$persistent();}
    static ItemStack charm(Player player){return ((LyaPlayerData)player).lya$charm();}
    static void charm(Player player,ItemStack stack){((LyaPlayerData)player).lya$charm(stack);}
}
