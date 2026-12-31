package cz.lyacompanion;

/** Ordinal order is the stable, four-column skill menu wire order. Save keys are independent. */
public enum LyaSkill {
    BITE("bite"), ATTACK_SPEED("swiftness"), CRITICAL("critical"), GUARD("guard"),
    HEALTH("health"), REGEN("regen"), ARMOR("armor"), RECOVERY("bed"),
    HEAL("heal"), SPEED("speed"), LUCK("luck"), RESIST("resist"),
    RANGE("range"), TREASURE("chest"), RARITY("gem"), SEARCH("timer");
    public final String icon;
    LyaSkill(String icon){this.icon=icon;}
    public String key(){return name().toLowerCase(java.util.Locale.ROOT);}
    public int branch(){return ordinal()/4;}
    public static final int MAX_RANK=3, TOTAL_RANKS=48, TOTAL_COST=96;
    public static int nextCost(int rank){return rank>=MAX_RANK?0:rank+1;}
    public static int spent(int rank){int r=Math.max(0,Math.min(rank,MAX_RANK)); return r*(r+1)/2;}
}
