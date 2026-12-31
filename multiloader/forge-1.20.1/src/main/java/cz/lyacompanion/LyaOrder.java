package cz.lyacompanion;

/** Stable network IDs, also displayed by the radial menu. */
public enum LyaOrder {
    FOLLOW("follow","skills/speed"), STAY("stay","commands/stay"), GUARD("guard","skills/guard"),
    HOME("home","skills/bed"), FETCH("fetch","mouth_slot"), SEARCH("search","skills/chest");
    public final String key, icon;
    LyaOrder(String key,String icon){this.key=key;this.icon=icon;}
    /** Screen-relative pointing direction. Central dead zone always cancels. */
    public static LyaOrder fromDirection(double x,double y){
        if(!Double.isFinite(x)||!Double.isFinite(y)||x*x+y*y<27*27)return null;
        return fromId(Math.floorMod((int)Math.round(Math.atan2(x,-y)/(Math.PI/3)),6));
    }
    public static LyaOrder fromId(int id){return id>=0&&id<values().length?values()[id]:null;}
}
