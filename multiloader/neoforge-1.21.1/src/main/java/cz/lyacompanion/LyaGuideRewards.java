package cz.lyacompanion;

import java.util.ArrayList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/** Expiring, persisted cooldown per physical target, independent of the selected search category. */
final class LyaGuideRewards {
    static final long COOLDOWN=20L*600;
    private static final String KEY="GuideRewardCooldowns";
    private LyaGuideRewards(){}

    static boolean claim(ServerPlayer owner,String location,long now){
        CompoundTag state=LyaState.data(owner);
        CompoundTag cooldowns=state.getCompound(KEY);
        // Keep the remaining cooldown from 2.4.0–2.4.2 on upgrade.
        String legacy=state.getString("LastGuideReward");
        long legacyUntil=state.getLong("NextSameGuideReward");
        if(!legacy.isEmpty()&&legacyUntil>now)
            cooldowns.putLong(legacy,Math.max(cooldowns.getLong(legacy),legacyUntil));
        state.remove("LastGuideReward");state.remove("NextSameGuideReward");
        for(String target:new ArrayList<>(cooldowns.getAllKeys()))
            if(cooldowns.getLong(target)<=now)cooldowns.remove(target);
        boolean allowed=!cooldowns.contains(location);
        if(allowed)cooldowns.putLong(location,now+COOLDOWN);
        state.put(KEY,cooldowns);
        return allowed;
    }
}
