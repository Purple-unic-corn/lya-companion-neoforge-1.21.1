package cz.lyacompanion;

import net.minecraft.network.chat.Component;

/** Stable persisted stage and age-specific base attributes; vanilla baby timers are not used. */
public enum LyaAge {
    PUPPY(12,2.0,4,.72f), TEEN(18,3.5,8,.88f), ADULT(24,5.0,12,1f);
    public final int baseHealth,maxBag;
    public final double baseAttack;
    public final float scale;
    LyaAge(int hp,double attack,int bag,float scale){baseHealth=hp;baseAttack=attack;maxBag=bag;this.scale=scale;}
    public String key(){return name().toLowerCase(java.util.Locale.ROOT);}
    public Component label(){return Component.translatable("age.lyacompanion."+key());}
    public LyaAge next(){return this==PUPPY?TEEN:this==TEEN?ADULT:null;}
    public static LyaAge fromId(int id){return id>=0&&id<values().length?values()[id]:ADULT;}
    public static LyaAge requiredForBag(int capacity){return capacity<=4?PUPPY:capacity<=8?TEEN:ADULT;}
    public int requiredLevel(){return this==TEEN?5:this==ADULT?12:0;}
    public int requiredWalk(){return this==TEEN?250:this==ADULT?1000:0;}
    public int requiredCare(){return this==TEEN?3:this==ADULT?8:0;}
}
