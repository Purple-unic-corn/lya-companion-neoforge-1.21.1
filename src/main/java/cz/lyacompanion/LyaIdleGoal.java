package cz.lyacompanion;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** Low-priority, interruptible relaxation near a stationary owner. */
final class LyaIdleGoal extends Goal {
    private final LyaEntity dog;
    private int remaining, retryPath;
    LyaIdleGoal(LyaEntity dog){
        this.dog=dog;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }
    @Override public boolean canUse(){return dog.canRelax()&&dog.onGround();}
    @Override public boolean canContinueToUse(){return dog.idlePose()!=LyaEntity.IDLE_NONE && dog.canRelax() && (dog.idlePose()!=LyaEntity.IDLE_REST||dog.onGround());}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void start(){rest();}
    private void rest(){
        dog.getNavigation().stop();
        dog.setIdlePose(LyaEntity.IDLE_REST);
        LyaAdvancements.record(dog.idleOwner(),dog,LyaAdvancements.Milestone.REST);
        remaining=120+dog.getRandom().nextInt(121);
    }
    private void sniff(){
        dog.setIdlePose(LyaEntity.IDLE_SNIFF);
        remaining=100+dog.getRandom().nextInt(81);
        retryPath=0;
    }
    @Override public void tick(){
        if(!canContinueToUse()) return;
        if(--remaining<=0){
            switch(dog.idlePose()){
                case LyaEntity.IDLE_REST -> {dog.setIdlePose(LyaEntity.IDLE_STRETCH);remaining=40;}
                case LyaEntity.IDLE_STRETCH -> sniff();
                case LyaEntity.IDLE_SNIFF -> {dog.getNavigation().stop();dog.setIdlePose(LyaEntity.IDLE_TILT);remaining=45;}
                default -> rest();
            }
        }
        if(dog.idlePose()!=LyaEntity.IDLE_SNIFF) return;
        if(--retryPath>0) return;
        retryPath=35;
        if(!dog.getNavigation().isDone()) return;
        ServerPlayer owner=dog.idleOwner();
        if(owner==null) return;
        Vec3 next=LandRandomPos.getPos(dog,3,1,pos->{
            if(owner.distanceToSqr(Vec3.atBottomCenterOf(pos))>9 || !dog.level().hasChunkAt(pos))
                return Double.NEGATIVE_INFINITY;
            return dog.getWalkTargetValue(pos);
        });
        if(next!=null){
            Path path=dog.getNavigation().createPath(BlockPos.containing(next),0);
            if(path!=null&&path.canReach()) dog.getNavigation().moveTo(path,.65);
        }
    }
    @Override public void stop(){
        dog.getNavigation().stop();
        dog.setIdlePose(LyaEntity.IDLE_NONE);
    }
}
