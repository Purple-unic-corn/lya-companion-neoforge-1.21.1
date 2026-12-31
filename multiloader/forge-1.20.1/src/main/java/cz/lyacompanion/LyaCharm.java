package cz.lyacompanion;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import java.util.List;

public final class LyaCharm extends Item {
    public LyaCharm(Properties props) { super(props); }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        ItemStack s=player.getItemInHand(hand);
        if (player instanceof ServerPlayer p) activate(p,s,p.isShiftKeyDown());
        return InteractionResultHolder.sidedSuccess(s,level.isClientSide);
    }
    static void activate(ServerPlayer p,ItemStack stack,boolean search) {
        if(p.isSpectator()||!p.isAlive())return;
        if(!LyaCharmBinding.valid(p,stack)){
            LyaState.message(p,LyaState.status(p)==LyaState.NONE?"need_egg":"charm_invalid");return;
        }
        if(p.getCooldowns().isOnCooldown(LyaMod.CHARM.get())) return;
        int state=LyaState.status(p);
        if(state==LyaState.NONE) LyaState.message(p,"need_egg");
        else if(state==LyaState.RESTING) {
            long seconds=Math.max(1,(LyaState.data(p).getLong("RestUntil")-LyaState.now(p)+19)/20);
            LyaState.message(p,"recovering",seconds);
        } else if(state==LyaState.STORED) LyaState.summon(p);
        else if(search) {
            LyaEntity dog=LyaState.active(p);
            if(dog==null || dog.level()!=p.level() || dog.distanceToSqr(p)>24*24) LyaState.message(p,"call_first");
            else dog.requestSearch(p);
        } else LyaState.store(p);
        p.getCooldowns().addCooldown(LyaMod.CHARM.get(),12);
    }
    @Override public void appendHoverText(ItemStack s, net.minecraft.world.level.Level c, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.lyacompanion.charm"));
        t.add(Component.translatable("tooltip.lyacompanion.search"));
        t.add(Component.translatable("tooltip.lyacompanion.equipped",Component.keybind("key.lyacompanion.charm"),Component.keybind("key.lyacompanion.search")));
    }
}
