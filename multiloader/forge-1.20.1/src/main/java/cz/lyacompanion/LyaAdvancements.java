package cz.lyacompanion;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** Server-owned milestones; bit meanings are stable, and future milestones append only. */
final class LyaAdvancements {
    enum Milestone {
        ROOT("root"), HOME("home_for_lya"),
        FEED("first_feed"), DRINK("first_drink"), REST("first_rest"), RETURN("returned_home"),
        WALK("shared_walk"), TREASURE("first_treasure"), RARE("rare_treasure"), GUIDE("first_guide"),
        KILL("first_kill"), TEAM("team_kill"), DEFEND("defend_owner"),
        SKILL("first_skill"), MAX_SKILL("max_skill"), LEVEL_25("level_25"), TREE("full_tree"),
        PRESTIGE("first_prestige"), MASTERIES("all_masteries"), GROWN_TEEN("grown_teen"), GROWN_ADULT("grown_adult");
        final String id;
        Milestone(String id){this.id=id;}
        int bit(){return 1<<ordinal();}
        String criterion(){return this==HOME?"adopted":"earned";}
    }

    private static final String EVIDENCE="AdvancementMilestones", DISTANCE="AdvWalkDistance";
    private static final String GUIDE_POS="AdvGuidePos", GUIDE_DIM="AdvGuideDimension", GUIDE_UNTIL="AdvGuideUntil";
    private LyaAdvancements(){}

    static boolean has(ServerPlayer owner,Milestone milestone){
        return (LyaState.data(owner).getInt(EVIDENCE)&milestone.bit())!=0;
    }
    private static boolean owned(ServerPlayer owner,LyaEntity dog){
        return owner!=null&&dog!=null&&owner.isAlive()&&!owner.isSpectator()&&owner.getUUID().equals(dog.getOwnerUUID())&&LyaState.current(owner,dog);
    }
    private static void grant(ServerPlayer owner,Milestone milestone){
        var holder=owner.getServer().getAdvancements().getAdvancement(new ResourceLocation(LyaMod.ID,milestone.id));
        var progress=owner.getAdvancements();
        if(holder!=null&&progress!=null&&!progress.getOrStartProgress(holder).isDone())
            progress.award(holder,milestone.criterion());
    }
    static void record(ServerPlayer owner,Milestone milestone){
        if(owner==null||owner.isSpectator()||LyaState.status(owner)==LyaState.NONE)return;
        CompoundTag data=LyaState.data(owner);
        if((data.getInt(EVIDENCE)&milestone.bit())!=0)return;
        data.putInt(EVIDENCE,data.getInt(EVIDENCE)|milestone.bit());
        grant(owner,milestone);
    }
    static void record(ServerPlayer owner,LyaEntity dog,Milestone milestone){
        if(owned(owner,dog))record(owner,milestone);
    }
    static void crafted(ServerPlayer owner){
        if(owner.isSpectator())return;
        var a=owner.getServer().getAdvancements().getAdvancement(new ResourceLocation(LyaMod.ID,"root"));
        if(a!=null)owner.getAdvancements().award(a,"crafted");
    }
    static void adopted(ServerPlayer owner){
        record(owner,Milestone.ROOT);record(owner,Milestone.HOME);
    }

