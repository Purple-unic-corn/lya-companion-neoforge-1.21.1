package cz.lyacompanion;

/** Shared, deterministic severity rules; zero means no warning. */
public final class LyaWarnings {
    public static final int NONE=0, LOW=1, CRITICAL=2;
    private LyaWarnings(){}
    public static int hunger(int food){
        return food<=4?CRITICAL:food<=10?LOW:NONE;
    }
    public static int health(float health,float maxHealth){
        if(maxHealth<=0 || health<=0) return NONE;
        return health<=maxHealth*.25f?CRITICAL:health<=maxHealth*.5f?LOW:NONE;
    }
}
