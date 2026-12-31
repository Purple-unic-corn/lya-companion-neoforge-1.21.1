package cz.lyacompanion;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/** Independent companion stats stored on the owner, never on a disposable summon. */
final class LyaProgress {
    static final int MAX_FOOD=20, HUNGER_SECONDS=120;
    private static final String FOOD="Food", ELAPSED="FoodSeconds", LEVEL="ExperienceLevel", XP="ExperienceProgress";
    private LyaProgress(){}
    static int food(ServerPlayer owner){
        CompoundTag d=LyaState.data(owner);
        return d.contains(FOOD)?cz.lyacompanion.LyaCompat.clamp(d.getInt(FOOD),0,MAX_FOOD):MAX_FOOD;
    }
    static void feed(ServerPlayer owner){
        CompoundTag d=LyaState.data(owner);
        d.putInt(FOOD,Math.min(MAX_FOOD,food(owner)+4));
        d.putInt(ELAPSED,0);
        syncFood(owner);
    }
    private static void syncFood(ServerPlayer owner){
        LyaEntity dog=LyaState.active(owner);
        if(dog!=null) dog.setFoodLevel(food(owner));
    }
    static void activeSecond(ServerPlayer owner){
        if(food(owner)<=0) return;
        CompoundTag d=LyaState.data(owner);
        int elapsed=cz.lyacompanion.LyaCompat.clamp(d.getInt(ELAPSED),0,HUNGER_SECONDS-1)+1;
        if(elapsed>=HUNGER_SECONDS){
            d.putInt(FOOD,food(owner)-1);
            syncFood(owner);
            elapsed=0;
        }
        d.putInt(ELAPSED,elapsed);
    }
    /** Preserve old level and fractional progress when moving from the vanilla curve. */
    private static void migrate(ServerPlayer owner){
        CompoundTag d=LyaState.data(owner);
        if(d.getInt("SkillProgressVersion")>=1)return;
        long lv=Math.max(0,d.getLong(LEVEL));
        long oldRequired=lv>=30?112+(lv-30)*9:lv>=15?37+(lv-15)*5:7+lv*2;
        long oldXp=cz.lyacompanion.LyaCompat.clamp(d.getInt(XP),0,Math.max(0,oldRequired-1));
        d.putLong(LEVEL,lv);
        d.putInt(XP,(int)(oldXp*required(lv)/Math.max(1,oldRequired)));
        d.putInt("SkillProgressVersion",1);
    }
    static long level(ServerPlayer owner){
        migrate(owner);return Math.max(0,LyaState.data(owner).getLong(LEVEL));
    }
    static int required(long level){return level>=57?120:7+2*(int)Math.max(0,level);}
    static int experience(ServerPlayer owner){
        long lv=level(owner);return cz.lyacompanion.LyaCompat.clamp(LyaState.data(owner).getInt(XP),0,required(lv)-1);
    }
    static void award(ServerPlayer owner,int amount){
        if(amount<=0||LyaState.status(owner)==LyaState.NONE)return;
        CompoundTag d=LyaState.data(owner);
        long lv=level(owner), previous=lv, before=LyaSkills.prestige(owner);
        long xp=(long)experience(owner)+amount;
        while(lv<57 && xp>=required(lv)){xp-=required(lv++);}
        if(lv>=57){
            long gain=Math.min(xp/120,Long.MAX_VALUE-lv);
            lv+=gain;xp=lv==Long.MAX_VALUE?0:xp%120;
        }
        d.putLong(LEVEL,lv);d.putInt(XP,(int)xp);
        if(lv>previous)LyaState.message(owner,"level_up",lv);
        long after=LyaSkills.prestige(owner);
        if(after>before)LyaSkills.celebrate(owner,after);
        LyaAdvancements.progression(owner);
    }
    /** Timers survive hiding, resummoning and relogging. */
    static boolean activity(ServerPlayer owner,String key,int amount,int cooldownSeconds){
        CompoundTag d=LyaState.data(owner);
        if(LyaState.status(owner)==LyaState.NONE)return false;
        long now=LyaState.now(owner);String k="XpCooldown_"+key;
        if(now<d.getLong(k))return false;
        d.putLong(k,now+20L*cooldownSeconds);award(owner,amount);return true;
    }
    static void walking(ServerPlayer owner,double meters){
        if(!(meters>0&&meters<=2)||LyaState.status(owner)!=LyaState.ACTIVE)return;
        LyaAdvancements.walking(owner,meters);
        CompoundTag d=LyaState.data(owner);
        double total=d.getDouble("WalkMeters");
        if(!Double.isFinite(total)||total<0||total>=100)total=0;
        total+=meters;
        if(total>=100){total-=100;award(owner,1);}
        d.putDouble("WalkMeters",total);
    }
}
