package cz.lyacompanion;

import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** Explicit orders are authoritative on the server. Guard/home persist in the existing player record.
 * Fetch is interruptible; its actual item lives in the existing one-item mouth slot, never a second inventory. */
final class LyaOrders extends Goal {
    private static final int RADIUS=8, HOME_RANGE=64;
    private final LyaEntity dog;
    private LyaOrder mode=LyaOrder.FOLLOW;
    private BlockPos anchor;
    private ItemEntity fetch;
    private ItemStack carried=ItemStack.EMPTY;
    private int remaining, retry;
    private boolean restored;

    LyaOrders(LyaEntity dog){this.dog=dog;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
    LyaOrder mode(){return mode;}
    boolean following(){return mode==LyaOrder.FOLLOW;}
    boolean allowsTarget(LivingEntity target){
        return mode!=LyaOrder.GUARD||anchor!=null&&target.distanceToSqr(Vec3.atCenterOf(anchor))<=RADIUS*RADIUS;
    }
    boolean persistent(){return mode==LyaOrder.GUARD||mode==LyaOrder.HOME;}
    static boolean parked(ServerPlayer p){
        int n=LyaState.data(p).getInt("OrderMode");
        return n==LyaOrder.GUARD.ordinal()||n==LyaOrder.HOME.ordinal();
    }
    static void clearPersisted(ServerPlayer p){
        var d=LyaState.data(p);d.remove("OrderMode");d.remove("OrderPos");d.remove("OrderDimension");
    }
    private void save(ServerPlayer p){
        clearPersisted(p);
        if(persistent()&&anchor!=null){
            var d=LyaState.data(p);d.putInt("OrderMode",mode.ordinal());d.putLong("OrderPos",anchor.asLong());
            d.putString("OrderDimension",dog.level().dimension().location().toString());
        }
    }
    void restore(ServerPlayer p){
        if(restored||p==null)return;
        restored=true;
        var d=LyaState.data(p);
        LyaOrder saved=LyaOrder.fromId(d.getInt("OrderMode"));
        if((saved==LyaOrder.GUARD||saved==LyaOrder.HOME)&&d.contains("OrderPos")
            &&d.getString("OrderDimension").equals(dog.level().dimension().location().toString())){
            mode=saved;anchor=BlockPos.of(d.getLong("OrderPos"));remaining=1200;
            dog.setOrderDisplay(saved);
        }else clearPersisted(p);
    }
    void reset(ServerPlayer p,boolean sitting){
        mode=LyaOrder.FOLLOW;anchor=null;fetch=null;carried=ItemStack.EMPTY;remaining=0;retry=0;
        restored=true;clearPersisted(p);
        dog.cancelGuide();dog.wakeForOrder();
        dog.setOrderedToSit(sitting);dog.setInSittingPose(sitting);
        dog.setTarget(null);dog.getNavigation().stop();
        dog.setOrderDisplay(sitting?LyaOrder.STAY:LyaOrder.FOLLOW);
        LyaState.update(p,dog);
    }
    boolean command(ServerPlayer p,LyaOrder order){
        if(!LyaState.current(p,dog)||!dog.isAlive()||dog.level()!=p.level())return false;
        restore(p);
        if(order==LyaOrder.FOLLOW||order==LyaOrder.STAY){
            boolean sitting=order==LyaOrder.STAY;
            boolean changed=mode!=LyaOrder.FOLLOW||dog.isOrderedToSit()!=sitting||dog.guiding();
            reset(p,sitting);
            LyaState.message(p,sitting?"sit":"follow");
            if(changed)LyaProgress.activity(p,"Command",1,120);
            return true;
        }
        if(dog.getTarget()!=null||dog.hurtTime>0||dog.isInLava()||dog.isOnFire()||dog.isInWaterOrBubble()||dog.isLeashed()||dog.isPassenger()){
            LyaState.message(p,"order_busy");return false;
        }
        if(order==LyaOrder.SEARCH)return commandSearch(p,LyaTrackTarget.LEGACY,null);
        BlockPos target=null;
        ItemEntity item=null;
        if(order==LyaOrder.HOME){
            target=LyaState.homeIn(p,p.serverLevel());
            if(target==null||dog.distanceToSqr(Vec3.atCenterOf(target))>HOME_RANGE*HOME_RANGE
                ||!reachable(target,1,2.25)){
                LyaState.message(p,"order_no_home");return false;
            }
        }else if(order==LyaOrder.GUARD){
            target=dog.blockPosition().immutable();
        }else if(order==LyaOrder.FETCH){
            if(!new LyaGear(p).getItem(LyaGear.MOUTH).isEmpty()||p.containerMenu!=p.inventoryMenu){
                LyaState.message(p,"order_mouth_busy");return false;
            }
            item=findFetch(p);
            if(item==null){LyaState.message(p,"order_no_fetch");return false;}
        }
        reset(p,false);
        mode=order;anchor=target;fetch=item;remaining=order==LyaOrder.HOME?1200:400;retry=0;
        save(p);dog.setOrderDisplay(order);
        LyaState.message(p,"order_"+order.key);
        return true;
    }
    boolean commandSearch(ServerPlayer p,LyaTrackTarget target,net.minecraft.world.item.Item sample){
        if(!LyaState.current(p,dog)||!dog.isAlive()||dog.level()!=p.level())return false;
        if(dog.guiding()||dog.getTarget()!=null||dog.hurtTime>0||dog.isInLava()||dog.isOnFire()||
            dog.isInWaterOrBubble()||dog.isLeashed()||dog.isPassenger()){
            LyaState.message(p,"search_busy");return false;
        }
        if(!target.unlocked(LyaSkills.rank(p,LyaSkill.SEARCH))){LyaState.message(p,"track_locked",target.rank);return false;}
        long now=LyaState.now(p), next=LyaState.data(p).getLong("NextSearch");
        if(now<next){LyaState.message(p,"search_cooldown",(next-now+19)/20);return false;}
        if(target==LyaTrackTarget.SAMPLE&&sample==null){LyaState.message(p,"track_sample");return false;}
        reset(p,false);
        dog.requestSearch(p,target,sample);
        return dog.guiding();
    }
    private boolean reachable(BlockPos pos,int accuracy,double near){
        if(!dog.level().hasChunkAt(pos))return false;
        if(dog.distanceToSqr(Vec3.atCenterOf(pos))<=near)return true;
        Path path=dog.getNavigation().createPath(pos,accuracy);
        return path!=null&&path.canReach();
    }
    static boolean ownDrop(ServerPlayer p,ItemEntity item){
        return item.isAlive()&&!item.getItem().isEmpty()&&item.getOwner()!=null&&p.getUUID().equals(item.getOwner().getUUID())
            &&(((cz.lyacompanion.mixin.ItemEntityTargetAccessor)item).lya$getTarget()==null||((cz.lyacompanion.mixin.ItemEntityTargetAccessor)item).lya$getTarget().equals(p.getUUID()))
            &&item.distanceToSqr(p)<=RADIUS*RADIUS;
    }
    private ItemEntity findFetch(ServerPlayer p){
        var items=dog.level().getEntitiesOfClass(ItemEntity.class,p.getBoundingBox().inflate(RADIUS),i->ownDrop(p,i));
        items.sort(Comparator.comparingDouble(dog::distanceToSqr));
        for(var item:items.stream().limit(16).toList()){
            if(reachable(item.blockPosition(),1,2.25))return item;
        }
        return null;
    }
    /** One item is transferred, only while the gear menu is closed. */
    boolean pickUp(ServerPlayer p,ItemEntity item){
        if(!LyaState.current(p,dog)||dog.level()!=p.level()||!ownDrop(p,item)||item.hasPickUpDelay()
            ||dog.distanceToSqr(item)>2.25||p.containerMenu!=p.inventoryMenu)return false;
        LyaGear gear=new LyaGear(p);
        if(!gear.getItem(LyaGear.MOUTH).isEmpty())return false;
        ItemStack single=item.getItem().copyWithCount(1);
        gear.setItem(LyaGear.MOUTH,single);
        // Persistence belongs to the owner gear, including after recall/death.
        carried=single.copy();
        item.getItem().shrink(1);
        if(item.getItem().isEmpty())item.discard();
        return true;
    }
    boolean giveBack(ServerPlayer p){
        if(!LyaState.current(p,dog)||dog.level()!=p.level()||dog.distanceToSqr(p)>4||p.containerMenu!=p.inventoryMenu||carried.isEmpty())return false;
        LyaGear gear=new LyaGear(p);
        ItemStack actual=gear.getItem(LyaGear.MOUTH);
        if(!ItemStack.matches(actual,carried))return false;
        ItemStack one=actual.copy();
        var inventory=p.getInventory();
        // Vanilla Inventory.add silently deletes an overflow stack for creative players.
        // Preflight an actual slot so a real fetched item is never consumed that way.
        if(inventory.getSlotWithRemainingSpace(one)<0&&inventory.getFreeSlot()<0)return false;
        if(!inventory.add(one)||!one.isEmpty())return false;
        gear.setItem(LyaGear.MOUTH,ItemStack.EMPTY);
        carried=ItemStack.EMPTY;
        dog.happyReaction();
        LyaState.message(p,"order_fetched");
        return true;
    }
    private void finish(ServerPlayer p,String message){
        LivingEntity threat=dog.getTarget();
        reset(p,false);
        if(threat!=null&&threat.isAlive()&&dog.canAttack(threat))dog.setTarget(threat);
        if(message!=null)LyaState.message(p,message);
    }
    void serverTick(ServerPlayer p){
        if(p==null)return;
        restore(p);
        if(!LyaState.current(p,dog))return;
        if(mode==LyaOrder.GUARD&&dog.getTarget()!=null&&!allowsTarget(dog.getTarget())){
            dog.setTarget(null);dog.getNavigation().stop();
        }
        if(mode==LyaOrder.FETCH&&(dog.getTarget()!=null||dog.hurtTime>0||dog.isOnFire()||dog.isInWaterOrBubble()
            ||!p.isAlive()||p.isSpectator()||p.level()!=dog.level()||p.distanceToSqr(dog)>24*24))finish(p,"order_interrupted");
        if(mode==LyaOrder.HOME&&!dog.isOrderedToSit()&&dog.getTarget()!=null)finish(p,"order_interrupted");
        if(mode==LyaOrder.FOLLOW)dog.setOrderDisplay(dog.guiding()?LyaOrder.SEARCH:(dog.isOrderedToSit()?LyaOrder.STAY:LyaOrder.FOLLOW));
    }
    @Override public boolean canUse(){
        return mode!=LyaOrder.FOLLOW&&!dog.isOrderedToSit()&&dog.getTarget()==null
            &&dog.isAlive()&&!dog.isLeashed()&&!dog.isPassenger()&&!dog.isInWaterOrBubble()&&!dog.isOnFire();
    }
    @Override public boolean canContinueToUse(){return canUse();}
    @Override public boolean requiresUpdateEveryTick(){return true;}
    @Override public void start(){retry=0;}
    @Override public void tick(){tickFor(dog.ownerPlayer());}
    void tickFor(ServerPlayer p){
        if(p==null||!p.isAlive()||!LyaState.current(p,dog))return;
        if(mode==LyaOrder.GUARD){
            // A guard never follows its owner or deliberately chases outside the eight-block area.
            if(anchor==null||!dog.level().hasChunkAt(anchor))return;
            if(dog.distanceToSqr(Vec3.atCenterOf(anchor))>4&&retry--<=0){
                retry=15;dog.getNavigation().moveTo(anchor.getX()+.5,anchor.getY(),anchor.getZ()+.5,1.05);
            }else if(dog.distanceToSqr(Vec3.atCenterOf(anchor))<=4)dog.getNavigation().stop();
        }else if(mode==LyaOrder.HOME){
            if(--remaining<=0||anchor==null||!anchor.equals(LyaState.homeIn(p,(ServerLevel)dog.level()))){
                finish(p,"order_no_home");return;
            }
            if(dog.distanceToSqr(Vec3.atCenterOf(anchor))<=2.25){
                dog.getNavigation().stop();dog.setOrderedToSit(true);dog.setInSittingPose(true);
                LyaState.update(p,dog);LyaState.message(p,"order_arrived_home");return;
            }
            if(retry--<=0){retry=20;Path path=dog.getNavigation().createPath(anchor,1);
                if(path==null||!path.canReach()){finish(p,"order_no_home");return;}
                dog.getNavigation().moveTo(path,1.10);}
        }else if(mode==LyaOrder.FETCH){
            if(--remaining<=0){finish(p,"order_interrupted");return;}
            if(!carried.isEmpty()){
                if(p.containerMenu!=p.inventoryMenu){finish(p,"order_interrupted");return;}
                if(dog.distanceToSqr(p)<=4){
                    if(giveBack(p))finish(p,null);else finish(p,"order_mouth_kept");
                    return;
                }
                if(retry--<=0){retry=10;dog.getNavigation().moveTo(p,1.2);}
            }else{
                if(fetch==null||!ownDrop(p,fetch)){finish(p,"order_no_fetch");return;}
                if(dog.distanceToSqr(fetch)<=2.25){
                    dog.getNavigation().stop();
                    if(pickUp(p,fetch)){fetch=null;retry=0;}
                }else if(retry--<=0){retry=10;dog.getNavigation().moveTo(fetch,1.2);}
            }
        }
    }
    @Override public void stop(){dog.getNavigation().stop();}
}
