package cz.lyacompanion;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;

public final class LyaEntity extends Wolf {
    private static final net.minecraft.network.syncher.EntityDataAccessor<ItemStack> MOUTH=net.minecraft.network.syncher.SynchedEntityData.defineId(LyaEntity.class,net.minecraft.network.syncher.EntityDataSerializers.ITEM_STACK);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> BAG=net.minecraft.network.syncher.SynchedEntityData.defineId(LyaEntity.class,net.minecraft.network.syncher.EntityDataSerializers.INT);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> AGE_STAGE=net.minecraft.network.syncher.SynchedEntityData.defineId(LyaEntity.class,net.minecraft.network.syncher.EntityDataSerializers.INT);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> STANCE=net.minecraft.network.syncher.SynchedEntityData.defineId(LyaEntity.class,net.minecraft.network.syncher.EntityDataSerializers.INT);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> FOOD_LEVEL=net.minecraft.network.syncher.SynchedEntityData.defineId(LyaEntity.class,net.minecraft.network.syncher.EntityDataSerializers.INT);
    public static final int IDLE_NONE=0, IDLE_REST=1, IDLE_SNIFF=2, IDLE_STRETCH=3, IDLE_TILT=4;
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> SEARCH_RANK=net.minecraft.network.syncher.SynchedEntityData.defineId(LyaEntity.class,net.minecraft.network.syncher.EntityDataSerializers.INT);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> ORDER=net.minecraft.network.syncher.SynchedEntityData.defineId(LyaEntity.class,net.minecraft.network.syncher.EntityDataSerializers.INT);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> HAPPY=net.minecraft.network.syncher.SynchedEntityData.defineId(LyaEntity.class,net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> IDLE_POSE=net.minecraft.network.syncher.SynchedEntityData.defineId(LyaEntity.class,net.minecraft.network.syncher.EntityDataSerializers.INT);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> PRESTIGE=net.minecraft.network.syncher.SynchedEntityData.defineId(LyaEntity.class,net.minecraft.network.syncher.EntityDataSerializers.INT);
    private final int[] skillRanks=new int[LyaSkill.values().length];
    private int masteryMask;
    private Vec3 previousWalkPosition;
    private java.util.UUID walkOwner;
    private final java.util.LinkedHashMap<java.util.UUID,Long> recentHits=new java.util.LinkedHashMap<>();
    private boolean manualGuide;
    private static final java.util.UUID HIT_BONUS=java.util.UUID.fromString("93ecc877-5815-4ffc-b7ca-a7131c3ba738");
    private final LyaIdleTracker idleTracker=new LyaIdleTracker();
    private ServerPlayer idleOwner;
    private LyaIdleGoal idleGoal;
    private LyaOrders orders;
    private int happyTicks;
    private boolean wasAway=true;
    private BlockPos lightPosition;
    private LyaTracking.Hit trackingHit;
    private GuideGoal guideGoal;
    private BlockPos destination;
    private int guideTicks;
    public LyaEntity(EntityType<? extends Wolf> type, Level level) { super(type,level); }

    @Override protected void defineSynchedData(){
        super.defineSynchedData();
        entityData.define(MOUTH,ItemStack.EMPTY);entityData.define(BAG,0);entityData.define(AGE_STAGE,LyaAge.ADULT.ordinal());entityData.define(STANCE,LyaGear.NORMAL);entityData.define(FOOD_LEVEL,LyaProgress.MAX_FOOD);entityData.define(IDLE_POSE,IDLE_NONE);entityData.define(PRESTIGE,0);entityData.define(ORDER,0);entityData.define(HAPPY,false);entityData.define(SEARCH_RANK,0);
    }
    public ItemStack mouthItem(){return entityData.get(MOUTH);}
    public boolean hasSaddlebag(){return bagCapacity()>0;}
    public int bagCapacity(){return entityData.get(BAG);}
    public LyaAge ageStage(){return LyaAge.fromId(entityData.get(AGE_STAGE));}
    @Override public EntityDimensions getDimensions(Pose pose){
        return super.getDimensions(pose).scale(ageStage().scale);
    }
    @Override public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> key){
        super.onSyncedDataUpdated(key);
        if(AGE_STAGE.equals(key))refreshDimensions();
    }
    @Override public void addAdditionalSaveData(CompoundTag tag){
        super.addAdditionalSaveData(tag);tag.putInt("LyaGrowthStage",ageStage().ordinal());
        tag.putInt("LyaBagCapacity",bagCapacity());
    }
    @Override public void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);
        entityData.set(AGE_STAGE,tag.contains("LyaGrowthStage")?LyaAge.fromId(tag.getInt("LyaGrowthStage")).ordinal():LyaAge.ADULT.ordinal());
        int capacity=tag.getInt("LyaBagCapacity");entityData.set(BAG,capacity==4||capacity==8||capacity==12?Math.min(capacity,ageStage().maxBag):0);
        // In 1.20.1 TamableAnimal.load invokes Wolf.setTame after LivingEntity restores
        // attributes and HP, resetting them to vanilla wolf defaults. Restore the saved
        // companion attributes and health last so age/skills and injuries survive reload.
        if(!level().isClientSide){
            if(tag.contains("Attributes",9))getAttributes().load(tag.getList("Attributes",10));
            else getAttribute(Attributes.MAX_HEALTH).setBaseValue(ageStage().baseHealth);
            if(tag.contains("Health",99))setHealth(tag.getFloat("Health"));
        }
    }
    public int stance(){return entityData.get(STANCE);}
    public int foodLevel(){return entityData.get(FOOD_LEVEL);}
    void setFoodLevel(int food){entityData.set(FOOD_LEVEL,cz.lyacompanion.LyaCompat.clamp(food,0,LyaProgress.MAX_FOOD));}
    public int hungerWarning(){return LyaWarnings.hunger(foodLevel());}
    public int healthWarning(){return LyaWarnings.health(getHealth(),getMaxHealth());}
    public int prestigeBadge(){return entityData.get(PRESTIGE);}
    int skill(LyaSkill skill){return skillRanks==null?0:skillRanks[skill.ordinal()];}
    boolean mastery(LyaMastery m){return (masteryMask&m.bit())!=0;}
    void applySkills(ServerPlayer owner,boolean healIncrease){
        entityData.set(AGE_STAGE,LyaGrowth.age(owner).ordinal());
        for(LyaSkill s:LyaSkill.values())skillRanks[s.ordinal()]=LyaSkills.rank(owner,s);
        masteryMask=LyaSkills.masterMask(owner);
        entityData.set(SEARCH_RANK,skill(LyaSkill.SEARCH));
        entityData.set(PRESTIGE,(int)Math.min(Integer.MAX_VALUE,LyaSkills.prestige(owner)));
        float previous=getMaxHealth();
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(LyaSkills.maxHealth(owner));
        if(healIncrease&&getMaxHealth()>previous&&isAlive())heal(getMaxHealth()-previous);
        if(getHealth()>getMaxHealth())setHealth(getMaxHealth());
    }
    int searchRadius(){return LyaSkills.radius(skill(LyaSkill.RANGE),mastery(LyaMastery.TRACKER));}
    int searchVertical(){return LyaSkills.vertical(skill(LyaSkill.RANGE),mastery(LyaMastery.TRACKER));}
    int rareChance(){return LyaSkills.rareChance(skill(LyaSkill.RARITY),mastery(LyaMastery.TRACKER));}
    public int idlePose(){return entityData.get(IDLE_POSE);}
    void setIdlePose(int pose){entityData.set(IDLE_POSE,pose);}
    ServerPlayer idleOwner(){return idleOwner;}
    LyaIdleGoal idleGoal(){return idleGoal;}
    LyaOrders orders(){return orders;}
    public LyaOrder currentOrder(){
        LyaOrder order=LyaOrder.fromId(entityData.get(ORDER));
        return order==null?LyaOrder.FOLLOW:order;
    }
    void setOrderDisplay(LyaOrder order){entityData.set(ORDER,order.ordinal());}
    public boolean happyPose(){return entityData.get(HAPPY);}
    public int searchRank(){return entityData.get(SEARCH_RANK);}
    boolean guiding(){return destination!=null;}
    void cancelGuide(){
        // Stop the wrapper even if the previous guide completed during its last tick.
        for(var wrapped:goalSelector.getAvailableGoals())if(wrapped.getGoal() instanceof GuideGoal&&wrapped.isRunning())wrapped.stop();
        manualGuide=false;trackingHit=null;destination=null;
    }
    void wakeForOrder(){wakeIdle();}
    void happyReaction(){
        if(level() instanceof ServerLevel){
            hearts();playSound(SoundEvents.WOLF_AMBIENT,.7f,1.35f);
            happyTicks=35;entityData.set(HAPPY,true);
        }
    }
    private void greet(ServerPlayer owner){
        if(owner==null||owner.level()!=level()||distanceToSqr(owner)>64){wasAway=true;return;}
        if(!wasAway||distanceToSqr(owner)>16||getTarget()!=null||hurtTime>0||isOrderedToSit()||!orders.following())return;
        wasAway=false;
        long now=LyaState.now(owner);
        if(now>=LyaState.data(owner).getLong("NextGreeting")){
            LyaState.data(owner).putLong("NextGreeting",now+2400);happyReaction();
        }
    }

    // LivingEntity.doPush calls the other entity's push(this); override both directions.
    // Keep normal block collision, targeting, interaction, and other mob collisions.
    @Override public void push(Entity other){
        if(!(other instanceof Player)) super.push(other);
    }
    @Override protected void doPush(Entity other){
        if(!(other instanceof Player)) super.doPush(other);
    }
    @Override public boolean canCollideWith(Entity other){
        return !(other instanceof Player) && super.canCollideWith(other);
    }
    @Override public boolean isInvulnerableTo(DamageSource source){
        if(source.getEntity() instanceof Player p && p.getUUID().equals(getOwnerUUID())) return true;
        return super.isInvulnerableTo(source);
    }
    @Override public boolean hurt(DamageSource source,float amount){
        if(!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))
            amount*=1-.05f*skill(LyaSkill.ARMOR);
        boolean hurt=super.hurt(source,amount);
        if(hurt && !level().isClientSide) {wakeIdle();happyTicks=0;entityData.set(HAPPY,false);}
        return hurt;
    }

    private boolean safeToRelax(ServerPlayer owner){
        return owner!=null&&owner.isAlive()&&!owner.isSpectator()&&owner.level()==level()
            &&distanceToSqr(owner)<16 && isAlive()&&!isOrderedToSit()&&!isInWaterOrBubble()
            &&!isInLava()&&!isOnFire()&&!isLeashed()&&!isPassenger()&&getTarget()==null&&destination==null
            &&hurtTime==0&&owner.hurtTime==0&&orders.following();
    }
    boolean canRelax(){return idleTracker.ready()&&safeToRelax(idleOwner);}
    void observeIdle(ServerPlayer owner){
        if(owner==null||!owner.isAlive()||owner.isSpectator()||owner.level()!=level()){
            wakeIdle(); idleOwner=null; return;
        }
        if(idleOwner!=owner){wakeIdle(); idleOwner=owner;}
        // Count the owner's inactivity even if Lya briefly wanders or follows back.
        // Combat, danger, explicit sitting and guidance restart the countdown.
        boolean busy=owner.swinging||owner.isUsingItem()||owner.isPassenger()||owner.isSleeping()||owner.hurtTime>0
            ||hurtTime>0||getTarget()!=null||destination!=null||!orders.following()||isOrderedToSit()||isOnFire()||isInWaterOrBubble()||isInLava();
        boolean quiet=idleTracker.observe(owner.position(),owner.getYRot(),owner.getXRot(),owner.getLastActionTime(),busy);
        if((!quiet||!safeToRelax(owner))&&idlePose()!=IDLE_NONE) interruptIdlePose();
    }
    private void interruptIdlePose(){
        if(idlePose()!=IDLE_NONE){setIdlePose(IDLE_NONE);getNavigation().stop();}
    }
    private void wakeIdle(){
        if(idleTracker!=null) idleTracker.reset();
        interruptIdlePose();
    }
    void applyGear(ItemStack mouth, int bag,int stance){
        if(!ItemStack.matches(mouthItem(),mouth)) entityData.set(MOUTH,mouth.copyWithCount(1));
        entityData.set(BAG,Math.min(bag,ageStage().maxBag));
        if(stance()!=stance){
            entityData.set(STANCE,stance);
            if(stance==LyaGear.PEACEFUL){setTarget(null);getNavigation().stop();stopBeingAngry();}
        }
        double[] bonus={0};
        if(mouth.getItem() instanceof SwordItem) mouth.getAttributeModifiers(EquipmentSlot.MAINHAND).forEach((attribute,modifier)->{
            if(attribute.equals(Attributes.ATTACK_DAMAGE) && modifier.getOperation()==net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION) bonus[0]+=modifier.getAmount();
        });
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(ageStage().baseAttack+skill(LyaSkill.BITE)+Math.max(0,bonus[0]));
    }
    @Override public void setTarget(LivingEntity target){
        if(target!=null && (stance()==LyaGear.PEACEFUL || target==getOwner() || isAlliedTo(target)||orders!=null&&!orders.allowsTarget(target))) return;
        super.setTarget(target);
        if(target!=null&&!level().isClientSide){wakeIdle();happyTicks=0;entityData.set(HAPPY,false);}
    }
    @Override public boolean canAttack(LivingEntity target){
        return stance()!=LyaGear.PEACEFUL && target!=getOwner() && !isAlliedTo(target) && (orders==null||orders.allowsTarget(target)) && super.canAttack(target);
    }
    private static boolean xpTarget(Entity e){return e instanceof Mob;}
    private static boolean defending(ServerPlayer p,Entity target){
        return p!=null&&p.getLastHurtByMob()==target&&p.tickCount-p.getLastHurtByMobTimestamp()<=160;
    }
    @Override public boolean doHurtTarget(Entity target){
        if(stance()==LyaGear.PEACEFUL || target instanceof LivingEntity living&&!canAttack(living)) return false;
        boolean living=target instanceof LivingEntity && target.isAlive();
        ServerPlayer owner=ownerPlayer();
        boolean current=owner!=null&&LyaState.current(owner,this);
        boolean defense=current&&defending(owner,target);
        double bonus=defense?skill(LyaSkill.GUARD):0;
        if(current&&mastery(LyaMastery.TEAMWORK)&&owner.getLastHurtMob()==target
            &&owner.tickCount-owner.getLastHurtMobTimestamp()<=160)bonus+=2;
        boolean crit=skill(LyaSkill.CRITICAL)>0&&random.nextInt(100)<5*skill(LyaSkill.CRITICAL);
        if(crit)bonus+=(getAttributeValue(Attributes.ATTACK_DAMAGE)+bonus)*.5;
        var atk=getAttribute(Attributes.ATTACK_DAMAGE);
        boolean hit;
        if(bonus>0)atk.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(HIT_BONUS,"Lya skill bonus",bonus,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
        try{hit=super.doHurtTarget(target);}finally{if(bonus>0)atk.removeModifier(HIT_BONUS);}
        if(hit&&living&&current&&xpTarget(target)){
            boolean marked=owner.getLastHurtMob()==target&&owner.tickCount-owner.getLastHurtMobTimestamp()<=400;
            LyaAdvancements.combatHit(owner,this,target,!target.isAlive(),defense,marked);
            if(!target.isAlive()){recentHits.remove(target.getUUID());LyaProgress.award(owner,5);}
            else recordRecentHit(target,LyaState.now(owner));
            if(defense)LyaProgress.activity(owner,"Defense",2,60);
            if(crit&&level() instanceof ServerLevel l)l.sendParticles(ParticleTypes.CRIT,target.getX(),target.getY()+.5,target.getZ(),5,.2,.2,.2,.03);
        }
        return hit;
    }
    void recordRecentHit(Entity target,long now){
        recentHits.entrySet().removeIf(entry->now-entry.getValue()>400);
        if(recentHits.size()>=64)recentHits.remove(recentHits.keySet().iterator().next());
        recentHits.put(target.getUUID(),now);
    }
    boolean rewardAssist(ServerPlayer owner,Entity target){
        Long at=recentHits.remove(target.getUUID());
        if(at==null||LyaState.now(owner)-at>400||!LyaState.current(owner,this)||!xpTarget(target))return false;
        LyaProgress.award(owner,2);
        LyaAdvancements.assisted(owner,this,target,defending(owner,target));
        return true;
    }
    BlockPos lightPosition(){return lightPosition;}
    int mouthLight(){
        ItemStack item=mouthItem();
        if(item.isEmpty()) return 0;
        if(item.is(Items.TORCH)||item.is(Items.SOUL_TORCH)) return 15;
        if(item.getItem() instanceof BlockItem block) return Math.min(10,block.getBlock().defaultBlockState().getLightEmission());
        if(item.is(Items.GLOWSTONE_DUST)||item.is(Items.GLOW_BERRIES)||item.is(Items.GLOW_INK_SAC)||item.is(Items.BLAZE_ROD)||item.is(Items.MAGMA_CREAM)) return 7;
        return 0;
    }
    void updateLight(ServerLevel level){
        int light=mouthLight();
        lightPosition=null;
        if(light==0 || !isAlive()) return;
        BlockPos head=BlockPos.containing(getX(),getEyeY(),getZ());
        for(BlockPos pos: new BlockPos[]{head,head.above(),blockPosition()}){
            if(!level.hasChunkAt(pos)) continue;
            BlockState state=level.getBlockState(pos);
            if(!state.isAir() && !state.is(LyaMod.PET_LIGHT.get())) continue;
            lightPosition=pos;
            if(state.isAir() || state.getValue(LyaLightBlock.LIGHT)<light)
                level.setBlock(pos,LyaMod.PET_LIGHT.get().defaultBlockState().setValue(LyaLightBlock.LIGHT,light),net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
            if(!level.getBlockTicks().hasScheduledTick(pos,LyaMod.PET_LIGHT.get())) level.scheduleTick(pos,LyaMod.PET_LIGHT.get(),8);
            return;
        }
    }

    static AttributeSupplier.Builder createLyaAttributes() {
        return Wolf.createAttributes().add(Attributes.MAX_HEALTH,24.0D)
            .add(Attributes.MOVEMENT_SPEED,0.31D).add(Attributes.ATTACK_DAMAGE,5.0D);
    }
    @Override public void setTame(boolean tamed) {
        super.setTame(tamed);
        {
            var max=getAttribute(Attributes.MAX_HEALTH);
            if(max!=null) max.setBaseValue(ageStage().baseHealth);
            var atk=getAttribute(Attributes.ATTACK_DAMAGE);
            if(atk!=null) atk.setBaseValue(ageStage().baseAttack);
            if(getHealth()>getMaxHealth()) setHealth(getMaxHealth());
        }
    }
    @Override protected void registerGoals() {
        super.registerGoals();
        // Normal: owner defense/owner target/self defense, not automatic prey or skeleton hunting.
        this.targetSelector.removeAllGoals(g->g instanceof net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<?>);
        this.targetSelector.addGoal(4,new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<LivingEntity>(
            this,LivingEntity.class,10,true,false,target->stance()==LyaGear.AGGRESSIVE && target instanceof net.minecraft.world.entity.monster.Enemy
                && getOwner()!=null && wantsToAttack(target,getOwner()) && !isOrderedToSit()) {
            @Override public boolean canUse(){return stance()==LyaGear.AGGRESSIVE && super.canUse();}
            @Override public boolean canContinueToUse(){return stance()==LyaGear.AGGRESSIVE && super.canContinueToUse();}
        });
        this.goalSelector.removeAllGoals(g->g instanceof net.minecraft.world.entity.ai.goal.MeleeAttackGoal);
        this.goalSelector.addGoal(5,new LyaMeleeGoal(this));
        guideGoal=new GuideGoal();
        this.goalSelector.addGoal(4,guideGoal);
        this.goalSelector.removeAllGoals(g->g instanceof net.minecraft.world.entity.ai.goal.FollowOwnerGoal||
            g instanceof net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal);
        orders=new LyaOrders(this);
        this.goalSelector.addGoal(6,orders);
        this.goalSelector.addGoal(6,new net.minecraft.world.entity.ai.goal.FollowOwnerGoal(this,1.15D,4.0F,1.5F,false){
            @Override public boolean canUse(){return orders.following()&&super.canUse();}
            @Override public boolean canContinueToUse(){return orders.following()&&super.canContinueToUse();}
        });
        this.goalSelector.addGoal(8,new net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal(this,1.0){
            @Override public boolean canUse(){return orders.following()&&super.canUse();}
            @Override public boolean canContinueToUse(){return orders.following()&&super.canContinueToUse();}
        });
        this.goalSelector.addGoal(6,new LyaBowlGoal(this));
        idleGoal=new LyaIdleGoal(this);
        this.goalSelector.addGoal(7,idleGoal);
    }
    ServerPlayer ownerPlayer() {
        if(level() instanceof ServerLevel l && getOwnerUUID()!=null) return l.getServer().getPlayerList().getPlayer(getOwnerUUID());
        return null;
    }
    @Override public boolean canMate(Animal other) { return false; }
    @Override public boolean isFood(ItemStack stack) { return false; } // Feeding below; no breeding.
    @Override public void tick() {
        ServerPlayer owner=ownerPlayer();
        if(owner!=null && isAlive() && !LyaState.current(owner,this)) {
            discard(); return;
        }
        if(owner!=null && isAlive() && tickCount%20==0) LyaGear.sync(owner);
        if(!level().isClientSide){
            orders.serverTick(owner);observeIdle(owner);observeWalk(owner);
            if(happyTicks>0&&--happyTicks==0)entityData.set(HAPPY,false);
            if(tickCount%20==0)greet(owner);
        }
        if(level() instanceof ServerLevel l && tickCount%2==0) updateLight(l);
        super.tick();
        if(owner==null || !isAlive() || tickCount%20!=0) return;
        LyaState.update(owner,this);
        if(!isOrderedToSit() && LyaState.current(owner,this)) LyaProgress.activeSecond(owner);
        long now=LyaState.now(owner);
        CompoundTag d=LyaState.data(owner);
        int regen=skill(LyaSkill.REGEN);
        if(regen>0&&foodLevel()>=10&&getHealth()<getMaxHealth()&&getTarget()==null&&hurtTime==0&&now>=d.getLong("NextSelfRegen")){
            heal(1);d.putLong("NextSelfRegen",now+20L*LyaSkills.regenSeconds(regen));LyaState.update(owner,this);
        }
        if(owner.level()!=level() || distanceToSqr(owner)>16*16 || isOrderedToSit()) return;
        applySupport(owner,now);
        if(masteryMask==15&&now>=d.getLong("NextPrestigeSpark")&&level() instanceof ServerLevel l){
            d.putLong("NextPrestigeSpark",now+20L*12);
            l.sendParticles(prestigeBadge()>=10?ParticleTypes.END_ROD:ParticleTypes.ENCHANT,getX(),getY()+.8,getZ(),3,.25,.25,.25,.01);
        }
        if(orders.following()&&now>=d.getLong("NextFind") && getTarget()==null && destination==null) {
            int rank=skill(LyaSkill.TREASURE),min=LyaSkills.findMin(rank),max=LyaSkills.findMax(rank);
            d.putLong("NextFind", now+20L*(min+random.nextInt(max-min+1)));
            if (random.nextInt(4)==0 && beginSearch(owner)) return;
            bringTreasure(owner);
        }
    }
    private void observeWalk(ServerPlayer owner){
        if(owner==null||owner.level()!=level()||distanceToSqr(owner)>256||!orders.following()||isOrderedToSit()||owner.isPassenger()
            ||owner.isSpectator()||owner.getAbilities().flying||!owner.isAlive()){
            previousWalkPosition=null;walkOwner=null;return;
        }
        Vec3 pos=owner.position();
        if(owner.getUUID().equals(walkOwner)&&previousWalkPosition!=null){
            double dx=pos.x-previousWalkPosition.x,dz=pos.z-previousWalkPosition.z;
            if(Math.abs(pos.y-previousWalkPosition.y)<2)LyaProgress.walking(owner,Math.sqrt(dx*dx+dz*dz));
        }
        previousWalkPosition=pos;walkOwner=owner.getUUID();
    }
    void applySupport(ServerPlayer owner,long now){
        CompoundTag d=LyaState.data(owner);
        if(now>=d.getLong("NextSkillBuff")){
            applyBuff(owner,LyaSkill.SPEED,MobEffects.MOVEMENT_SPEED,now);
            applyBuff(owner,LyaSkill.LUCK,MobEffects.LUCK,now);
            applyBuff(owner,LyaSkill.RESIST,MobEffects.DAMAGE_RESISTANCE,now);
            d.putLong("NextSkillBuff",now+400);
        }
        int healing=skill(LyaSkill.HEAL);
        if(healing>0&&owner.getHealth()<owner.getMaxHealth()&&now>=d.getLong("NextSkillHeal")){
            float before=owner.getHealth();owner.heal(1+healing);
            d.putLong("NextSkillHeal",now+20L*LyaSkills.healSeconds(healing));
            if(owner.getHealth()>before){LyaProgress.activity(owner,"Heal",1,60);hearts();}
        }
        if(mastery(LyaMastery.ANGEL)&&owner.getHealth()>0&&owner.getHealth()<=owner.getMaxHealth()*.25f&&now>=d.getLong("NextAngel")){
            d.putLong("NextAngel",now+20L*300);
            owner.heal(4);owner.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,200,1,true,false,true));
            d.putLong("LyaProtectionUntil",now+200);
            LyaProgress.activity(owner,"Heal",2,60);hearts();LyaState.message(owner,"guardian_angel");
        }
    }
    private void applyBuff(ServerPlayer owner,LyaSkill s,net.minecraft.world.effect.MobEffect effect,long now){
        int rank=skill(s);if(rank==0)return;
        int duration=LyaSkills.effectSeconds(s,rank)*20;
        if(owner.addEffect(new MobEffectInstance(effect,duration,rank==3?1:0,true,false,true))&&s==LyaSkill.RESIST)
            LyaState.data(owner).putLong("LyaProtectionUntil",now+duration);
    }
    @Override public void die(DamageSource source) {
        ServerPlayer owner=ownerPlayer();
        if(owner!=null&&LyaSkills.secondChance(owner,this,source))return;
        super.die(source);
        if(!isDeadOrDying())return;
        if(owner!=null)LyaState.died(owner,this);
        else if(level() instanceof ServerLevel l && getOwnerUUID()!=null)
            LyaOfflineDeaths.get(l.getServer()).record(getOwnerUUID(),getUUID(),l.getServer().overworld().getGameTime());
    }
    private void hearts() {
        if(level() instanceof ServerLevel l) l.sendParticles(ParticleTypes.HEART,getX(),getY()+0.9,getZ(),5,.3,.28,.3,.01);
    }
    @Override public InteractionResult mobInteract(Player player,InteractionHand hand) {
        if(!player.getUUID().equals(getOwnerUUID())) return InteractionResult.PASS;
        ItemStack stack=player.getItemInHand(hand);
        if(!level().isClientSide) wakeIdle();
        if(LyaCompat.wolfFood(stack)) {
            if(player instanceof ServerPlayer p) {
                if(getHealth()<getMaxHealth() || LyaProgress.food(p)<LyaProgress.MAX_FOOD) {
                    heal(5.0F);
                    LyaProgress.feed(p);
                    if(LyaState.current(p,this)){LyaProgress.activity(p,"Feed",1,120);LyaAdvancements.record(p,this,LyaAdvancements.Milestone.FEED);LyaGrowth.care(p,this);}
                    if(!player.getAbilities().instabuild) stack.shrink(1);
                    hearts(); playSound(SoundEvents.WOLF_AMBIENT,0.7F,1.3F);
                    LyaState.update(p,this);
                    LyaState.message(p,"fed");
                } else LyaState.message(p,"full");
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if(stack.isEmpty()) {
            if(player instanceof ServerPlayer p) {
                if(player.isShiftKeyDown()) {
                    orders.command(p,isOrderedToSit()?LyaOrder.FOLLOW:LyaOrder.STAY);
                } else {
                    happyReaction();
                    LyaGrowth.care(p,this);
                    LyaState.message(p,"petted");
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    private void bringTreasure(ServerPlayer owner) {
        ItemStack found;
        if(random.nextInt(100)<rareChance()){
            found=new ItemStack(random.nextInt(10)<7?Items.EMERALD:Items.DIAMOND);
        }else{
            int roll=random.nextInt(90);
            if(roll<34) found=new ItemStack(Items.COOKED_CHICKEN,1+random.nextInt(3));
            else if(roll<51) found=new ItemStack(Items.IRON_NUGGET,2+random.nextInt(5));
            else if(roll<66) found=new ItemStack(Items.COAL,1+random.nextInt(3));
            else if(roll<79) found=new ItemStack(Items.GOLD_NUGGET,1+random.nextInt(4));
            else found=new ItemStack(Items.BONE,1+random.nextInt(2));
        }
        deliverTreasure(owner,found);
    }
    void deliverTreasure(ServerPlayer owner,ItemStack found){
        if(!LyaState.current(owner,this)||found.isEmpty())return;
        // Record the actual found item before the inventory operation can empty the stack.
        LyaAdvancements.treasure(owner,this,found);
        ComponentName.give(owner,found);
        LyaProgress.award(owner,2);
        hearts(); playSound(SoundEvents.WOLF_AMBIENT,0.8F,1.4F);
    }
    private static class ComponentName {
        static void give(ServerPlayer p,ItemStack stack) {
            var name=stack.getHoverName().copy();
            int count=stack.getCount();
            p.getInventory().add(stack);
            if(!stack.isEmpty()) p.drop(stack,false);
            LyaState.message(p,"treasure",count,name);
        }
    }

    void requestSearch(ServerPlayer owner){requestSearch(owner,LyaTrackTarget.LEGACY,null);}
    void requestSearch(ServerPlayer owner,LyaTrackTarget target,Item sample) {
        if(!LyaState.current(owner,this))return;
        wakeIdle();
        long now=LyaState.now(owner);
        CompoundTag d=LyaState.data(owner);
        if(isOrderedToSit()||getTarget()!=null||!orders.following()||destination!=null){LyaState.message(owner,"search_busy");return;}
        if(!target.unlocked(LyaSkills.rank(owner,LyaSkill.SEARCH))){LyaState.message(owner,"track_locked",target.rank);return;}
        if(target==LyaTrackTarget.SAMPLE&&sample==null){LyaState.message(owner,"track_sample");return;}
        if(now<d.getLong("NextSearch")){
            LyaState.message(owner,"search_cooldown",(d.getLong("NextSearch")-now+19)/20);return;
        }
        d.putLong("NextSearch",now+20L*LyaSkills.searchSeconds(skill(LyaSkill.SEARCH)));
        if(beginSearch(owner,target,sample))manualGuide=true;else LyaState.message(owner,"no_place");
    }
    private boolean beginSearch(ServerPlayer owner){return beginSearch(owner,LyaTrackTarget.LEGACY,null);}
    boolean beginSearch(ServerPlayer owner,LyaTrackTarget target,Item sample){
        if(!(level() instanceof ServerLevel)||destination!=null||isOrderedToSit()||!LyaState.current(owner,this)
            ||owner.level()!=level()||getTarget()!=null)return false;
        var hit=LyaTracking.find(this,owner,target,sample,LyaSkills.rank(owner,LyaSkill.SEARCH));
        if(hit==null)return false;
        cancelGuide();wakeIdle();manualGuide=false;trackingHit=hit;destination=hit.goal();
        guideTicks=20*(40+2*(searchRadius()-12));setOrderDisplay(LyaOrder.SEARCH);
        LyaState.message(owner,"guide");
        playSound(SoundEvents.WOLF_AMBIENT,.9f,1.25f);
        return true;
    }
    LyaTracking.Hit trackingHit(){return trackingHit;}
    GuideGoal guideGoal(){return guideGoal;}

    final class GuideGoal extends Goal {
        private Vec3 trail;
        private boolean barked;
        private int retry;
        GuideGoal(){setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
        @Override public boolean canUse(){return destination!=null&&trackingHit!=null&&!isOrderedToSit()&&getTarget()==null&&orders.following();}
        @Override public boolean canContinueToUse(){
            ServerPlayer p=ownerPlayer();
            return canUse()&&guideTicks>0&&p!=null&&p.isAlive()&&p.level()==level()&&distanceToSqr(p)<24*24;
        }
        @Override public boolean requiresUpdateEveryTick(){return true;}
        @Override public void start(){retry=0;trail=position();barked=false;}
        @Override public void tick(){tickFor(ownerPlayer());}
        void tickFor(ServerPlayer p){
            if(trackingHit==null||destination==null)return;
            if(p==null||!(level() instanceof ServerLevel l)||p.level()!=level()||!LyaState.current(p,LyaEntity.this))return;
            guideTicks--;
            var hit=trackingHit;
            if(!hit.valid(l,p,LyaSkills.rank(p,LyaSkill.SEARCH))){
                LyaState.message(p,"track_lost");stop();return;
            }
            if(hit.moving())destination=hit.at();
            Vec3 at=hit.entity()==null?Vec3.atCenterOf(hit.block()):hit.entity().position();
            if(tickCount%8==0&&position().distanceToSqr(trail)>.20){
                // Small ochre dust puffs mark only Lya's actual route, visible to her owner.
                l.sendParticles(p,new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.78f,.60f,.30f),.65f),
                    false,trail.x,trail.y+.12,trail.z,2,.10,.03,.10,.005);
                trail=position();
            }
            boolean reached=hit.moving()?distanceToSqr(at)<=4:distanceToSqr(Vec3.atBottomCenterOf(destination))<1.6;
            if(reached){
                getNavigation().stop();getLookControl().setLookAt(at.x,at.y+.3,at.z);
                if(!barked){
                    barked=true;playSound(SoundEvents.WOLF_AMBIENT,1f,1.35f);
                    LyaState.message(p,"track_wait",hit.name(l));
                }
                if(p.distanceToSqr(at)>36)return; // Wait for the player, not simply the dog.
                l.sendParticles(p,ParticleTypes.HAPPY_VILLAGER,false,at.x,at.y+.7,at.z,7,.25,.25,.25,.02);
                LyaState.message(p,"track_found",hit.name(l),hit.at().getX(),hit.at().getY(),hit.at().getZ());
                LyaAdvancements.guided(p,LyaEntity.this,hit.at());
                if(LyaGuideRewards.claim(p,hit.rewardKey(l),LyaState.now(p))){
                    if(!(hit.entity() instanceof net.minecraft.world.entity.item.ItemEntity))LyaProgress.award(p,3);
                    if(manualGuide)LyaProgress.activity(p,"Command",1,120);
                }
                stop();return;
            }
            if(distanceToSqr(p)>12*12){getNavigation().stop();retry=0;return;}
            if(retry--<=0){
                retry=15;
                if(!l.hasChunkAt(destination)){LyaState.message(p,"track_lost");stop();return;}
                Path path=getNavigation().createPath(destination,hit.moving()?1:0);
                if(path==null||!path.canReach()){
                    LyaState.message(p,"track_lost");stop();return;
                }
                getNavigation().moveTo(path,1.15D);
            }
        }
        @Override public void stop(){
            getNavigation().stop();manualGuide=false;trackingHit=null;destination=null;
            if(orders.following())setOrderDisplay(isOrderedToSit()?LyaOrder.STAY:LyaOrder.FOLLOW);
        }
    }
}
