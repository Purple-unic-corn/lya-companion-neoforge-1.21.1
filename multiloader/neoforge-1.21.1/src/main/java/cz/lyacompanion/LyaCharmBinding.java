package cz.lyacompanion;

import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** A single current token on the owner record. The original 2.0.x charm migrates once. */
final class LyaCharmBinding {
    private static final String TOKEN="CharmToken", OWNER="LyaOwner";
    private LyaCharmBinding(){}
    private static CompoundTag tag(ItemStack stack){
        return stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
    }
    private static void write(ItemStack stack,UUID owner,UUID token){
        CustomData.update(DataComponents.CUSTOM_DATA,stack,t->{t.putUUID(OWNER,owner);t.putUUID(TOKEN,token);});
    }
    static ItemStack issue(ServerPlayer player){
        UUID token=UUID.randomUUID();
        LyaState.data(player).putUUID(TOKEN,token);
        ItemStack stack=new ItemStack(LyaMod.CHARM.get());
        write(stack,player.getUUID(),token);
        return stack;
    }
    static boolean valid(ServerPlayer player,ItemStack stack){
        if(!stack.is(LyaMod.CHARM.get())||LyaState.status(player)==LyaState.NONE)return false;
        CompoundTag stored=LyaState.data(player),item=tag(stack);
        // Existing players with an authentic legacy charm retain their pet and stats.
        if(!stored.hasUUID(TOKEN)&&!item.contains(TOKEN)&&!item.contains(OWNER)){
            UUID token=UUID.randomUUID();
            stored.putUUID(TOKEN,token);write(stack,player.getUUID(),token);
            return true;
        }
        return stored.hasUUID(TOKEN)&&item.hasUUID(TOKEN)&&item.hasUUID(OWNER)
            &&stored.getUUID(TOKEN).equals(item.getUUID(TOKEN))&&player.getUUID().equals(item.getUUID(OWNER));
    }
}
