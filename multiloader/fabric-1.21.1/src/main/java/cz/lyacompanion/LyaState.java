package cz.lyacompanion;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

final class LyaState {
    static final String PERSISTED = "PlayerPersisted";
    static final int NONE=0, STORED=1, ACTIVE=2, RESTING=3;
    private static final String KEY = "LyaCompanion";
    private LyaState() {}

    static CompoundTag data(ServerPlayer p) {
        CompoundTag root = LyaPlayerData.persistent(p);
        if (!root.contains(PERSISTED)) root.put(PERSISTED, new CompoundTag());
        CompoundTag persistent = root.getCompound(PERSISTED);
        if (!persistent.contains(KEY)) persistent.put(KEY, new CompoundTag());
        return persistent.getCompound(KEY);
    }

    static void copyOnClone(net.minecraft.world.entity.player.Player original,net.minecraft.world.entity.player.Player copy) {
        CompoundTag from=LyaPlayerData.persistent(original).getCompound(PERSISTED);
        if (!from.contains(KEY)) return;
        CompoundTag to=LyaPlayerData.persistent(copy);
        if (!to.contains(PERSISTED)) to.put(PERSISTED,new CompoundTag());
        to.getCompound(PERSISTED).put(KEY,from.getCompound(KEY).copy());
    }

    static long now(ServerPlayer p) { return p.getServer().overworld().getGameTime(); }
    static void message(ServerPlayer p,String key,Object... values) {
        p.displayClientMessage(Component.translatable("message.lyacompanion."+key, values), true);
    }
    static int status(ServerPlayer p) { return data(p).getInt("State"); }

    static void adopt(ServerPlayer p) {
        CompoundTag d=data(p);
        if (d.getInt("State")==NONE) {
            d.putInt("State",STORED);
            d.putInt(LyaGrowth.STAGE,LyaAge.PUPPY.ordinal());
            d.putFloat("Health",LyaAge.PUPPY.baseHealth);
            d.putLong("NextFind",now(p)+20L*180);
        }
    }

    static boolean adoptAtBed(ServerPlayer p,ServerLevel level,BlockPos bed){
        if(status(p)!=NONE)return false;
        Vec3 pos=Vec3.atBottomCenterOf(bed).add(0,.3125,0);
        // Entire 0.75 x 1.15 model must fit above the bed, not just its head block.
        var box=LyaMod.LYA.get().getDimensions().scale(LyaAge.PUPPY.scale).makeBoundingBox(pos);
        if(!level.noCollision(box)||!level.getFluidState(bed.above()).isEmpty())return false;
        CompoundTag before=data(p).copy();
        adopt(p);
        if(spawn(p,level,pos,false,false))return true;
        LyaPlayerData.persistent(p).getCompound(PERSISTED).put(KEY,before);
        return false;
    }

    static BlockPos homeIn(ServerPlayer p,ServerLevel level){
        CompoundTag d=data(p);
        if(!d.contains("BedPos")||!d.getString("BedDimension").equals(level.dimension().location().toString()))return null;
        BlockPos bed=BlockPos.of(d.getLong("BedPos"));
        return level.hasChunkAt(bed)&&level.getBlockState(bed).is(LyaMod.PET_BED.get())&&PetBedOwners.canClaim(level,bed,p.getUUID())?bed:null;
    }

    static boolean current(ServerPlayer p, LyaEntity dog) {
        CompoundTag d=data(p);
        return d.getInt("State")==ACTIVE && d.hasUUID("Entity") && d.getUUID("Entity").equals(dog.getUUID());
    }

    static void update(ServerPlayer p,LyaEntity dog) {
        if (!current(p,dog)) return;
        CompoundTag d=data(p);
        d.putFloat("Health",dog.getHealth());
        dog.setFoodLevel(LyaProgress.food(p));
        d.putBoolean("Sitting",dog.isOrderedToSit());
        d.putString("Dimension",dog.level().dimension().location().toString());
    }

