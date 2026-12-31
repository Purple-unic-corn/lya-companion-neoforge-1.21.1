package cz.lyacompanion;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

/** Preserves vanilla movement/targeting while changing the actual bite interval. */
final class LyaMeleeGoal extends MeleeAttackGoal {
    private final LyaEntity dog;
    private int cooldown;
    LyaMeleeGoal(LyaEntity dog){super(dog,1.0,true);this.dog=dog;}
    @Override public void start(){super.start();cooldown=0;}
    @Override public void tick(){if(cooldown>0)cooldown--;super.tick();}
    @Override protected void checkAndPerformAttack(LivingEntity target,double distance){
        if(cooldown<=0&&dog.canAttack(target)&&distance<=getAttackReachSqr(target)&&dog.getSensing().hasLineOfSight(target)){
            cooldown=LyaSkills.attackTicks(dog.skill(LyaSkill.ATTACK_SPEED));
            dog.swing(InteractionHand.MAIN_HAND);dog.doHurtTarget(target);
        }
    }
}
