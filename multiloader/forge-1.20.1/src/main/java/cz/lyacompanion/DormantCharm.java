package cz.lyacompanion;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public final class DormantCharm extends Item {
    public DormantCharm(Properties props){super(props);}
    @Override public InteractionResult useOn(UseOnContext ctx){
        if(ctx.getPlayer() instanceof ServerPlayer p&&ctx.getLevel() instanceof ServerLevel l)
            LyaHome.activate(p,l,ctx.getClickedPos(),ctx.getHand());
        return InteractionResult.sidedSuccess(ctx.getLevel().isClientSide);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        if(player instanceof ServerPlayer p)LyaState.message(p,"home_need_bed");
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand),level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack s,net.minecraft.world.level.Level c,List<Component> t,TooltipFlag f){
        t.add(Component.translatable("tooltip.lyacompanion.dormant_charm"));
    }
}