    private static ServerLevel level(MinecraftServer server,String id) {
        ResourceLocation location=ResourceLocation.tryParse(id);
        return location==null?null:server.getLevel(ResourceKey.create(Registries.DIMENSION, location));
    }

    static LyaEntity active(ServerPlayer p) {
        CompoundTag d=data(p);
        if (!d.hasUUID("Entity")) return null;
        ServerLevel level=level(p.getServer(),d.getString("Dimension"));
        if (level != null) {
            Entity e=level.getEntity(d.getUUID("Entity"));
            if (e instanceof LyaEntity dog && dog.isAlive() && p.getUUID().equals(dog.getOwnerUUID()) && current(p,dog)) return dog;
        }
        // The entity may just have transferred to a different dimension.
        for (ServerLevel l:p.getServer().getAllLevels()) {
            Entity e=l.getEntity(d.getUUID("Entity"));
            if (e instanceof LyaEntity dog && dog.isAlive() && p.getUUID().equals(dog.getOwnerUUID()) && current(p,dog)) return dog;
        }
        return null;
    }

    private static Vec3 safeNear(ServerPlayer p) {
        ServerLevel l=p.serverLevel();
        BlockPos b=p.blockPosition();
        for(int dy=0;dy<=1;dy++) for(int r=1;r<=3;r++) {
            for(int x=-r;x<=r;x++) for(int z=-r;z<=r;z++) {
                if(Math.max(Math.abs(x),Math.abs(z))!=r) continue;
                BlockPos at=b.offset(x,dy,z);
                if (l.getBlockState(at).getCollisionShape(l,at).isEmpty()
                    && l.getBlockState(at.above()).getCollisionShape(l,at.above()).isEmpty()
                    && l.getBlockState(at.below()).isFaceSturdy(l,at.below(),net.minecraft.core.Direction.UP)
                    && l.getFluidState(at).isEmpty()) return Vec3.atBottomCenterOf(at);
            }
        }
        return p.position();
    }

    static boolean summon(ServerPlayer p) {
        if(status(p)!=STORED) return false;
        Vec3 pos=safeNear(p);
        if (spawn(p,p.serverLevel(),pos,data(p).getBoolean("Sitting"),false)) {
            message(p,"summoned"); return true;
        }
        message(p,"summon_failed"); return false;
    }

