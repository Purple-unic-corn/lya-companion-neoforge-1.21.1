package cz.lyacompanion;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class CommonRulesTest {
    private static int checks;
    private static void check(boolean condition, String title) {
        checks++;
        if (!condition) throw new AssertionError(title);
    }
    public static void main(String[] args) {
        check(LyaSkill.values().length == 16, "sixteen skills");
        check(LyaSkill.TOTAL_RANKS == 48, "total ranks");
        check(LyaSkill.TOTAL_COST == 96, "total cost");
        int total = 0;
        String[] keys = {"bite","attack_speed","critical","guard","health","regen","armor","recovery","heal","speed","luck","resist","range","treasure","rarity","search"};
        Set<String> icons = new HashSet<>();
        for (int i=0;i<keys.length;i++) {
            LyaSkill skill = LyaSkill.values()[i];
            check(skill.key().equals(keys[i]), "persisted skill key " + keys[i]);
            check(skill.branch()==i/4, "skill branch order");
            check(icons.add(skill.icon), "unique skill icon");
            total += LyaSkill.spent(3);
        }
        check(total==96, "aggregate cost");
        check(LyaSkill.nextCost(0)==1 && LyaSkill.nextCost(1)==2 && LyaSkill.nextCost(2)==3 && LyaSkill.nextCost(3)==0, "increasing upgrade cost");
        check(LyaSkill.spent(-1)==0 && LyaSkill.spent(0)==0 && LyaSkill.spent(1)==1 && LyaSkill.spent(2)==3 && LyaSkill.spent(3)==6 && LyaSkill.spent(100)==6, "cost clamp");
        check(LyaOrder.values().length==6 && LyaOrder.fromId(-1)==null && LyaOrder.fromId(6)==null, "network command count and bounds");
        for (int id=0;id<6;id++) {
            double angle=id*Math.PI/3;
            check(LyaOrder.fromDirection(50*Math.sin(angle),-50*Math.cos(angle))==LyaOrder.fromId(id), "radial command direction "+id);
        }
        check(LyaOrder.fromDirection(10,10)==null && LyaOrder.fromDirection(Double.NaN,100)==null, "dead zone/invalid direction");
        int flags=0;
        for (LyaMastery mastery:LyaMastery.values()) {
            check((flags&mastery.bit())==0,"mastery bit unique"); flags|=mastery.bit();
        }
        check(flags==15,"four masteries");
        check(LyaWarnings.hunger(11)==0 && LyaWarnings.hunger(10)==1 && LyaWarnings.hunger(5)==1 && LyaWarnings.hunger(4)==2, "hunger thresholds");
        check(LyaWarnings.health(12,24)==1 && LyaWarnings.health(6,24)==2 && LyaWarnings.health(13,24)==0 && LyaWarnings.health(0,24)==0, "health thresholds");
        var panel=new LyaPawLayout.Rect(50,50,176,166);
        var book=new LyaPawLayout.Rect(80,100,18,18);
        var placement=LyaPawLayout.choose(300,300,panel,book,false,List.of());
        check(placement!=null && placement.x()==101 && !placement.tab(), "preferred paw beside recipe book");
        var blocked=new LyaPawLayout.Rect(98,100,60,18);
        var fallback=LyaPawLayout.choose(300,300,panel,book,false,List.of(blocked));
        check(fallback!=null && fallback.tab() && !fallback.bounds().overlaps(blocked), "nonoverlapping fallback tab");
        var blockedAll=new LyaPawLayout.Rect(0,0,300,300);
        check(LyaPawLayout.choose(300,300,panel,book,false,List.of(blockedAll))==null,"safe no-space fallback to B");
        System.out.println("PASS: "+checks+" common rules checks, compiled for Java 17");
    }
}
