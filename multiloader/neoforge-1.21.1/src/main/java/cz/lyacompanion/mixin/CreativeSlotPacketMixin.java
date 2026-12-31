package cz.lyacompanion.mixin;

import cz.lyacompanion.LyaCharmSlot;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla creative packets handle slots 1..45 only. Handle precisely our extra slot. */
@Mixin(value=ServerGamePacketListenerImpl.class,remap=false)
public abstract class CreativeSlotPacketMixin {
    @Shadow public ServerPlayer player;

    @Inject(method="handleSetCreativeModeSlot",at=@At("HEAD"),cancellable=true)
    private void lya$handleCharmSlot(ServerboundSetCreativeModeSlotPacket packet,CallbackInfo ci) {
        LyaCharmSlot charm=LyaCharmSlot.find(player.inventoryMenu);
        if(charm==null || packet.slotNum()!=charm.index) return;
        PacketUtils.ensureRunningOnSameThread(packet,(ServerGamePacketListenerImpl)(Object)this,player.serverLevel());
        ItemStack stack=packet.itemStack();
        if(player.gameMode.isCreative() && (stack.isEmpty() || (charm.mayPlace(stack) && stack.getCount()==1))) {
            charm.setByPlayer(stack);
            player.inventoryMenu.broadcastChanges();
        } else {
            // Correct invalid or non-creative client state without touching other slots.
            player.inventoryMenu.broadcastFullState();
        }
        ci.cancel();
    }
}
