package cz.lyacompanion;
import net.minecraft.world.item.ItemStack;
public final class LyaCompat {
    private LyaCompat(){}
    public static int clamp(int x,int min,int max){return Math.max(min,Math.min(x,max));}
    public static long clamp(long x,long min,long max){return Math.max(min,Math.min(x,max));}
    public static double clamp(double x,double min,double max){return Math.max(min,Math.min(x,max));}
    public static boolean wolfFood(ItemStack stack){
        var food=stack.getItem().getFoodProperties();
        return food!=null&&food.isMeat();
    }
}
