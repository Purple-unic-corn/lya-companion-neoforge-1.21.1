package cz.lyacompanion;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
public record LyaMenuOpenData(int entityId,boolean fromInventory){
   public static final StreamCodec<RegistryFriendlyByteBuf,LyaMenuOpenData> CODEC=StreamCodec.composite(
       ByteBufCodecs.VAR_INT,LyaMenuOpenData::entityId,ByteBufCodecs.BOOL,LyaMenuOpenData::fromInventory,LyaMenuOpenData::new);
}
