package cz.lyacompanion;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;

/** Owner-authoritative, permanent growth; no progress from wall time, vanished pets or forged packets. */
final class LyaGrowth {
    static final String STAGE="GrowthStage", CARE="GrowthCare", NEXT_CARE="GrowthNextCare";
    static final long CARE_COOLDOWN=20L*120;
    private LyaGrowth(){}
    static LyaAge age(ServerPlayer p){
        var d=LyaState.data(p);
        if(!d.contains(STAGE)){
            if(LyaState.status(p)==LyaState.NONE)return LyaAge.PUPPY;
            // Existing 2.4.x pets were already adults; preserve their HP/gear and do not invent transitions.
            d.putInt(STAGE,LyaAge.ADULT.ordinal());
        }
        return LyaAge.fromId(d.getInt(STAGE));
    }
    static int careCount(ServerPlayer p){return cz.lyacompanion.LyaCompat.clamp(LyaState.data(p).getInt(CARE),0,8);}
    static int walked(ServerPlayer p){return (int)cz.lyacompanion.LyaCompat.clamp(LyaAdvancements.distance(p),0,1000);}
    static boolean care(ServerPlayer p,LyaEntity dog){
        if(p==null||!p.isAlive()||p.isSpectator()||dog==null||!dog.isAlive()||p.level()!=dog.level()
            ||!p.getUUID().equals(dog.getOwnerUUID())||!LyaState.current(p,dog)||p.distanceToSqr(dog)>64||age(p)==LyaAge.ADULT)return false;
        var d=LyaState.data(p);long now=LyaState.now(p);
        if(now<d.getLong(NEXT_CARE)||careCount(p)>=8)return false;
        d.putInt(CARE,careCount(p)+1);d.putLong(NEXT_CARE,now+CARE_COOLDOWN);
        return true;
    }
    static boolean eligible(ServerPlayer p,LyaAge next){
        return next!=null&&LyaProgress.level(p)>=next.requiredLevel()&&walked(p)>=next.requiredWalk()&&careCount(p)>=next.requiredCare();
    }
    static boolean tryAdvance(ServerPlayer p,LyaEntity dog){
        LyaAge current=age(p),next=current.next();
        if(!eligible(p,next)||dog==null||!LyaState.current(p,dog)||!dog.isAlive()
            ||!p.isAlive()||p.isSpectator()||p.level()!=dog.level()||p.distanceToSqr(dog)>64
            ||dog.getTarget()!=null||dog.hurtTime>0||p.hurtTime>0||dog.isInWaterOrBubble()||dog.isInLava()
            ||dog.isOnFire()||dog.isPassenger()||dog.isLeashed()||dog.guiding()||!dog.orders().following()
            ||!(dog.level() instanceof ServerLevel l))return false;
        var nextBox=dog.getType().getDimensions().scale(next.scale).makeBoundingBox(dog.position());
        if(!l.noCollision(dog,nextBox))return false;
        // New owner stage is synchronized into the same actual entity, not a despawn/respawn.
        LyaState.data(p).putInt(STAGE,next.ordinal());
        LyaGear.sync(p);LyaState.update(p,dog);
        dog.happyReaction();
        l.sendParticles(ParticleTypes.HAPPY_VILLAGER,dog.getX(),dog.getY()+dog.getBbHeight()*.6,dog.getZ(),28,.4,.35,.4,.025);
        LyaState.message(p,"grown",next.label());
        LyaAdvancements.record(p,dog,next==LyaAge.TEEN?LyaAdvancements.Milestone.GROWN_TEEN:LyaAdvancements.Milestone.GROWN_ADULT);
        return true;
    }
}
