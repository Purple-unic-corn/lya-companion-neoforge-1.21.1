package cz.lyacompanion;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;

/** Old dog_saddlebag retains its 12-slot identity; new sizes are separate craftable items. */
public final class LyaBagItem extends Item {
    private final int capacity;
    public LyaBagItem(Properties props,int capacity){super(props);this.capacity=capacity;}
    public static int capacity(ItemStack stack){return stack.getItem() instanceof LyaBagItem bag?bag.capacity:0;}
    public static String sizeKey(int n){return n==4?"small":n==8?"medium":"large";}
    @Override public void appendHoverText(ItemStack s,net.minecraft.world.level.Level c,List<Component> lines,TooltipFlag f){
        lines.add(Component.translatable("tooltip.lyacompanion.bag_capacity",capacity).withStyle(net.minecraft.ChatFormatting.GRAY));
        if(capacity>4)lines.add(Component.translatable("tooltip.lyacompanion.bag_requires",LyaAge.requiredForBag(capacity).label()).withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
