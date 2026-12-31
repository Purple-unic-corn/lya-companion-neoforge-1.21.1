package cz.lyacompanion;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

/** Vanilla synchronized container. Owner and charm validated on server. */
public final class LyaInventoryMenu extends AbstractContainerMenu {
    public static final int WIDTH=194, HEADER=18, HEIGHT=221+HEADER;
    private final Container gear;
    private final Player owner;
    private final DataSlot stanceData;
    private final DataSlot healthData, foodData, maxHealthData,ageData,walkData,careData;
    private final LyaMenuData progress;
    public final int entityId;
    private final boolean fromInventory;
    public boolean fromInventory(){return fromInventory;}

    public LyaInventoryMenu(int id,Inventory inv,RegistryFriendlyByteBuf buf){
        this(id,inv,new SimpleContainer(LyaGear.SIZE),buf.readVarInt(),buf.readBoolean());
    }
    public LyaInventoryMenu(int id,Inventory inv,LyaMenuOpenData data){this(id,inv,new SimpleContainer(LyaGear.SIZE),data.entityId(),data.fromInventory());}
    LyaInventoryMenu(int id,Inventory inv,ServerPlayer owner,int entityId){
        this(id,inv,owner,entityId,false);
    }
    LyaInventoryMenu(int id,Inventory inv,ServerPlayer owner,int entityId,boolean fromInventory){
        this(id,inv,new LyaGear(owner),entityId,fromInventory);
    }
    private LyaInventoryMenu(int id,Inventory inv,Container gear,int entityId,boolean fromInventory){
        super(LyaMod.INVENTORY_MENU.get(),id);
        this.gear=gear; this.owner=inv.player; this.entityId=entityId;this.fromInventory=fromInventory;
        addSlot(new Slot(gear,LyaGear.MOUTH,10,37+HEADER){
            @Override public int getMaxStackSize(){return 1;}
        });
        addSlot(new Slot(gear,LyaGear.BAG,165,55+HEADER){
            @Override public int getMaxStackSize(){return 1;}
            @Override public boolean mayPlace(ItemStack stack){return canEquipBag(stack);}
            @Override public boolean mayPickup(Player p){return LyaGear.emptyCargo(gear);}
        });
        for(int row=0;row<3;row++) for(int col=0;col<4;col++){
            final int cargoIndex=row*4+col;
            addSlot(new Slot(gear,LyaGear.FIRST+cargoIndex,83+18*col,37+HEADER+18*row){
                @Override public boolean isActive(){return cargoIndex<cargoCapacity();}
                @Override public boolean mayPlace(ItemStack stack){return cargoIndex<cargoCapacity();}
                @Override public boolean mayPickup(Player p){return cargoIndex<cargoCapacity();}
            });
        }
        for(int row=0;row<3;row++) for(int col=0;col<9;col++)
            addSlot(new Slot(inv,9+row*9+col,17+col*18,139+HEADER+row*18));
        for(int col=0;col<9;col++) addSlot(new Slot(inv,col,17+18*col,197+HEADER));
        stanceData=addDataSlot(new DataSlot(){
            private int value;
            @Override public int get(){return owner instanceof ServerPlayer p?LyaGear.stance(p):value;}
            @Override public void set(int v){value=v;}
        });
        healthData=addDataSlot(new DataSlot(){
            private int value=24;
            @Override public int get(){
                if(owner instanceof ServerPlayer p){
                    LyaEntity dog=LyaState.active(p);
                    return (int)Math.ceil(dog!=null?dog.getHealth():LyaState.status(p)==LyaState.RESTING?0:LyaState.data(p).getFloat("Health"));
                }
                return value;
            }
            @Override public void set(int v){value=v;}
        });
        foodData=stat(LyaProgress.MAX_FOOD,LyaProgress::food);
        maxHealthData=stat(24,LyaSkills::maxHealth);
        ageData=stat(LyaAge.ADULT.ordinal(),p->LyaGrowth.age(p).ordinal());
        walkData=stat(0,LyaGrowth::walked);
        careData=stat(0,LyaGrowth::careCount);
        progress=new LyaMenuData(owner,this::addDataSlot);
    }
    private DataSlot stat(int initial,java.util.function.ToIntFunction<ServerPlayer> getter){
        return addDataSlot(new DataSlot(){
            private int value=initial;
            @Override public int get(){return owner instanceof ServerPlayer p?getter.applyAsInt(p):value;}
            @Override public void set(int v){value=v;}
        });
    }
    public int food(){return foodData.get();}
    public int maxHealth(){return maxHealthData.get();}
    public long xpLevel(){return progress.level();}
    public int xp(){return progress.xp();}
    public int xpNeeded(){return progress.needed();}
    public LyaAge age(){return owner instanceof ServerPlayer p?LyaGrowth.age(p):LyaAge.fromId(ageData.get());}
    public int walked(){return walkData.get();}
    public int care(){return careData.get();}
    public int cargoCapacity(){return Math.min(LyaBagItem.capacity(gear.getItem(LyaGear.BAG)),age().maxBag);}
    public boolean hasBag(){return cargoCapacity()>0;}
    public boolean cargoUnlocked(int slot){return slot>=LyaGear.FIRST&&slot<LyaGear.FIRST+cargoCapacity();}
    public boolean canEquipBag(ItemStack stack){int capacity=LyaBagItem.capacity(stack);return capacity>0&&capacity<=age().maxBag;}
    public int stance(){return stanceData.get();}
    public int health(){return healthData.get();}
    static boolean canOpen(ServerPlayer p){
        return p.isAlive() && !p.isSpectator() && LyaCharmBinding.valid(p,LyaPlayerData.charm(p));
    }
    @Override public boolean stillValid(Player p){
        return p==owner && (!(p instanceof ServerPlayer server)||canOpen(server));
    }
    @Override public boolean clickMenuButton(Player p,int id){
        if(p instanceof ServerPlayer server && stillValid(p)){
            if(id==0){LyaGear.setStance(server,(LyaGear.stance(server)+1)%3);return true;}
            if(id==1&&getCarried().isEmpty()){LyaSkillsMenu.open(server,fromInventory);return true;}
        }
        return false;
    }
    @Override public void clicked(int slot,int button,ClickType type,Player p){
        if(!stillValid(p)) return;
        // A locked cargo slot cannot receive even forged slot operations.
        if(slot>=LyaGear.FIRST && slot<LyaGear.SIZE && !cargoUnlocked(slot)) return;
        super.clicked(slot,button,type,p);
    }
    @Override public boolean canDragTo(Slot slot){
        return slot.index<LyaGear.FIRST || slot.index>=LyaGear.SIZE || cargoUnlocked(slot.index);
    }
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(!stillValid(p) || index<0 || index>=slots.size()) return ItemStack.EMPTY;
        Slot slot=slots.get(index);
        if(!slot.hasItem() || !slot.mayPickup(p)) return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(), copy=stack.copy();
        if(index<LyaGear.SIZE){
            if(!moveItemStackTo(stack,LyaGear.SIZE,slots.size(),true)) return ItemStack.EMPTY;
        }else{
            boolean moved=false;
            if(LyaBagItem.capacity(stack)>0){
                // Shift-click a bag is an equip attempt, never an illegal shortcut via cargo/mouth.
                if(!canEquipBag(stack)||slots.get(LyaGear.BAG).hasItem())return ItemStack.EMPTY;
                moved=moveItemStackTo(stack,LyaGear.BAG,LyaGear.BAG+1,false);
            }else{
                if(hasBag()) moved=moveItemStackTo(stack,LyaGear.FIRST,LyaGear.FIRST+cargoCapacity(),false);
                // Shift-click without a bag can put one item into the empty mouth slot.
                if(!moved && !slots.get(LyaGear.MOUTH).hasItem()) moved=moveItemStackTo(stack,0,1,false);
            }
            if(!moved) return ItemStack.EMPTY;
        }
        if(stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        if(stack.getCount()==copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(p,stack);
        return copy;
    }
}
