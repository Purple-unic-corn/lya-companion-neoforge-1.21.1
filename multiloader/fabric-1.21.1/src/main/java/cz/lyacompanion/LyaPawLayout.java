package cz.lyacompanion;

import java.util.List;

/** Pure layout rules shared by the client and regression tests; coordinates use GUI-scaled pixels. */
public final class LyaPawLayout {
    public static final int SIZE=18;
    private LyaPawLayout(){}
    public record Rect(int x,int y,int w,int h){
        int right(){return x+w;}
        int bottom(){return y+h;}
        boolean overlaps(Rect other){return x<other.right()&&right()>other.x&&y<other.bottom()&&bottom()>other.y;}
        boolean contains(Rect other){return other.x>=x&&other.y>=y&&other.right()<=right()&&other.bottom()<=bottom();}
    }
    public record Placement(int x,int y,boolean tab){
        Rect bounds(){return new Rect(x,y,SIZE,SIZE);}
    }
    private static boolean clear(Placement p,int w,int h,List<Rect> occupied){
        Rect r=p.bounds();
        return r.x>=0&&r.y>=0&&r.right()<=w&&r.bottom()<=h&&occupied.stream().noneMatch(r::overlaps);
    }
    public static Placement choose(int width,int height,Rect panel,Rect bookButton,boolean bookOnly,List<Rect> occupied){
        if(!bookOnly){
            // First try the adjacent free strip to the right of the recipe button.
            for(int gap:new int[]{3,24}){
                Placement p=new Placement(bookButton.right()+gap,bookButton.y,false);
                if(panel.contains(p.bounds())&&clear(p,width,height,occupied))return p;
            }
        }
        // Prefer visible tab positions above the actual panel, then either side.
        for(int x=panel.x+4;x+SIZE<=panel.right();x+=20){
            Placement p=new Placement(x,panel.y-20,true);
            if(clear(p,width,height,occupied))return p;
        }
        for(int y=panel.y+2;y+SIZE<=panel.bottom();y+=20){
            for(int x:new int[]{panel.right()+2,panel.x-20}){
                Placement p=new Placement(x,y,true);
                if(clear(p,width,height,occupied))return p;
            }
        }
        // Respect every discoverable widget and slot, even if a mod uses both tab rows.
        // Look for a free cell outside the panel rather than covering an equipment slot.
        for(int y=2;y+SIZE<=height;y+=20)for(int x=width-SIZE-2;x>=0;x-=20){
            Placement p=new Placement(x,y,true);
            if(!panel.overlaps(p.bounds())&&clear(p,width,height,occupied))return p;
        }
        return null; // No non-overlapping physical space; B remains available.
    }
}