    /** Backfill only milestones the saved owner record can prove. */
    static void progression(ServerPlayer owner){
        if(owner==null||owner.isSpectator()||LyaState.status(owner)==LyaState.NONE)return;
        if(LyaProgress.level(owner)>=25)record(owner,Milestone.LEVEL_25);
        int spent=LyaSkills.spent(owner);
        if(spent>0)record(owner,Milestone.SKILL);
        for(LyaSkill s:LyaSkill.values())if(LyaSkills.rank(owner,s)==3){record(owner,Milestone.MAX_SKILL);break;}
        if(LyaSkills.complete(owner))record(owner,Milestone.TREE);
        if(LyaSkills.prestige(owner)>=1)record(owner,Milestone.PRESTIGE);
        if(LyaSkills.masterMask(owner)==15)record(owner,Milestone.MASTERIES);
    }
    static void walking(ServerPlayer owner,double meters){
        if(!(meters>0&&meters<=2)||LyaState.status(owner)!=LyaState.ACTIVE||owner.isSpectator()||!owner.isAlive()
            ||owner.isPassenger()||owner.getAbilities().flying||owner.isFallFlying()||owner.isSwimming()||has(owner,Milestone.WALK))return;
        CompoundTag data=LyaState.data(owner);
        double total=data.getDouble(DISTANCE);
        if(!Double.isFinite(total)||total<0)total=0;
        total=Math.min(1000,total+meters);
        data.putDouble(DISTANCE,total);
        if(total>=1000)record(owner,Milestone.WALK);
    }
    static double distance(ServerPlayer owner){return LyaState.data(owner).getDouble(DISTANCE);}
    static void treasure(ServerPlayer owner,LyaEntity dog,ItemStack found){
        if(!owned(owner,dog)||found.isEmpty())return;
        record(owner,Milestone.TREASURE);
        if(found.is(Items.DIAMOND)||found.is(Items.EMERALD))record(owner,Milestone.RARE);
    }
    static void combatHit(ServerPlayer owner,LyaEntity dog,Entity target,boolean killed,boolean defending,boolean ownerMarked){
        // Passive livestock kills are not battle achievements.
        if(!owned(owner,dog)||!(target instanceof Mob)||(!(target instanceof Enemy)&&!defending))return;
        if(defending)record(owner,Milestone.DEFEND);
        if(killed&&!target.isAlive()){
            record(owner,Milestone.KILL);
            if(ownerMarked)record(owner,Milestone.TEAM);
        }
    }
    static void assisted(ServerPlayer owner,LyaEntity dog,Entity target,boolean defending){
        if(owned(owner,dog)&&!target.isAlive()&&target instanceof Mob&&(target instanceof Enemy||defending))record(owner,Milestone.TEAM);
    }

    /** Reaching a location with the dog is not enough: its owner must follow to the find. */
    static void guided(ServerPlayer owner,LyaEntity dog,BlockPos discovery){
        if(!owned(owner,dog)||dog.level()!=owner.level()||dog.distanceToSqr(Vec3.atCenterOf(discovery))>16||has(owner,Milestone.GUIDE))return;
        if(owner.distanceToSqr(Vec3.atCenterOf(discovery))<=36){record(owner,Milestone.GUIDE);return;}
        CompoundTag data=LyaState.data(owner);
        data.putLong(GUIDE_POS,discovery.asLong());
        data.putString(GUIDE_DIM,dog.level().dimension().location().toString());
        data.putLong(GUIDE_UNTIL,LyaState.now(owner)+1200);
    }
    static void tick(ServerPlayer owner){
        if(owner.isSpectator()||LyaState.status(owner)==LyaState.NONE)return;
        // Pre-2.2.0 companions already prove the acquisition milestones.
        adopted(owner);
        progression(owner);
        CompoundTag data=LyaState.data(owner);
        // Existing XP cooldowns prove successful feeding and defense, not speculative history.
        if(data.contains("XpCooldown_Feed"))record(owner,Milestone.FEED);
        if(data.contains("XpCooldown_Defense"))record(owner,Milestone.DEFEND);
        if(data.contains(GUIDE_POS)){
            boolean expired=LyaState.now(owner)>data.getLong(GUIDE_UNTIL);
            boolean reached=owner.level().dimension().location().toString().equals(data.getString(GUIDE_DIM))
                &&owner.distanceToSqr(Vec3.atCenterOf(BlockPos.of(data.getLong(GUIDE_POS))))<=36;
            if(!expired&&reached)record(owner,Milestone.GUIDE);
            if(expired||reached||has(owner,Milestone.GUIDE)){
                data.remove(GUIDE_POS);data.remove(GUIDE_DIM);data.remove(GUIDE_UNTIL);
            }
        }
        // Keep earned evidence in player data as well as native advancement progress.
        // This recovers a known milestone if the data pack had been temporarily absent.
        for(Milestone m:Milestone.values())if(has(owner,m))grant(owner,m);
    }
}