    private static boolean spawn(ServerPlayer p,ServerLevel l,Vec3 pos,boolean sitting,boolean heal) {
        CompoundTag d=data(p);
        LyaEntity dog=LyaMod.LYA.get().create(l);
        if (dog==null) return false;
        dog.tame(p);
        dog.applySkills(p,false);
        dog.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).setBaseValue(LyaGrowth.age(p).baseAttack);
        dog.setCustomName(Component.literal("Lya"));
        dog.setPersistenceRequired();
        dog.moveTo(pos.x,pos.y,pos.z,p.getYRot(),0);
        dog.setOrderedToSit(sitting);
        dog.setInSittingPose(sitting);
        dog.setHealth(heal?dog.getMaxHealth():Math.max(1,Math.min(d.getFloat("Health"),dog.getMaxHealth())));
        dog.setFoodLevel(LyaProgress.food(p));
        if (!l.addFreshEntity(dog)) return false;
        d.putInt("State",ACTIVE);
        d.putUUID("Entity",dog.getUUID());
        d.putString("Dimension",l.dimension().location().toString());
        d.putFloat("Health",dog.getHealth());
        d.putBoolean("Sitting",sitting);
        d.putLong("LastSpawn",now(p));
        LyaGear.sync(p);
        return true;
    }

    static void store(ServerPlayer p) {
        if(status(p)!=ACTIVE) return;
        CompoundTag d=data(p);
        LyaEntity dog=active(p);
        if(dog!=null) update(p,dog);
        if(LyaOrders.parked(p)) d.putBoolean("Sitting",false);
        LyaOrders.clearPersisted(p);
        d.putInt("State",STORED);
        d.remove("Entity");
        if(dog!=null) dog.discard();
        // An unloaded copy is retired by LyaEntity.tick when it is loaded.
        message(p,"stored");
    }

    static void setBed(ServerPlayer p,ServerLevel l,BlockPos pos) {
        if(p.isSpectator()||!l.getBlockState(pos).is(LyaMod.PET_BED.get()))return;
        if(!PetBedOwners.claim(l,pos,p.getUUID())){message(p,"home_not_yours");return;}
        CompoundTag d=data(p);
        d.putLong("BedPos",pos.asLong());
        d.putString("BedDimension",l.dimension().location().toString());
        message(p,"bed_set",pos.getX(),pos.getY(),pos.getZ());
    }

    static void died(ServerPlayer p,LyaEntity dog) {
        if(!current(p,dog))return;
        beginRecovery(p,dog.getUUID(),now(p));
    }

    static void beginRecovery(ServerPlayer p,UUID entity,long deathTick){
        CompoundTag d=data(p);
        if(status(p)!=ACTIVE||entity==null||!d.hasUUID("Entity")||!entity.equals(d.getUUID("Entity")))return;
        LyaOrders.clearPersisted(p);
        d.putInt("State",RESTING);
        d.remove("Entity");
        d.putFloat("Health",LyaSkills.maxHealth(p));
        d.putBoolean("Sitting",false);
        int seconds=LyaSkills.restSeconds(p);
        long now=now(p);
        // Time spent offline is counted in server ticks, not wall-clock downtime.
        long until=Math.min(deathTick,now)+20L*seconds;
        d.putLong("RestUntil",until);
        if(until>now)message(p,"resting",(until-now+19)/20);
    }

    static void tick(ServerPlayer p) {
        if(p.tickCount%40!=0) return;
        LyaOfflineDeaths.reconcile(p);
        LyaAdvancements.tick(p);
        if(status(p)==ACTIVE)LyaGrowth.tryAdvance(p,active(p));
        CompoundTag d=data(p);
        // Bind a loaded existing 2.0.x home on its owner's first ticks after migrating.
        if(status(p)!=NONE){
            BlockPos bed=homeIn(p,p.serverLevel());
            if(bed!=null)PetBedOwners.claim(p.serverLevel(),bed,p.getUUID());
        }
        if(d.getInt("State")==RESTING && now(p)>=d.getLong("RestUntil")) {
            ServerLevel bedLevel=level(p.getServer(),d.getString("BedDimension"));
            BlockPos pos=BlockPos.of(d.getLong("BedPos"));
            if(d.contains("BedPos") && bedLevel!=null) {
                // Load the registered bed only once the respawn timer expires.
                bedLevel.getChunkAt(pos);
                if (bedLevel.getBlockState(pos).is(LyaMod.PET_BED.get()) && PetBedOwners.canClaim(bedLevel,pos,p.getUUID()) &&
                    bedLevel.getBlockState(pos.above()).getCollisionShape(bedLevel,pos.above()).isEmpty() &&
                    spawn(p,bedLevel,Vec3.atBottomCenterOf(pos).add(0,0.3125,0),true,true)) {
                    PetBedOwners.claim(bedLevel,pos,p.getUUID());LyaAdvancements.record(p,LyaAdvancements.Milestone.RETURN);message(p,"bed_respawn"); return;
                }
            }
            d.putInt("State",STORED);
            message(p,"recovered");
        }
        if(d.getInt("State")!=ACTIVE || LyaOrders.parked(p) || d.getBoolean("Sitting") || now(p)-d.getLong("LastSpawn")<100 || p.tickCount<100) return;
        LyaEntity dog=active(p);
        if(dog==null || dog.level()!=p.level() || dog.distanceToSqr(p)>64*64) {
            // Let the authoritative owner record retire the previous UUID, including unloaded copies.
            if(dog!=null) update(p,dog);
            UUID old=d.hasUUID("Entity")?d.getUUID("Entity"):null;
            if(spawn(p,p.serverLevel(),safeNear(p),false,false)) {
                if(dog!=null && old!=null && old.equals(dog.getUUID())) dog.discard();
            }
        }
    }
}
