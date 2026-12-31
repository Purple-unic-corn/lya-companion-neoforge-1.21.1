package cz.lyacompanion;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import java.util.List;

public final class LyaEgg extends Item {
    public LyaEgg(Properties props) { super(props); }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        ItemStack held=player.getItemInHand(hand);
        if (player instanceof ServerPlayer p) {
            if(!p.getAbilities().instabuild||p.isSpectator()){LyaState.message(p,"egg_creative_only");return InteractionResultHolder.fail(held);}
            boolean first=LyaState.status(p)==LyaState.NONE;
            LyaState.adopt(p);
            ItemStack charm=LyaCharmBinding.issue(p);
            LyaAdvancements.adopted(p);
            p.setItemInHand(hand,charm);
            p.getCooldowns().addCooldown(LyaMod.CHARM.get(),10);
            if(first) LyaState.summon(p); else LyaState.message(p,"charm_replaced");
            return InteractionResultHolder.success(charm);
        }
        return InteractionResultHolder.sidedSuccess(held,level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack s, net.minecraft.world.level.Level c, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.lyacompanion.egg"));
    }
}
