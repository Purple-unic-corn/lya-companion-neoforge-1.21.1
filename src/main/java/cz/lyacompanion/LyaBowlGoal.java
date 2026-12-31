package cz.lyacompanion;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** Food and water are finite and usable only near this dog's registered home. */
final class LyaBowlGoal extends Goal {
    private static final long COOLDOWN=100; // one portion per five seconds at most
    private final LyaEntity dog;
    private BlockPos target;
    private PetBowlBlock.Content kind;
    private Path path;
    private int remaining, retry;
    LyaBowlGoal(LyaEntity dog){this.dog=dog;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
    static boolean needs(LyaEntity dog,ServerPlayer p,PetBowlBlock.Content kind){
        return switch(kind){
            case FOOD -> LyaProgress.food(p)<LyaProgress.MAX_FOOD||dog.getHealth()<dog.getMaxHealth();
            case WATER -> dog.getHealth()<dog.getMaxHealth();
            case EMPTY -> false;
        };
    }
    private static boolean eligible(LyaEntity dog,ServerPlayer p,ServerLevel l,BlockPos pos,PetBowlBlock.Content kind){
        if(p==null||!p.isAlive()||p.isSpectator()||dog.level()!=l||p.level()!=l||!LyaState.current(p,dog)
            ||!dog.isAlive()||dog.isOrderedToSit()||dog.getTarget()!=null||dog.hurtTime>0||p.hurtTime>0
            ||dog.distanceToSqr(p)>16||LyaState.now(p)<LyaState.data(p).getLong("NextBowlUse"))return false;
        BlockPos bed=LyaState.homeIn(p,l);
        return bed!=null&&LyaHome.inBowlRadius(bed,pos)&&PetBowlBlock.has(l,pos,kind)&&needs(dog,p,kind);
    }
    static boolean drinkOrEat(LyaEntity dog,ServerPlayer p,ServerLevel l,BlockPos pos,PetBowlBlock.Content kind){
        if(!eligible(dog,p,l,pos,kind)||dog.distanceToSqr(Vec3.atCenterOf(pos))>2.25)return false;
        if(!PetBowlBlock.consume(l,pos,kind))return false;
        if(kind==PetBowlBlock.Content.FOOD){
            dog.heal(5);LyaProgress.feed(p);LyaProgress.activity(p,"Feed",1,120);
        }else dog.heal(2);
        LyaAdvancements.record(p,dog,kind==PetBowlBlock.Content.FOOD?LyaAdvancements.Milestone.FEED:LyaAdvancements.Milestone.DRINK);
        LyaGrowth.care(p,dog);
        LyaState.update(p,dog);
        LyaState.data(p).putLong("NextBowlUse",LyaState.now(p)+COOLDOWN);
        l.playSound(null,pos,kind==PetBowlBlock.Content.FOOD?SoundEvents.GENERIC_EAT:SoundEvents.GENERIC_DRINK,SoundSource.NEUTRAL,.65F,1F);
        return true;
    }
    @Override public boolean canUse(){
        if(retry>0){retry--;return false;}
        retry=20;target=null;path=null;kind=null;
        if(!dog.canRelax()||!(dog.level() instanceof ServerLevel l))return false;
        ServerPlayer p=dog.idleOwner();
        if(p==null||LyaState.now(p)<LyaState.data(p).getLong("NextBowlUse"))return false;
        BlockPos bed=LyaState.homeIn(p,l);
        if(bed==null||dog.distanceToSqr(Vec3.atCenterOf(bed))>64)return false;
        var candidates=new ArrayList<BlockPos>();
        for(BlockPos b:BlockPos.betweenClosed(bed.offset(-2,-2,-2),bed.offset(2,2,2))){
            if(!LyaHome.inBowlRadius(bed,b)||!l.hasChunkAt(b))continue;
            var content=PetBowlBlock.content(l.getBlockState(b));
            if(content!=PetBowlBlock.Content.EMPTY&&eligible(dog,p,l,b,content))candidates.add(b.immutable());
        }
        // Treat hunger first; otherwise prefer water so valuable food is not wasted.
        boolean hungry=LyaProgress.food(p)<LyaProgress.MAX_FOOD;
        candidates.sort(Comparator.comparingInt((BlockPos b)->PetBowlBlock.content(l.getBlockState(b))==(hungry?PetBowlBlock.Content.FOOD:PetBowlBlock.Content.WATER)?0:1)
            .thenComparingDouble(b->dog.distanceToSqr(Vec3.atCenterOf(b))));
        for(BlockPos b:candidates){
            boolean near=dog.distanceToSqr(Vec3.atCenterOf(b))<=2.25;
            Path route=near?null:dog.getNavigation().createPath(b,1);
            if(near||route!=null&&route.canReach()){
                target=b;kind=PetBowlBlock.content(l.getBlockState(b));path=route;return true;
            }
        }
        return false;
    }
    @Override public boolean canContinueToUse(){
        return target!=null&&remaining>0&&dog.canRelax()&&dog.level() instanceof ServerLevel l&&eligible(dog,dog.idleOwner(),l,target,kind);
    }
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void start(){remaining=100;if(path!=null)dog.getNavigation().moveTo(path,.85);}
    @Override public void tick(){
        if(!canContinueToUse())return;
        remaining--;
        if(dog.distanceToSqr(Vec3.atCenterOf(target))<=2.25){
            dog.getNavigation().stop();
            dog.getLookControl().setLookAt(target.getX()+.5,target.getY()+.2,target.getZ()+.5);
            if(drinkOrEat(dog,dog.idleOwner(),(ServerLevel)dog.level(),target,kind))remaining=0;
        }
    }
    @Override public void stop(){dog.getNavigation().stop();target=null;path=null;kind=null;remaining=0;}
}
