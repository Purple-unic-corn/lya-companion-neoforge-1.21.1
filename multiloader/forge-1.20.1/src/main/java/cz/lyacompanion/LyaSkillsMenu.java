package cz.lyacompanion;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.network.chat.Component;

/** A second, slot-free tab. Only a charm-equipped owner may spend their own points. */
public final class LyaSkillsMenu extends AbstractContainerMenu {
    public static final int WIDTH=288,HEIGHT=224;
    public static final int BACK=0, BUY_FIRST=1, MASTER_FIRST=101;
    private final Player owner;
    private final LyaMenuData progress;
    private final DataSlot[] ranks=new DataSlot[LyaSkill.values().length];
    private final DataSlot masters;
    private final boolean fromInventory;
    public boolean fromInventory(){return fromInventory;}
    public LyaSkillsMenu(int id,Inventory inv,FriendlyByteBuf buf){this(id,inv,buf.readBoolean());}
    LyaSkillsMenu(int id,Inventory inv){this(id,inv,false);}
    LyaSkillsMenu(int id,Inventory inv,boolean fromInventory){
        super(LyaMod.SKILLS_MENU.get(),id);owner=inv.player;this.fromInventory=fromInventory;
        progress=new LyaMenuData(owner,this::addDataSlot);
        for(LyaSkill s:LyaSkill.values()) ranks[s.ordinal()]=LyaMenuData.stat(owner,this::addDataSlot,0,p->LyaSkills.rank(p,s));
        masters=LyaMenuData.stat(owner,this::addDataSlot,0,LyaSkills::masterMask);
    }
    static void open(ServerPlayer p,boolean fromInventory){
        if(!LyaInventoryMenu.canOpen(p)||!p.containerMenu.getCarried().isEmpty())return;
        net.minecraftforge.network.NetworkHooks.openScreen(p,new LyaMenuProvider((id,inv,player)->new LyaSkillsMenu(id,inv,fromInventory),Component.translatable("menu.lyacompanion.skills")),buf->buf.writeBoolean(fromInventory));
    }
    public long level(){return progress.level();}
    public int xp(){return progress.xp();}
    public int xpNeeded(){return progress.needed();}
    public int rank(LyaSkill s){return cz.lyacompanion.LyaCompat.clamp(ranks[s.ordinal()].get(),0,3);}
    public int spent(){int n=0;for(LyaSkill s:LyaSkill.values())n+=LyaSkill.spent(rank(s));return n;}
    public long freePoints(){return Math.max(0,Math.min(LyaSkill.TOTAL_COST,level())-spent());}
    public boolean complete(){return spent()==LyaSkill.TOTAL_COST;}
    public long prestige(){return complete()?Math.max(0,level()-LyaSkill.TOTAL_COST)/10:0;}
    public boolean learned(LyaMastery m){return (masters.get()&m.bit())!=0;}
    public long prestigePoints(){return Math.max(0,prestige()-Integer.bitCount(masters.get()&15));}
    @Override public boolean stillValid(Player p){return p==owner&&(!(p instanceof ServerPlayer server)||LyaInventoryMenu.canOpen(server));}
    @Override public ItemStack quickMoveStack(Player p,int index){return ItemStack.EMPTY;}
    @Override public void clicked(int slot,int button,ClickType type,Player player){} // absolutely no item slots
    @Override public boolean clickMenuButton(Player p,int id){
        if(!(p instanceof ServerPlayer server)||!stillValid(p)||!getCarried().isEmpty())return false;
        if(id==BACK){LyaInventoryPayload.openEquipment(server,fromInventory);return true;}
        if(id>=BUY_FIRST&&id<BUY_FIRST+ranks.length)return LyaSkills.buy(server,LyaSkill.values()[id-BUY_FIRST]);
        if(id>=MASTER_FIRST&&id<MASTER_FIRST+LyaMastery.values().length)return LyaSkills.buyMaster(server,LyaMastery.values()[id-MASTER_FIRST]);
        return false;
    }
}
