package cz.lyacompanion;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Counts simulated ticks without movement, camera movement, or a player action. */
final class LyaIdleTracker {
    static final int IDLE_AFTER=20*30;
    private Vec3 anchor;
    private float yaw,pitch;
    private long action;
    private int quietTicks;

    boolean observe(Vec3 position,float viewYaw,float viewPitch,long lastAction,boolean busy){
        if(anchor==null || busy || lastAction!=action || position.distanceToSqr(anchor)>.0004
            || Math.abs(Mth.wrapDegrees(viewYaw-yaw))>.5f || Math.abs(Mth.wrapDegrees(viewPitch-pitch))>.5f){
            anchor=position;
            yaw=viewYaw;
            pitch=viewPitch;
            action=lastAction;
            quietTicks=0;
        }else if(quietTicks<IDLE_AFTER) quietTicks++;
        return ready();
    }
    boolean ready(){return quietTicks>=IDLE_AFTER;}
    void reset(){anchor=null;quietTicks=0;}
}
