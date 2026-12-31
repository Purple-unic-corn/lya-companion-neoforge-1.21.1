package cz.lyacompanion;

public enum LyaMastery {
    ANGEL("master_angel"), TRACKER("master_tracker"), TEAMWORK("master_teamwork"), SECOND_CHANCE("master_second_chance");
    public final String icon;
    LyaMastery(String icon){this.icon=icon;}
    public String key(){return name().toLowerCase(java.util.Locale.ROOT);}
    public int bit(){return 1<<ordinal();}
}
