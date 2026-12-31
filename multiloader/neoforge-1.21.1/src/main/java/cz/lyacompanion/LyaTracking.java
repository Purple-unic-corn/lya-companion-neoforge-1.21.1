package cz.lyacompanion;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.PriorityQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Bounded, loaded-area search. No excavation, item grabbing, container reads or forced chunk loading. */
final class LyaTracking {
    private static final int CANDIDATES=32;
    record Hit(LyaTrackTarget type,Item sample,BlockPos block,Entity entity,BlockPos goal,BlockPos origin,int radius,int vertical){
        BlockPos at(){return entity==null?block:entity.blockPosition();}
        boolean moving(){return entity!=null;}
        boolean valid(ServerLevel level,ServerPlayer owner,int rank){
            BlockPos pos=at();
            if(!inRange(origin,pos,radius,vertical)||!level.hasChunkAt(pos))return false;
            return entity==null?type.matchesBlock(level.getBlockState(block),rank):
                entity.level()==level&&type.matchesEntity(entity,owner.getUUID(),rank,sample);
        }
        Component name(ServerLevel level){
            return entity instanceof ItemEntity item?item.getItem().getHoverName():
                entity!=null?entity.getDisplayName():level.getBlockState(block).getBlock().getName();
        }
        String rewardKey(ServerLevel level){return level.dimension().location()+":"+(entity==null?block.asLong():entity.getUUID());}
    }
    private record Candidate(BlockPos pos,Entity entity,double distance){}
    static boolean inRange(BlockPos origin,BlockPos pos,int horizontal,int vertical){
        long dx=(long)origin.getX()-pos.getX(),dz=(long)origin.getZ()-pos.getZ();
        return Math.abs(origin.getY()-pos.getY())<=vertical&&dx*dx+dz*dz<=horizontal*horizontal;
    }
    private static void offer(PriorityQueue<Candidate> queue,Candidate c){
        if(queue.size()<CANDIDATES)queue.add(c);
        else if(c.distance()<queue.peek().distance()){queue.poll();queue.add(c);}
    }
    static Hit find(LyaEntity dog,ServerPlayer owner,LyaTrackTarget type,Item sample,int rank){
        if(!(dog.level() instanceof ServerLevel level)||!type.unlocked(rank)||type==LyaTrackTarget.SAMPLE&&sample==null)return null;
        BlockPos from=dog.blockPosition();
        int radius=dog.searchRadius(),vertical=dog.searchVertical();
        var nearest=new PriorityQueue<Candidate>(CANDIDATES+1,Comparator.comparingDouble(Candidate::distance).reversed());
        if(type.searchesBlocks()){
            for(BlockPos b:BlockPos.betweenClosed(from.offset(-radius,-vertical,-radius),from.offset(radius,vertical,radius))){
                if(!inRange(from,b,radius,vertical)||!level.hasChunkAt(b)||!type.matchesBlock(level.getBlockState(b),rank))continue;
                // Filter enclosed targets first, so many buried ores do not crowd out reachable ones.
                boolean exposed=false;
                for(Direction dir:Direction.Plane.HORIZONTAL){
                    BlockPos next=b.relative(dir);
                    if(level.hasChunkAt(next)&&level.getBlockState(next).getCollisionShape(level,next).isEmpty()){
                        exposed=true;break;
                    }
                }
                if(exposed)offer(nearest,new Candidate(b.immutable(),null,b.distSqr(from)));
            }
        }
        if(type.searchesEntities()){
            var box=new AABB(from).inflate(radius,vertical,radius);
            for(Entity e:level.getEntities(dog,box,x->type.matchesEntity(x,owner.getUUID(),rank,sample))){
                if(inRange(from,e.blockPosition(),radius,vertical)&&level.hasChunkAt(e.blockPosition()))
                    offer(nearest,new Candidate(e.blockPosition(),e,dog.distanceToSqr(e)));
            }
        }
        var sorted=new ArrayList<>(nearest);
        sorted.sort(Comparator.comparingDouble(Candidate::distance));
        for(var c:sorted){
            if(c.entity()!=null){
                BlockPos goal=c.entity().blockPosition();
                Path path=dog.getNavigation().createPath(goal,1);
                if(dog.distanceToSqr(c.entity())<=4||path!=null&&path.canReach())
                    return new Hit(type,sample,null,c.entity(),goal,from,radius,vertical);
            }else{
                for(Direction dir:Direction.Plane.HORIZONTAL){
                    BlockPos goal=c.pos().relative(dir);
                    if(!level.hasChunkAt(goal)||!level.getBlockState(goal).getCollisionShape(level,goal).isEmpty())continue;
                    Path path=dog.getNavigation().createPath(goal,0);
                    if(dog.distanceToSqr(Vec3.atBottomCenterOf(goal))<1.6||path!=null&&path.canReach())
                        return new Hit(type,sample,c.pos(),null,goal,from,radius,vertical);
                }
            }
        }
        return null;
    }
}
