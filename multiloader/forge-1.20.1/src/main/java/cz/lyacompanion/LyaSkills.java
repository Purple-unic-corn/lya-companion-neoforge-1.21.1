package cz.lyacompanion;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.particles.ParticleTypes;

/** Server-owned progression. Derived balances cannot be minted by client packets. */
final class LyaSkills {
    private static final String SKILLS="Skills", MASTERS="Masteries";
    private LyaSkills(){}
    static CompoundTag ranks(ServerPlayer p){
        CompoundTag d=LyaState.data(p);
        if(!d.contains(SKILLS)) d.put(SKILLS,new CompoundTag());
        return d.getCompound(SKILLS);
    }
    static int rank(ServerPlayer p,LyaSkill skill){return cz.lyacompanion.LyaCompat.clamp(ranks(p).getInt(skill.key()),0,3);}
    static int spent(ServerPlayer p){
        int total=0;for(LyaSkill s:LyaSkill.values())total+=LyaSkill.spent(rank(p,s));return total;
    }
    static long points(ServerPlayer p){return Math.max(0,Math.min((long)LyaSkill.TOTAL_COST,LyaProgress.level(p))-spent(p));}
    static boolean complete(ServerPlayer p){return spent(p)==LyaSkill.TOTAL_COST;}
    static long prestigeFor(long level,int spent){return spent==LyaSkill.TOTAL_COST?Math.max(0,level-LyaSkill.TOTAL_COST)/10:0;}
    static long prestige(ServerPlayer p){return prestigeFor(LyaProgress.level(p),spent(p));}
    static int masterMask(ServerPlayer p){return LyaState.data(p).getInt(MASTERS)&15;}
    static boolean master(ServerPlayer p,LyaMastery m){return (masterMask(p)&m.bit())!=0;}
    static long prestigePoints(ServerPlayer p){return Math.max(0,prestige(p)-Integer.bitCount(masterMask(p)));}
    static int maxHealth(ServerPlayer p){return LyaGrowth.age(p).baseHealth+4*rank(p,LyaSkill.HEALTH);}
    static int restSeconds(ServerPlayer p){return 30-5*rank(p,LyaSkill.RECOVERY);}
    static int radius(int rank,boolean master){return master?32:12+4*rank;}
    static int vertical(int rank,boolean master){return master?12:rank==0?5:4+2*rank;}
    static int rareChance(int rank,boolean master){return master?25:new int[]{10,12,15,20}[rank];}
    static int findMin(int rank){return new int[]{240,180,120,120}[rank];}
    static int findMax(int rank){return new int[]{480,360,300,240}[rank];}
    static int searchSeconds(int rank){return 90-15*rank;}
    static int attackTicks(int rank){return Math.round(20f/(1f+.1f*rank));}
    static int regenSeconds(int rank){return new int[]{0,30,20,12}[rank];}
    static int healSeconds(int rank){return new int[]{0,35,30,25}[rank];}
    static int effectSeconds(LyaSkill skill,int rank){
        if(rank==0)return 0;
        return skill==LyaSkill.RESIST?new int[]{0,5,8,8}[rank]:new int[]{0,8,14,14}[rank];
    }
    static boolean buy(ServerPlayer p,LyaSkill skill){
        if(!LyaInventoryMenu.canOpen(p))return false;
        int old=rank(p,skill),cost=LyaSkill.nextCost(old);
        if(cost==0||points(p)<cost)return false;
        int oldMax=maxHealth(p);
        long oldPrestige=prestige(p);
        ranks(p).putInt(skill.key(),old+1);
        LyaEntity dog=LyaState.active(p);
        if(dog==null&&skill==LyaSkill.HEALTH){
            CompoundTag d=LyaState.data(p);
            d.putFloat("Health",Math.min(maxHealth(p),d.getFloat("Health")+maxHealth(p)-oldMax));
        }
        LyaGear.sync(p);
        if(dog!=null)LyaState.update(p,dog);
        long now=LyaState.now(p);CompoundTag d=LyaState.data(p);
        if(skill==LyaSkill.TREASURE && d.contains("NextFind"))
            d.putLong("NextFind", Math.min(d.getLong("NextFind"),now+20L*findMax(old+1)));
        if(skill==LyaSkill.SEARCH && d.contains("NextSearch"))
            d.putLong("NextSearch",Math.min(d.getLong("NextSearch"),now+20L*searchSeconds(old+1)));
        if(skill==LyaSkill.RECOVERY&&LyaState.status(p)==LyaState.RESTING)
            d.putLong("RestUntil",Math.min(d.getLong("RestUntil"),now+20L*restSeconds(p)));
        if(skill==LyaSkill.HEAL)d.putLong("NextSkillHeal",now);
        if(skill==LyaSkill.SPEED||skill==LyaSkill.LUCK||skill==LyaSkill.RESIST)d.putLong("NextSkillBuff",now);
        LyaState.message(p,"skill_learned",net.minecraft.network.chat.Component.translatable("skill.lyacompanion."+skill.key()),old+1);
        if(prestige(p)>oldPrestige) celebrate(p,prestige(p));
        LyaAdvancements.progression(p);
        return true;
    }
    static boolean buyMaster(ServerPlayer p,LyaMastery m){
        if(!LyaInventoryMenu.canOpen(p)||!complete(p)||master(p,m)||prestigePoints(p)<1)return false;
        LyaState.data(p).putInt(MASTERS,masterMask(p)|m.bit());
        LyaGear.sync(p);
        LyaState.message(p,"master_learned",net.minecraft.network.chat.Component.translatable("master.lyacompanion."+m.key()));
        celebrateParticles(p);
        LyaAdvancements.progression(p);
        return true;
    }
    static void celebrate(ServerPlayer p,long prestige){
        LyaState.message(p,"prestige_up",prestige);
        celebrateParticles(p);LyaGear.sync(p);
    }
    private static void celebrateParticles(ServerPlayer p){
        LyaEntity dog=LyaState.active(p);
        if(dog!=null&&dog.level() instanceof net.minecraft.server.level.ServerLevel l)
            l.sendParticles(ParticleTypes.ENCHANT,dog.getX(),dog.getY()+.8,dog.getZ(),28,.4,.35,.4,.1);
    }
    static boolean secondChance(ServerPlayer p,LyaEntity dog,net.minecraft.world.damagesource.DamageSource source){
        if(!LyaState.current(p,dog)||!master(p,LyaMastery.SECOND_CHANCE)
            ||source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))return false;
        CompoundTag d=LyaState.data(p);long now=LyaState.now(p);
        if(now<d.getLong("NextSecondChance"))return false;
        d.putLong("NextSecondChance",now+20L*600);
        dog.setHealth(2);dog.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,60,1));
        LyaState.update(p,dog);LyaState.message(p,"second_chance");celebrateParticles(p);
        return true;
    }
}
