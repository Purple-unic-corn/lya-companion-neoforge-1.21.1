package cz.lyacompanion.mixin;

import cz.lyacompanion.LyaPlayerData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerDataMixin implements LyaPlayerData {
    @Unique private CompoundTag lya$persistentData=new CompoundTag();
    @Unique private ItemStack lya$charmEquipment=ItemStack.EMPTY;
    @Override public CompoundTag lya$persistent(){return lya$persistentData;}
    @Override public ItemStack lya$charm(){return lya$charmEquipment;}
    @Override public void lya$charm(ItemStack value){lya$charmEquipment=value;}
    @Inject(method="addAdditionalSaveData",at=@At("TAIL"))
    private void lya$save(CompoundTag nbt,CallbackInfo ci){
        Player self=(Player)(Object)this;
        nbt.put("LyaPlayerPersistent",lya$persistentData.copy());
        nbt.put("LyaCharmEquipment",lya$charmEquipment.saveOptional(self.registryAccess()));
    }
    @Inject(method="readAdditionalSaveData",at=@At("TAIL"))
    private void lya$load(CompoundTag nbt,CallbackInfo ci){
        Player self=(Player)(Object)this;
        lya$persistentData=nbt.getCompound("LyaPlayerPersistent").copy();
        lya$charmEquipment=ItemStack.parseOptional(self.registryAccess(),nbt.getCompound("LyaCharmEquipment"));
    }
}
