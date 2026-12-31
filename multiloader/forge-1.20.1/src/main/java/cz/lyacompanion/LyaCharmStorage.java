package cz.lyacompanion;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Persistent one-slot equipment capability on every logical player; inventory menu synchronizes the slot. */
public final class LyaCharmStorage implements ICapabilitySerializable<CompoundTag> {
    private static final Capability<LyaCharmStorage> TYPE=CapabilityManager.get(new CapabilityToken<>(){});
    private static final ResourceLocation ID=new ResourceLocation(LyaMod.ID,"charm_equipment");
    private ItemStack charm=ItemStack.EMPTY;
    private final LazyOptional<LyaCharmStorage> optional=LazyOptional.of(()->this);
    static void register(RegisterCapabilitiesEvent event){event.register(LyaCharmStorage.class);}
    static void attach(AttachCapabilitiesEvent<Entity> event){
        if(event.getObject() instanceof Player){
            var storage=new LyaCharmStorage();event.addCapability(ID,storage);event.addListener(storage.optional::invalidate);
        }
    }
    static void clonePlayer(Player original,Player copy){
        original.reviveCaps();
        try { original.getCapability(TYPE).ifPresent(old->copy.getCapability(TYPE).ifPresent(next->next.charm=old.charm.copy())); }
        finally { original.invalidateCaps(); }
    }
    public static ItemStack get(Player player){return player.getCapability(TYPE).map(s->s.charm).orElse(ItemStack.EMPTY);}
    public static void set(Player player,ItemStack stack){player.getCapability(TYPE).ifPresent(s->s.charm=stack);}
    @Override public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap,@Nullable Direction side){return TYPE.orEmpty(cap,optional);}
    @Override public CompoundTag serializeNBT(){return charm.save(new CompoundTag());}
    @Override public void deserializeNBT(CompoundTag tag){charm=ItemStack.of(tag);}
}
