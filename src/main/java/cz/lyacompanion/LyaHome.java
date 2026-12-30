package cz.lyacompanion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** Transaction boundary for adoption/reissuing a charm. All checks occur on the server. */
final class LyaHome {
    static final int BOWL_RADIUS=2;
    private LyaHome(){}
    static boolean inBowlRadius(BlockPos bed,BlockPos bowl){
        int dx=bed.getX()-bowl.getX(),dy=bed.getY()-bowl.getY(),dz=bed.getZ()-bowl.getZ();
        return dx*dx+dy*dy+dz*dz<=BOWL_RADIUS*BOWL_RADIUS;
    }
    static BlockPos findBowl(ServerLevel level,BlockPos bed,PetBowlBlock.Content content){
        for(BlockPos b:BlockPos.betweenClosed(bed.offset(-2,-2,-2),bed.offset(2,2,2))){
            if(inBowlRadius(bed,b)&&PetBowlBlock.has(level,b,content))return b.immutable();
        }
        return null;
    }
    static boolean activate(ServerPlayer p,ServerLevel level,BlockPos bed,InteractionHand hand){
        if(!p.isAlive()||p.isSpectator()||p.level()!=level||!p.getItemInHand(hand).is(LyaMod.DORMANT_CHARM.get()))return false;
        if(!level.getBlockState(bed).is(LyaMod.PET_BED.get())){LyaState.message(p,"home_need_bed");return false;}
        if(!PetBedOwners.canClaim(level,bed,p.getUUID())){LyaState.message(p,"home_not_yours");return false;}
        boolean food=findBowl(level,bed,PetBowlBlock.Content.FOOD)!=null;
        boolean water=findBowl(level,bed,PetBowlBlock.Content.WATER)!=null;
        if(!food||!water){LyaState.message(p,!food&&!water?"home_need_both":!food?"home_need_food":"home_need_water");return false;}
        boolean first=LyaState.status(p)==LyaState.NONE;
        if(first&&!LyaState.adoptAtBed(p,level,bed)){
            LyaState.message(p,"home_blocked");return false;
        }
        LyaState.setBed(p,level,bed);
        ItemStack active=LyaCharmBinding.issue(p);
        p.setItemInHand(hand,active);
        p.getCooldowns().addCooldown(LyaMod.CHARM.get(),12);
        level.sendParticles(ParticleTypes.HEART,bed.getX()+.5,bed.getY()+.8,bed.getZ()+.5,16,.45,.4,.45,.03);
        level.playSound(null,bed,SoundEvents.WOLF_AMBIENT,SoundSource.NEUTRAL,1.0F,1.25F);
        var advancement=p.getServer().getAdvancements().get(ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"home_for_lya"));
        if(advancement!=null)p.getAdvancements().award(advancement,"adopted");
        LyaState.message(p,first?"home_adopted":"home_replaced");
        return true;
    }
}
