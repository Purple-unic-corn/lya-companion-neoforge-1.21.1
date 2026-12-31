package cz.lyacompanion;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.entity.FakePlayer;

public final class LyaGameTests {
    private static ServerPlayer player(GameTestHelper h) {
        var p=FakePlayer.get(h.getLevel(),new GameProfile(UUID.randomUUID(),"LyaTest"));
        Vec3 pos=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3,1,3)));
        p.setPos(pos.x,pos.y,pos.z);
        return p;
    }
    /** Legacy 2.4.x companion records lack the stage key and were adults. */
    private static void adoptAdult(ServerPlayer p){
        LyaState.adopt(p);LyaState.data(p).remove(LyaGrowth.STAGE);LyaState.data(p).putFloat("Health",24);
    }
    @GameTest(template="lyacompanion:pet_test")
    public static void eggAndRecall(GameTestHelper h) {
        var p=player(h);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(LyaMod.EGG.get()));
        // Eggs should no longer bypass adoption in Survival.
        LyaMod.EGG.get().use(h.getLevel(),p,InteractionHand.MAIN_HAND);
        h.assertTrue(LyaState.status(p)==LyaState.NONE&&p.getItemInHand(InteractionHand.MAIN_HAND).is(LyaMod.EGG.get()),"Survival egg bypassed quest");
        p.getAbilities().instabuild=true;
        LyaMod.EGG.get().use(h.getLevel(),p,InteractionHand.MAIN_HAND);
        h.assertTrue(p.getItemInHand(InteractionHand.MAIN_HAND).is(LyaMod.CHARM.get()),"Egg did not become charm");
        h.assertTrue(LyaState.status(p)==LyaState.ACTIVE,"Egg did not activate pet");
        LyaEntity first=LyaState.active(p);
        h.assertTrue(first!=null && p.getUUID().equals(first.getOwnerUUID())&&first.ageStage()==LyaAge.PUPPY&&first.getMaxHealth()==12,"Lya was not owned by adopter or not a puppy");
        first.setHealth(9);
        first.setOrderedToSit(true);
        LyaState.store(p);
        h.assertTrue(first.isRemoved() && LyaState.status(p)==LyaState.STORED,"Old Lya was not removed");
        h.assertTrue(LyaState.summon(p),"Could not recall Lya");
        LyaEntity second=LyaState.active(p);
        h.assertTrue(second!=null && !first.getUUID().equals(second.getUUID()),"Recall did not create an authoritative pet");
        h.assertTrue(second.getHealth()==9 && second.isOrderedToSit(),"Health or sitting command was lost");
        h.assertTrue(!LyaState.current(p,first),"Old pet UUID still authoritative");
        LyaState.store(p);
        h.succeed();
    }
    @GameTest(template="lyacompanion:pet_test")
    public static void bedRespawn(GameTestHelper h) {
        var p=player(h);
        BlockPos bed=h.absolutePos(new BlockPos(1,1,1));
        h.getLevel().setBlockAndUpdate(bed,LyaMod.PET_BED.get().defaultBlockState());
        LyaState.setBed(p,h.getLevel(),bed);
        adoptAdult(p); h.assertTrue(LyaState.summon(p),"Cannot summon initial pet");
        var first=LyaState.active(p);
        h.assertTrue(first!=null,"Missing initial pet");
        LyaState.died(p,first); first.discard();
        h.assertTrue(LyaState.status(p)==LyaState.RESTING,"Death did not set recovery");
        h.assertTrue(!LyaState.summon(p),"Could summon during recovery");
        LyaState.data(p).putLong("RestUntil",LyaState.now(p)-1);
        p.tickCount=40;
        LyaState.tick(p);
        var dog=LyaState.active(p);
        h.assertTrue(dog!=null && LyaState.status(p)==LyaState.ACTIVE,"No pet after recovery");
        h.assertTrue(dog.blockPosition().equals(bed) && dog.isOrderedToSit(),"Pet did not respawn in its bed");
        h.assertTrue(dog.getHealth()==dog.getMaxHealth(),"Recovered pet was not healthy");
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.RETURN),"Bed recovery did not award advancement");
        LyaState.store(p);
        h.succeed();
    }
    @GameTest(template="lyacompanion:pet_test")
    public static void offlineDeathRecovery(GameTestHelper h){
        var p=player(h);
        BlockPos bed=h.absolutePos(new BlockPos(1,1,1));
        h.getLevel().setBlockAndUpdate(bed,LyaMod.PET_BED.get().defaultBlockState());
        LyaState.setBed(p,h.getLevel(),bed);adoptAdult(p);LyaState.summon(p);
        var dog=LyaState.active(p);
        h.assertTrue(dog!=null&&dog.ownerPlayer()==null,"Fake owner must actually be disconnected");
        var gear=new LyaGear(p);
        gear.setItem(LyaGear.MOUTH,new ItemStack(net.minecraft.world.item.Items.TORCH));
        gear.setItem(LyaGear.BAG,new ItemStack(LyaMod.SADDLEBAG.get()));
        gear.setItem(LyaGear.FIRST,new ItemStack(net.minecraft.world.item.Items.STICK,2));
        LyaSkills.ranks(p).putInt(LyaSkill.HEALTH.key(),1);LyaGear.sync(p);
        LyaProgress.award(p,3);
        UUID first=dog.getUUID();
        LyaState.data(p).putInt("OrderMode",LyaOrder.GUARD.ordinal());
        var journal=LyaOfflineDeaths.get(p.getServer());
        journal.record(p.getUUID(),UUID.randomUUID(),LyaState.now(p)-200);
        long death=LyaState.now(p);
        dog.setHealth(0);dog.die(dog.damageSources().genericKill());
        h.assertTrue(LyaState.status(p)==LyaState.ACTIVE,"Offline record unexpectedly modified player");
        journal.record(p.getUUID(),first,death+100); // Duplicate must not restart cooldown.
        var loaded=LyaOfflineDeaths.load(journal.save(new net.minecraft.nbt.CompoundTag(),p.registryAccess()),p.registryAccess());
        h.assertTrue(Long.valueOf(death).equals(loaded.consume(p.getUUID(),first)),"Actual death event did not survive saved-data reload");
        h.assertTrue(loaded.consume(p.getUUID(),first)==null,"Death record replayed");
        LyaOfflineDeaths.reconcile(p);
        long until=death+20L*LyaSkills.restSeconds(p);
        h.assertTrue(LyaState.status(p)==LyaState.RESTING&&LyaState.data(p).getLong("RestUntil")==until,"Login bypassed recovery or restarted its timer");
        h.assertTrue(!LyaOrders.parked(p)&&!LyaState.summon(p),"Recovery retained parked order or allowed early summon");
        LyaState.data(p).putLong("RestUntil",LyaState.now(p)-1);
        p.tickCount=40;LyaState.tick(p);
        var recovered=LyaState.active(p);
        h.assertTrue(recovered!=null&&!first.equals(recovered.getUUID())&&recovered.blockPosition().equals(bed)&&recovered.isOrderedToSit(),"Offline death did not return to bed");
        h.assertTrue(recovered.getHealth()==28&&LyaProgress.experience(p)==3,"Death lost learned health or XP");
        var after=new LyaGear(p);
        h.assertTrue(after.hasBag()&&after.getItem(0).is(net.minecraft.world.item.Items.TORCH)&&after.getItem(2).getCount()==2,"Offline death lost gear");
        LyaOfflineDeaths.reconcile(p);
        h.assertTrue(LyaState.active(p)==recovered,"Consumed death retired the new pet");
        dog.discard();LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void offlineDeathElapsedAndStale(GameTestHelper h){
        var p=player(h);var other=player(h);
        BlockPos bed=h.absolutePos(new BlockPos(1,1,1));
        h.getLevel().setBlockAndUpdate(bed,LyaMod.PET_BED.get().defaultBlockState());
        LyaState.setBed(p,h.getLevel(),bed);adoptAdult(p);LyaState.summon(p);
        var dog=LyaState.active(p);var journal=LyaOfflineDeaths.get(p.getServer());
        UUID foreign=UUID.randomUUID();
        journal.record(other.getUUID(),foreign,LyaState.now(p));
        journal.record(p.getUUID(),UUID.randomUUID(),LyaState.now(p));
        LyaOfflineDeaths.reconcile(p);
        h.assertTrue(LyaState.active(p)==dog,"Death of obsolete UUID affected current pet");
        h.assertTrue(journal.consume(other.getUUID(),foreign)!=null,"Reconciliation consumed another owner's death");
        UUID current=dog.getUUID();
        journal.record(p.getUUID(),current,LyaState.now(p)-20L*LyaSkills.restSeconds(p)-1);
        dog.discard();
        p.tickCount=40;LyaState.tick(p);
        var recovered=LyaState.active(p);
        h.assertTrue(recovered!=null&&recovered.blockPosition().equals(bed)&&!current.equals(recovered.getUUID()),"Elapsed offline recovery incorrectly waited or respawned at owner");
        LyaState.store(p);
        journal.record(p.getUUID(),current,LyaState.now(p));
        LyaOfflineDeaths.reconcile(p);
        h.assertTrue(LyaState.status(p)==LyaState.STORED,"Obsolete death changed stored pet");
        h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void feedAndSit(GameTestHelper h) {
        var p=player(h); adoptAdult(p); LyaState.summon(p);
        var dog=LyaState.active(p); h.assertTrue(dog!=null,"Missing initial pet");
        dog.setHealth(9);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(net.minecraft.world.item.Items.COOKED_CHICKEN));
        dog.mobInteract(p,InteractionHand.MAIN_HAND);
        h.assertTrue(dog.getHealth()==14,"Feeding did not restore five health");
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.FEED),"Successful feed did not award advancement");
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        p.setShiftKeyDown(true);
        dog.mobInteract(p,InteractionHand.MAIN_HAND);
        h.assertTrue(dog.isOrderedToSit(),"Sit command failed");
        dog.mobInteract(p,InteractionHand.MAIN_HAND);
        h.assertTrue(!dog.isOrderedToSit(),"Follow command failed");
        p.setShiftKeyDown(false);
        dog.mobInteract(p,InteractionHand.MAIN_HAND);
        LyaState.store(p); h.succeed();
    }
    @GameTest(template="lyacompanion:pet_test")
    public static void missingBedRecovery(GameTestHelper h) {
        var p=player(h); adoptAdult(p); LyaState.summon(p);
        var dog=LyaState.active(p); h.assertTrue(dog!=null,"Missing initial pet");
        LyaState.died(p,dog); dog.discard();
        LyaState.data(p).putLong("RestUntil",LyaState.now(p)-1);
        p.tickCount=40;
        LyaState.tick(p);
        h.assertTrue(LyaState.status(p)==LyaState.STORED,"Missing bed did not recover to charm");
        h.assertTrue(LyaState.summon(p),"Could not summon recovered Lya");
        LyaState.store(p); h.succeed();
    }
    @GameTest(template="lyacompanion:pet_test")
    public static void charmEquipmentSlot(GameTestHelper h) {
        var p=player(h);
        var menu=p.inventoryMenu;
        var slot=LyaCharmSlot.find(menu);
        h.assertTrue(slot!=null && slot.index>=46,"Dedicated slot missing");
        h.assertTrue(slot.x==77 && slot.y==44,"Unexpected survival slot position");
        h.assertTrue(!slot.mayPlace(new ItemStack(net.minecraft.world.item.Items.IRON_HELMET)),"Armor incorrectly accepted");
        h.assertTrue(slot.getMaxStackSize()==1,"Charm slot accepts multiple items");
        var charm=new ItemStack(LyaMod.CHARM.get());
        charm.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("Test Lya"));
        p.getInventory().setItem(0,charm);
        h.assertTrue(!menu.quickMoveStack(p,36).isEmpty(),"Shift-click did not equip charm");
        h.assertTrue(p.getInventory().getItem(0).isEmpty() && slot.getItem().is(LyaMod.CHARM.get()),"Charm duplicated or not equipped");
        h.assertTrue(slot.getItem().getHoverName().getString().equals("Test Lya"),"Custom item name was lost");

        var saved=p.saveWithoutId(new net.minecraft.nbt.CompoundTag());
        slot.set(ItemStack.EMPTY);
        p.load(saved);
        h.assertTrue(slot.getItem().is(LyaMod.CHARM.get()) && slot.getItem().getHoverName().getString().equals("Test Lya"),"Equipped charm was lost on save/load");

        h.assertTrue(!menu.quickMoveStack(p,slot.index).isEmpty(),"Shift-click did not unequip charm");
        h.assertTrue(slot.getItem().isEmpty() && p.getInventory().countItem(LyaMod.CHARM.get())==1,"Charm lost or duplicated when unequipped");
        h.succeed();
    }
    @GameTest(template="lyacompanion:pet_test")
    public static void equippedCharmKeys(GameTestHelper h) {
        var p=player(h);
        adoptAdult(p);
        var slot=LyaCharmSlot.find(p.inventoryMenu);
        h.assertTrue(slot!=null,"Dedicated slot missing");
        slot.set(new ItemStack(LyaMod.CHARM.get()));
        LyaCharmKeyPayload.activate(p,false);
        h.assertTrue(LyaState.status(p)==LyaState.ACTIVE && LyaState.active(p)!=null,"Equipped key did not summon");
        LyaCharmKeyPayload.activate(p,false);
        h.assertTrue(LyaState.status(p)==LyaState.ACTIVE,"Cooldown failed for repeated key presses");
        p.getCooldowns().removeCooldown(LyaMod.CHARM.get());
        LyaCharmKeyPayload.activate(p,false);
        h.assertTrue(LyaState.status(p)==LyaState.STORED && slot.hasItem(),"Equipped key did not stow or removed charm");
        p.getCooldowns().removeCooldown(LyaMod.CHARM.get());
        slot.set(ItemStack.EMPTY);
        LyaCharmKeyPayload.activate(p,false);
        h.assertTrue(LyaState.status(p)==LyaState.STORED,"Key action ran without equipped charm");
        h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void companionMenuLocks(GameTestHelper h) {
        var p=player(h);
        h.assertTrue(!LyaInventoryMenu.canOpen(p),"Unauthorized inventory access");
        adoptAdult(p);
        h.assertTrue(!LyaInventoryMenu.canOpen(p),"Opened without equipped charm");
        LyaPlayerData.charm(p,new ItemStack(LyaMod.CHARM.get()));
        h.assertTrue(LyaInventoryMenu.canOpen(p),"Equipped owner cannot open menu");
        var menu=new LyaInventoryMenu(1,p.getInventory(),p,-1);
        h.assertTrue(menu.slots.size()==50,"Expected 14 companion and 36 player slots");
        var mouth=menu.slots.get(0);var bag=menu.slots.get(1);var cargo=menu.slots.get(2);
        var apple=new ItemStack(net.minecraft.world.item.Items.APPLE,8);
        h.assertTrue(!cargo.isActive()&&!cargo.mayPlace(apple),"Locked inventory accepts cargo");
        h.assertTrue(!bag.mayPlace(apple)&&mouth.getMaxStackSize()==1,"Bad equipment slot rules");
        p.getInventory().setItem(0,new ItemStack(LyaMod.SADDLEBAG.get()));
        h.assertTrue(!menu.quickMoveStack(p,41).isEmpty()&&menu.hasBag(),"Shift equip bag failed");
        h.assertTrue(cargo.isActive()&&cargo.mayPlace(apple),"Bag did not unlock storage");
        p.getInventory().setItem(1,apple);
        h.assertTrue(!menu.quickMoveStack(p,42).isEmpty()&&cargo.getItem().getCount()==8,"Cargo transfer failed");
        h.assertTrue(!bag.mayPickup(p)&&menu.quickMoveStack(p,1).isEmpty(),"Nonempty bag could be removed");
        h.assertTrue(!menu.quickMoveStack(p,2).isEmpty()&&bag.mayPickup(p),"Cargo removal did not unlock bag");
        h.assertTrue(!menu.quickMoveStack(p,1).isEmpty()&&!menu.hasBag()&&!cargo.isActive(),"Bag did not relock");
        LyaPlayerData.charm(p,ItemStack.EMPTY);
        h.assertTrue(!menu.stillValid(p),"Open menu continued without charm");
        h.succeed();
    }
    @GameTest(template="lyacompanion:pet_test")
    public static void gearPersistence(GameTestHelper h) {
        var p=player(h);
        adoptAdult(p);LyaState.summon(p);
        LyaPlayerData.charm(p,new ItemStack(LyaMod.CHARM.get()));
        var menu=new LyaInventoryMenu(1,p.getInventory(),p,-1);
        menu.slots.get(1).set(new ItemStack(LyaMod.SADDLEBAG.get()));
        menu.slots.get(0).set(new ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD));
        var cargo=new ItemStack(net.minecraft.world.item.Items.DIAMOND,17);
        cargo.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,net.minecraft.network.chat.Component.literal("Lyiny poklady"));
        menu.slots.get(13).set(cargo);
        h.assertTrue(menu.clickMenuButton(p,0)&&LyaGear.stance(p)==LyaGear.PEACEFUL,"Peaceful posture unavailable");
        h.assertTrue(menu.clickMenuButton(p,0)&&LyaGear.stance(p)==LyaGear.AGGRESSIVE,"Aggressive posture unavailable");
        var dog=LyaState.active(p);
        h.assertTrue(dog.hasSaddlebag()&&dog.mouthItem().is(net.minecraft.world.item.Items.DIAMOND_SWORD),"Gear did not synchronize");
        h.assertTrue(dog.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)>5,"Sword gave no attack bonus");
        LyaState.store(p);LyaState.summon(p);
        dog=LyaState.active(p);
        h.assertTrue(dog.hasSaddlebag()&&dog.stance()==LyaGear.AGGRESSIVE&&dog.mouthItem().is(net.minecraft.world.item.Items.DIAMOND_SWORD),"Recall lost gear");
        LyaState.died(p,dog);dog.discard();
        LyaState.data(p).putLong("RestUntil",LyaState.now(p)-1);
        p.tickCount=40; LyaState.tick(p); LyaState.summon(p);
        dog=LyaState.active(p);
        h.assertTrue(dog!=null&&dog.hasSaddlebag(),"Recovery lost bag");
        var saved=p.saveWithoutId(new net.minecraft.nbt.CompoundTag());
        LyaState.data(p).remove("Gear");p.load(saved);
        var reopened=new LyaInventoryMenu(2,p.getInventory(),p,-1);
        h.assertTrue(reopened.slots.get(13).getItem().getCount()==17&&reopened.slots.get(13).getItem().getHoverName().getString().equals("Lyiny poklady"),"Named cargo lost or moved on save/load");
        h.assertTrue(reopened.stance()==LyaGear.AGGRESSIVE,"Stance not persisted");
        LyaState.store(p);h.succeed();
    }
    @GameTest(template="lyacompanion:pet_test")
    public static void stanceAndLight(GameTestHelper h) {
        var p=player(h);adoptAdult(p);LyaState.summon(p);
        var dog=LyaState.active(p);
        var zombie=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());
        zombie.moveTo(dog.getX()+1,dog.getY(),dog.getZ());
        var gear=new LyaGear(p);
        gear.setItem(0,new ItemStack(net.minecraft.world.item.Items.TORCH));
        h.assertTrue(dog.mouthLight()==15,"Torch light incorrect");
        gear.setItem(0,new ItemStack(net.minecraft.world.item.Items.SOUL_TORCH));
        h.assertTrue(dog.mouthLight()==15,"Soul torch light incorrect");
        gear.setItem(0,new ItemStack(net.minecraft.world.item.Items.GLOWSTONE));
        h.assertTrue(dog.mouthLight()>0&&dog.mouthLight()<15,"Normal luminous block light incorrect");
        gear.setItem(0,new ItemStack(net.minecraft.world.item.Items.APPLE));
        h.assertTrue(dog.mouthLight()==0,"Non-light item emits light");
        LyaGear.setStance(p,LyaGear.PEACEFUL);
        dog.setTarget(zombie);
        h.assertTrue(dog.getTarget()==null&&!dog.doHurtTarget(zombie),"Peaceful posture allowed combat");
        LyaGear.setStance(p,LyaGear.NORMAL);
        dog.setTarget(zombie);
        h.assertTrue(dog.getTarget()==zombie,"Normal posture cannot target enemy");
        LyaGear.setStance(p,LyaGear.PEACEFUL);
        h.assertTrue(dog.getTarget()==null,"Peaceful posture did not clear target");
        gear.setItem(0,new ItemStack(net.minecraft.world.item.Items.TORCH));
        dog.setOrderedToSit(true);
        dog.updateLight(h.getLevel());
        BlockPos at=dog.lightPosition();
        h.assertTrue(at!=null&&h.getLevel().getBlockState(at).is(LyaMod.PET_LIGHT.get()),"Portable light block not placed");
        LyaState.store(p);
        h.runAfterDelay(12,()->{
            h.assertTrue(h.getLevel().getBlockState(at).isAir(),"Temporary light left behind after stow");
            h.succeed();
        });
    }
    @GameTest(template="lyacompanion:pet_test")
    public static void companionVitals(GameTestHelper h) {
        var p=player(h);
        adoptAdult(p);LyaState.summon(p);
        LyaPlayerData.charm(p,new ItemStack(LyaMod.CHARM.get()));
        var dog=LyaState.active(p);
        var menu=new LyaInventoryMenu(1,p.getInventory(),p,-1);
        h.assertTrue(menu.health()==24&&menu.food()==20&&menu.xpLevel()==0&&menu.xp()==0&&menu.xpNeeded()==7,"Invalid defaults for older saves");
        h.assertTrue(menu.slots.size()==50&&menu.slots.get(14).y==139+LyaInventoryMenu.HEADER&&menu.slots.get(41).y==197+LyaInventoryMenu.HEADER,"Player slots overlap vital bars");
        for(int i=0;i<119;i++) LyaProgress.activeSecond(p);
        h.assertTrue(menu.food()==20,"Hunger dropped too soon");
        LyaProgress.activeSecond(p);
        h.assertTrue(menu.food()==19,"Hunger did not decrease after active time");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(net.minecraft.world.item.Items.COOKED_CHICKEN,2));
        dog.mobInteract(p,InteractionHand.MAIN_HAND);
        h.assertTrue(menu.food()==20&&p.getItemInHand(InteractionHand.MAIN_HAND).getCount()==1,"Feeding full-health hungry companion failed");
        dog.mobInteract(p,InteractionHand.MAIN_HAND);
        h.assertTrue(p.getItemInHand(InteractionHand.MAIN_HAND).getCount()==1,"Consumed food while full health and full hunger");
        LyaProgress.award(p,5); LyaProgress.award(p,3);
        h.assertTrue(menu.xpLevel()==1&&menu.xp()==2&&menu.xpNeeded()==9,"XP level-up or rollover differs from player curve");
        h.assertTrue(p.experienceLevel==0,"Companion XP changed player XP");
        for(int i=0;i<240;i++) LyaProgress.activeSecond(p);
        dog.setHealth(13);
        LyaState.store(p);
        h.assertTrue(menu.health()==13&&menu.food()==18&&menu.xpLevel()==1&&menu.xp()==2,"Recall lost stored vital values");
        LyaState.summon(p);
        dog=LyaState.active(p);
        LyaState.died(p,dog);dog.discard();
        h.assertTrue(menu.health()==0&&menu.food()==18&&menu.xp()==2,"Recovery lost food or XP");
        LyaState.data(p).putLong("RestUntil",LyaState.now(p)-1);
        p.tickCount=40; LyaState.tick(p); LyaState.summon(p);
        h.assertTrue(menu.health()==24&&menu.food()==18&&menu.xpLevel()==1,"Respawn lost stats");
        var saved=p.saveWithoutId(new net.minecraft.nbt.CompoundTag());
        LyaState.data(p).remove("Food"); LyaState.data(p).remove("ExperienceLevel");LyaState.data(p).remove("ExperienceProgress");
        p.load(saved);
        var reopened=new LyaInventoryMenu(2,p.getInventory(),p,-1);
        h.assertTrue(reopened.food()==18&&reopened.xpLevel()==1&&reopened.xp()==2,"Stats not persisted on save/load");
        // Test higher-level progression and protocol-safe maximum values.
        LyaProgress.award(p,Integer.MAX_VALUE);
        h.assertTrue(reopened.xpLevel()>1000&&reopened.xpNeeded()==120&&reopened.xp()<120,"Uncapped XP progression overflow");
        for(int i=0;i<2500;i++) LyaProgress.activeSecond(p);
        h.assertTrue(reopened.food()==0,"Hunger underflow");
        LyaState.store(p);h.succeed();
    }
    @GameTest(template="lyacompanion:pet_test")
    public static void statusWarnings(GameTestHelper h) {
        var p=player(h);
        adoptAdult(p);LyaState.summon(p);
        var dog=LyaState.active(p);
        h.assertTrue(dog.foodLevel()==20&&dog.hungerWarning()==LyaWarnings.NONE&&dog.healthWarning()==LyaWarnings.NONE,"Healthy dog shows a warning");
        dog.setHealth(13);
        h.assertTrue(dog.healthWarning()==LyaWarnings.NONE,"Health warning above half health");
        dog.setHealth(12);
        h.assertTrue(dog.healthWarning()==LyaWarnings.LOW,"Half health warning missing");
        dog.setHealth(6);
        h.assertTrue(dog.healthWarning()==LyaWarnings.CRITICAL,"Quarter health critical warning missing");
        for(int i=0;i<9*LyaProgress.HUNGER_SECONDS;i++) LyaProgress.activeSecond(p);
        h.assertTrue(dog.foodLevel()==11&&dog.hungerWarning()==LyaWarnings.NONE,"Food warning above half hunger");
        for(int i=0;i<LyaProgress.HUNGER_SECONDS;i++) LyaProgress.activeSecond(p);
        h.assertTrue(dog.foodLevel()==10&&dog.hungerWarning()==LyaWarnings.LOW,"Hunger warning missing or entity value not synced");
        for(int i=0;i<6*LyaProgress.HUNGER_SECONDS;i++) LyaProgress.activeSecond(p);
        h.assertTrue(dog.foodLevel()==4&&dog.hungerWarning()==LyaWarnings.CRITICAL&&dog.healthWarning()==LyaWarnings.CRITICAL,"Both critical warnings should coexist");
        LyaState.store(p);LyaState.summon(p);
        dog=LyaState.active(p);
        h.assertTrue(dog.foodLevel()==4&&dog.healthWarning()==LyaWarnings.CRITICAL&&dog.hungerWarning()==LyaWarnings.CRITICAL,"Recall lost warning state");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(net.minecraft.world.item.Items.COOKED_CHICKEN,4));
        dog.mobInteract(p,InteractionHand.MAIN_HAND);
        h.assertTrue(dog.foodLevel()==8&&dog.hungerWarning()==LyaWarnings.LOW&&dog.healthWarning()==LyaWarnings.LOW,"First food did not update warnings");
        dog.mobInteract(p,InteractionHand.MAIN_HAND);
        h.assertTrue(dog.foodLevel()==12&&dog.hungerWarning()==LyaWarnings.NONE&&dog.healthWarning()==LyaWarnings.NONE,"Recovered dog still shows warning");
        dog.setHealth(0);
        h.assertTrue(dog.healthWarning()==LyaWarnings.NONE,"Dead dog should not show health warning");
        LyaState.store(p); h.succeed();
    }
    @GameTest(template="lyacompanion:pet_test")
    public static void ownerProtectionAndCollision(GameTestHelper h) {
        var p=player(h);var other=player(h);
        adoptAdult(p);LyaState.summon(p);
        var dog=LyaState.active(p);
        dog.setPos(p.getX()+.2,p.getY(),p.getZ());
        p.setDeltaMovement(Vec3.ZERO);dog.setDeltaMovement(Vec3.ZERO);
        dog.push(p);dog.doPush(p);
        h.assertTrue(dog.getDeltaMovement().lengthSqr()==0&&p.getDeltaMovement().lengthSqr()==0&&!dog.canCollideWith(p),"Owner and companion pushed each other");
        other.setPos(p.getX()+.3,p.getY(),p.getZ());
        other.setDeltaMovement(Vec3.ZERO);
        dog.push(other);dog.doPush(other);
        h.assertTrue(dog.getDeltaMovement().lengthSqr()==0&&other.getDeltaMovement().lengthSqr()==0,"Other player collided with companion");
        var zombie=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());
        zombie.setPos(p.getX()+.6,p.getY(),p.getZ());
        zombie.setDeltaMovement(Vec3.ZERO);
        dog.push(zombie);
        h.assertTrue(dog.getDeltaMovement().lengthSqr()>0&&zombie.getDeltaMovement().lengthSqr()>0&&!dog.noPhysics,"Mob collision or block physics disabled");
        dog.setOrderedToSit(true);
        var source=h.getLevel().damageSources().playerAttack(p);
        h.assertTrue(!dog.hurt(source,9)&&dog.getHealth()==24&&dog.isOrderedToSit(),"Owner melee hurt or unsat pet");
        var arrow=net.minecraft.world.entity.EntityType.ARROW.create(h.getLevel());
        arrow.setOwner(p);
        h.assertTrue(!dog.hurt(h.getLevel().damageSources().arrow(arrow,p),5)&&dog.getHealth()==24,"Owner arrow damaged pet");
        h.assertTrue(dog.hurt(h.getLevel().damageSources().playerAttack(other),4)&&dog.getHealth()<24,"Protection improperly extended to other player");
        dog.invulnerableTime=0;
        float hp=dog.getHealth();
        h.assertTrue(dog.hurt(h.getLevel().damageSources().generic(),2)&&dog.getHealth()<hp,"Environmental damage disabled");
        LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void idleRestAndSniff(GameTestHelper h) {
        var tracker=new LyaIdleTracker();
        Vec3 point=new Vec3(4,4,4);
        tracker.observe(point,0,0,0,false);
        for(int i=0;i<599;i++) h.assertTrue(!tracker.observe(point,0,0,0,false),"Idle began before 30 seconds");
        h.assertTrue(tracker.observe(point,0,0,0,false),"Idle did not begin at 30 seconds");
        h.assertTrue(!tracker.observe(point,10,0,0,false),"Camera movement did not wake companion");
        for(int i=0;i<600;i++) tracker.observe(point,10,0,0,false);
        h.assertTrue(tracker.ready()&&!tracker.observe(point,10,0,1,false),"Interaction did not end idle state");

        var p=player(h);adoptAdult(p);LyaState.summon(p);
        var dog=LyaState.active(p);
        dog.setPos(p.getX()+1,p.getY(),p.getZ());
        dog.setOnGround(true);
        for(int i=0;i<=600;i++) dog.observeIdle(p);
        var goal=dog.idleGoal();
        h.assertTrue(goal!=null&&goal.canUse(),"Idle goal not available near stationary owner");
        goal.start();
        h.assertTrue(dog.idlePose()==LyaEntity.IDLE_REST&&!dog.isOrderedToSit(),"Relaxation permanently changed sit command");
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.REST),"Natural rest did not award advancement");
        for(int i=0;i<245&&dog.idlePose()!=LyaEntity.IDLE_STRETCH;i++) goal.tick();
        h.assertTrue(dog.idlePose()==LyaEntity.IDLE_STRETCH,"Rest did not transition to stretch");
        for(int i=0;i<45&&dog.idlePose()!=LyaEntity.IDLE_SNIFF;i++)goal.tick();
        h.assertTrue(dog.idlePose()==LyaEntity.IDLE_SNIFF,"Stretch did not transition to sniff");
        for(int i=0;i<185&&dog.idlePose()!=LyaEntity.IDLE_TILT;i++)goal.tick();
        h.assertTrue(dog.idlePose()==LyaEntity.IDLE_TILT,"Sniff did not transition to tilt");
        var path=dog.getNavigation().getPath();
        if(path!=null) h.assertTrue(p.distanceToSqr(Vec3.atBottomCenterOf(path.getTarget()))<=9,"Sniff target too far from owner");
        p.setPos(p.getX()+.2,p.getY(),p.getZ());
        dog.observeIdle(p);
        h.assertTrue(dog.idlePose()==LyaEntity.IDLE_NONE&&!goal.canContinueToUse()&&dog.getNavigation().isDone(),"Moving owner did not interrupt idle");
        goal.stop();
        for(int i=0;i<601;i++) dog.observeIdle(p);
        h.assertTrue(goal.canUse(),"Could not relax again");
        goal.start();
        var zombie=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());
        dog.setTarget(zombie);
        h.assertTrue(dog.idlePose()==LyaEntity.IDLE_NONE&&!goal.canContinueToUse()&&dog.getTarget()==zombie,"Combat did not interrupt relaxation");
        goal.stop();dog.setTarget(null);
        dog.setOrderedToSit(true);
        for(int i=0;i<=600;i++) dog.observeIdle(p);
        h.assertTrue(!goal.canUse()&&dog.isOrderedToSit(),"Idle ignored explicit sit command");
        LyaState.store(p);h.succeed();
    }
    @GameTest(template="lyacompanion:pet_test")
    public static void skillProgressionAndPrestige(GameTestHelper h) {
        var p=player(h);adoptAdult(p);LyaState.summon(p);
        var dog=LyaState.active(p);
        var skillMenu=new LyaSkillsMenu(1,p.getInventory());
        h.assertTrue(!skillMenu.stillValid(p)&&!skillMenu.clickMenuButton(p,LyaSkillsMenu.BUY_FIRST),"Unauthorized purchase");
        LyaPlayerData.charm(p,new ItemStack(LyaMod.CHARM.get()));
        h.assertTrue(skillMenu.stillValid(p)&&skillMenu.slots.isEmpty()&&!skillMenu.clickMenuButton(p,LyaSkillsMenu.BUY_FIRST),"Free or non-slot menu purchase");
        h.assertTrue(LyaProgress.required(0)==7&&LyaProgress.required(56)==119&&LyaProgress.required(57)==120&&LyaProgress.required(100000)==120,"XP curve");
        LyaProgress.award(p,7);
        h.assertTrue(skillMenu.level()==1&&skillMenu.freePoints()==1,"Level point not earned");
        int healthId=LyaSkillsMenu.BUY_FIRST+LyaSkill.HEALTH.ordinal();
        h.assertTrue(skillMenu.clickMenuButton(p,healthId)&&skillMenu.rank(LyaSkill.HEALTH)==1&&skillMenu.freePoints()==0&&dog.getMaxHealth()==28&&dog.getHealth()==28,"Rank one HP");
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.SKILL)&&!LyaAdvancements.has(p,LyaAdvancements.Milestone.MAX_SKILL),"First skill milestone");
        h.assertTrue(!skillMenu.clickMenuButton(p,healthId)&&skillMenu.rank(LyaSkill.HEALTH)==1,"Bought higher rank without points");
        LyaProgress.award(p,9+11);
        h.assertTrue(skillMenu.clickMenuButton(p,healthId)&&skillMenu.spent()==3&&dog.getMaxHealth()==32,"Rank two cost");
        LyaProgress.award(p,13+15+17);
        h.assertTrue(skillMenu.clickMenuButton(p,healthId)&&skillMenu.spent()==6&&dog.getMaxHealth()==36&&!skillMenu.clickMenuButton(p,healthId),"Rank three cost or overflow");
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.MAX_SKILL),"Max skill milestone");
        var data=LyaState.data(p);
        data.putLong("ExperienceLevel",96);data.putInt("ExperienceProgress",0);
        h.assertTrue(!skillMenu.clickMenuButton(p,LyaSkillsMenu.MASTER_FIRST),"Mastery unlocked before full tree");
        for(LyaSkill sk:LyaSkill.values())if(sk!=LyaSkill.HEALTH)for(int r=0;r<3;r++)h.assertTrue(skillMenu.clickMenuButton(p,LyaSkillsMenu.BUY_FIRST+sk.ordinal()),"Could not buy rank "+sk);
        h.assertTrue(skillMenu.complete()&&skillMenu.spent()==96&&skillMenu.freePoints()==0&&skillMenu.prestige()==0,"Base tree cost incorrect");
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.TREE)&&LyaAdvancements.has(p,LyaAdvancements.Milestone.LEVEL_25)&&!LyaAdvancements.has(p,LyaAdvancements.Milestone.PRESTIGE),"Skill tree milestones");
        h.assertTrue(dog.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)==8&&dog.rareChance()==20&&dog.searchRadius()==24&&LyaSkills.restSeconds(p)==15,"Skill effects not applied");
        LyaProgress.award(p,1200);
        h.assertTrue(skillMenu.level()==106&&skillMenu.prestigePoints()==1,"First prestige threshold");
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.PRESTIGE),"Prestige milestone missing");
        h.assertTrue(skillMenu.clickMenuButton(p,LyaSkillsMenu.MASTER_FIRST+LyaMastery.TRACKER.ordinal())&&dog.searchRadius()==32&&dog.rareChance()==25,"Tracker mastery not applied");
        h.assertTrue(!skillMenu.clickMenuButton(p,LyaSkillsMenu.MASTER_FIRST+LyaMastery.TRACKER.ordinal())&&!skillMenu.clickMenuButton(p,LyaSkillsMenu.MASTER_FIRST),"Double purchase");
        LyaProgress.award(p,1200);
        h.assertTrue(skillMenu.clickMenuButton(p,LyaSkillsMenu.MASTER_FIRST+LyaMastery.SECOND_CHANCE.ordinal()),"Second prestige purchase");
        dog.setHealth(0);
        h.assertTrue(LyaSkills.secondChance(p,dog,h.getLevel().damageSources().generic())&&dog.getHealth()==2,"Mastery failed to save lethal hit");
        h.assertTrue(!LyaSkills.secondChance(p,dog,h.getLevel().damageSources().generic()),"Second chance cooldown bypass");
        LyaState.store(p);LyaState.summon(p);
        dog=LyaState.active(p);
        h.assertTrue(dog.getMaxHealth()==36&&dog.getHealth()==2&&dog.searchRadius()==32,"Recall lost skills or health");
        LyaState.died(p,dog);dog.discard();
        h.assertTrue(data.getLong("RestUntil")-LyaState.now(p)==300,"Rank three recovery timing");
        var saved=p.saveWithoutId(new net.minecraft.nbt.CompoundTag());
        data.remove("Skills");data.remove("Masteries");p.load(saved);
        var reopened=new LyaSkillsMenu(2,p.getInventory());
        h.assertTrue(reopened.spent()==96&&reopened.learned(LyaMastery.TRACKER)&&reopened.learned(LyaMastery.SECOND_CHANCE)&&reopened.level()==116,"Saved ranks/masteries lost");
        h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void xpCurveAndSupport(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaState.summon(p);var dog=LyaState.active(p);
        // All 4 owner buffs are locked by default.
        p.setHealth(10);dog.applySupport(p,LyaState.now(p));
        h.assertTrue(p.getHealth()==10&&!p.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED)&&!p.hasEffect(net.minecraft.world.effect.MobEffects.LUCK)&&!p.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE),"Unlearned buff active");
        LyaProgress.award(p,8271);
        h.assertTrue(LyaProgress.level(p)==96&&LyaProgress.experience(p)==0,"96-level XP total mismatch");
        LyaPlayerData.charm(p,new ItemStack(LyaMod.CHARM.get()));
        var m=new LyaSkillsMenu(3,p.getInventory());
        h.assertTrue(m.clickMenuButton(p,LyaSkillsMenu.BUY_FIRST+LyaSkill.HEAL.ordinal()),"Cannot unlock healing");
        dog.applySupport(p,LyaState.now(p));
        h.assertTrue(p.getHealth()==12,"Rank one heal not applied");
        dog.applySupport(p,LyaState.now(p));
        h.assertTrue(p.getHealth()==12,"Heal repeated before cooldown");
        for(LyaSkill s:new LyaSkill[]{LyaSkill.SPEED,LyaSkill.LUCK,LyaSkill.RESIST})h.assertTrue(m.clickMenuButton(p,LyaSkillsMenu.BUY_FIRST+s.ordinal()),"Cannot unlock buff");
        dog.applySupport(p,LyaState.now(p));
        h.assertTrue(p.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED)&&p.hasEffect(net.minecraft.world.effect.MobEffects.LUCK)&&p.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE),"Unlocked effects absent");
        int xp=LyaProgress.experience(p);
        h.assertTrue(LyaProgress.activity(p,"Test",1,120)&&!LyaProgress.activity(p,"Test",1,120),"Cooldown not persisted");
        for(int i=0;i<100;i++)LyaProgress.walking(p,1);
        LyaProgress.walking(p,100);
        h.assertTrue(LyaProgress.experience(p)==xp+2,"Walking or command rewards incorrect");
        var mob=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());
        dog.recordRecentHit(mob,LyaState.now(p));
        mob.setHealth(0);
        h.assertTrue(dog.rewardAssist(p,mob)&&!dog.rewardAssist(p,mob)&&LyaProgress.experience(p)==xp+4,"Assist reward duplicated or missing");
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.TEAM),"Actual assist did not award milestone");
        var old=player(h);adoptAdult(old);var data=LyaState.data(old);
        data.putInt("ExperienceLevel",50);data.putInt("ExperienceProgress",146);data.remove("SkillProgressVersion");
        h.assertTrue(LyaProgress.level(old)==50&&LyaProgress.experience(old)==53,"Old level or partial XP not migrated");
        LyaProgress.award(old,Integer.MAX_VALUE);
        var high=new LyaSkillsMenu(4,old.getInventory());
        h.assertTrue(high.level()>100000&&high.xpNeeded()==120&&high.xp()<120,"Level sync truncation or arbitrary cap");
        LyaState.store(p);h.succeed();
    }

    private static BlockPos testPos(GameTestHelper h,int x,int y,int z){return h.absolutePos(new BlockPos(x,y,z));}
    private static void placeHome(GameTestHelper h,BlockPos bed,BlockPos food,BlockPos water){
        h.getLevel().setBlockAndUpdate(bed,LyaMod.PET_BED.get().defaultBlockState());
        h.getLevel().setBlockAndUpdate(food,PetBowlBlock.filled(LyaMod.PET_BOWL.get().defaultBlockState(),PetBowlBlock.Content.FOOD,4));
        h.getLevel().setBlockAndUpdate(water,PetBowlBlock.filled(LyaMod.PET_BOWL.get().defaultBlockState(),PetBowlBlock.Content.WATER,4));
    }
    @GameTest(template="lyacompanion:pet_test")
    public static void survivalHome(GameTestHelper h){
        var p=player(h);var l=h.getLevel();var hand=InteractionHand.MAIN_HAND;
        BlockPos bed=testPos(h,1,1,1),food=testPos(h,1,1,2),water=testPos(h,2,1,1);
        l.setBlockAndUpdate(bed,LyaMod.PET_BED.get().defaultBlockState());
        p.setItemInHand(hand,new ItemStack(LyaMod.DORMANT_CHARM.get()));
        h.assertTrue(!LyaHome.activate(p,l,bed,hand)&&LyaState.status(p)==LyaState.NONE,"Adopted without bowls");
        l.setBlockAndUpdate(food,PetBowlBlock.filled(LyaMod.PET_BOWL.get().defaultBlockState(),PetBowlBlock.Content.FOOD,4));
        h.assertTrue(!LyaHome.activate(p,l,bed,hand),"Adopted without water");
        // Water outside the agreed radius does not count.
        BlockPos far=testPos(h,4,1,1);
        l.setBlockAndUpdate(far,PetBowlBlock.filled(LyaMod.PET_BOWL.get().defaultBlockState(),PetBowlBlock.Content.WATER,4));
        h.assertTrue(!LyaHome.activate(p,l,bed,hand),"Distant water counted");
        l.setBlockAndUpdate(water,PetBowlBlock.filled(LyaMod.PET_BOWL.get().defaultBlockState(),PetBowlBlock.Content.WATER,4));
        l.setBlockAndUpdate(bed.above(),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        h.assertTrue(!LyaHome.activate(p,l,bed,hand)&&LyaState.status(p)==LyaState.NONE,"Adopted into blocked space");
        l.setBlockAndUpdate(bed.above(),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        var hit=new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(bed),net.minecraft.core.Direction.UP,bed,false);
        LyaMod.PET_BED.get().useItemOn(p.getItemInHand(hand),l.getBlockState(bed),l,bed,p,hand,hit);
        ItemStack charm=p.getItemInHand(hand);
        var dog=LyaState.active(p);
        h.assertTrue(dog!=null&&dog.blockPosition().equals(bed)&&p.getUUID().equals(dog.getOwnerUUID())&&dog.ageStage()==LyaAge.PUPPY&&dog.getHealth()==12,"Puppy Lya did not emerge from bed");
        h.assertTrue(charm.is(LyaMod.CHARM.get())&&LyaCharmBinding.valid(p,charm),"Activated charm invalid");
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.ROOT)&&LyaAdvancements.has(p,LyaAdvancements.Milestone.HOME),"Adoption milestones missing");
        h.assertTrue(bed.equals(LyaState.homeIn(p,l)),"Adoption did not bind home");
        h.assertTrue(LyaProgress.level(p)==0&&LyaProgress.food(p)==20,"First pet had wrong progress");
        h.assertTrue(l.getBlockState(food).getValue(PetBowlBlock.PORTIONS)==4&&l.getBlockState(water).getValue(PetBowlBlock.PORTIONS)==4,"Activation consumed bowl supplies");
        var stranger=player(h);stranger.setItemInHand(hand,new ItemStack(LyaMod.DORMANT_CHARM.get()));
        h.assertTrue(!LyaHome.activate(stranger,l,bed,hand)&&LyaState.status(stranger)==LyaState.NONE,"Another player stole registered home");
        LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void bowlFillAndConsume(GameTestHelper h){
        var p=player(h);var l=h.getLevel();var hand=InteractionHand.MAIN_HAND;
        BlockPos bowl=testPos(h,1,1,1);
        l.setBlockAndUpdate(bowl,LyaMod.PET_BOWL.get().defaultBlockState());
        p.setItemInHand(hand,new ItemStack(net.minecraft.world.item.Items.COOKED_CHICKEN,5));
        for(int i=1;i<=4;i++)h.assertTrue(PetBowlBlock.fill(p,l,bowl,hand),"Food fill "+i+" failed");
        h.assertTrue(p.getItemInHand(hand).getCount()==1,"Food portions not conserved");
        h.assertTrue(!PetBowlBlock.fill(p,l,bowl,hand)&&p.getItemInHand(hand).getCount()==1,"Full bowl consumed extra food");
        var water=net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION,net.minecraft.world.item.alchemy.Potions.WATER);
        p.setItemInHand(hand,water);
        h.assertTrue(!PetBowlBlock.fill(p,l,bowl,hand)&&p.getItemInHand(hand).is(net.minecraft.world.item.Items.POTION),"Mixed bowl lost water");
        for(int i=0;i<4;i++)h.assertTrue(PetBowlBlock.consume(l,bowl,PetBowlBlock.Content.FOOD),"Could not consume food "+i);
        h.assertTrue(PetBowlBlock.content(l.getBlockState(bowl))==PetBowlBlock.Content.EMPTY&&!PetBowlBlock.consume(l,bowl,PetBowlBlock.Content.FOOD),"Empty bowl still food");
        h.assertTrue(PetBowlBlock.fill(p,l,bowl,hand)&&p.getItemInHand(hand).is(net.minecraft.world.item.Items.GLASS_BOTTLE),"Filling water did not return bottle");
        h.assertTrue(l.getBlockState(bowl).getValue(PetBowlBlock.PORTIONS)==1,"Wrong water portion");
        p.setItemInHand(hand,net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION,net.minecraft.world.item.alchemy.Potions.HEALING));
        h.assertTrue(!PetBowlBlock.fill(p,l,bowl,hand),"Non-water potion accepted");
        h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void homeBowlHealing(GameTestHelper h){
        var p=player(h);var l=h.getLevel();var hand=InteractionHand.MAIN_HAND;
        BlockPos bed=testPos(h,1,1,1),food=testPos(h,1,1,2),water=testPos(h,2,1,1);
        placeHome(h,bed,food,water);
        p.setItemInHand(hand,new ItemStack(LyaMod.DORMANT_CHARM.get()));
        h.assertTrue(LyaHome.activate(p,l,bed,hand),"Could not adopt");
        LyaState.data(p).remove(LyaGrowth.STAGE);LyaGear.sync(p);
        var dog=LyaState.active(p);p.setPos(bed.getX()+.5,bed.getY()+.3125,bed.getZ()+.5);
        dog.setPos(food.getX()+.5,food.getY()+.25,food.getZ()+.5);
        LyaState.data(p).putInt("Food",10);dog.setHealth(10);
        h.assertTrue(LyaBowlGoal.drinkOrEat(dog,p,l,food,PetBowlBlock.Content.FOOD),"Dog did not eat");
        h.assertTrue(dog.getHealth()==15&&LyaProgress.food(p)==14&&l.getBlockState(food).getValue(PetBowlBlock.PORTIONS)==3,"Food effect or accounting incorrect");
        h.assertTrue(!LyaBowlGoal.drinkOrEat(dog,p,l,food,PetBowlBlock.Content.FOOD),"Bypassed feeding cooldown");
        LyaState.data(p).putLong("NextBowlUse",0);
        dog.setPos(water.getX()+.5,water.getY()+.25,water.getZ()+.5);
        h.assertTrue(LyaBowlGoal.drinkOrEat(dog,p,l,water,PetBowlBlock.Content.WATER),"Dog did not drink");
        h.assertTrue(dog.getHealth()==17&&LyaProgress.food(p)==14&&l.getBlockState(water).getValue(PetBowlBlock.PORTIONS)==3,"Water effect or accounting incorrect");
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.FEED)&&LyaAdvancements.has(p,LyaAdvancements.Milestone.DRINK),"Bowl care milestones missing");
        LyaState.data(p).putLong("NextBowlUse",0);dog.setHealth(dog.getMaxHealth());LyaState.data(p).putInt("Food",20);
        h.assertTrue(!LyaBowlGoal.drinkOrEat(dog,p,l,water,PetBowlBlock.Content.WATER),"Healthy dog wasted water");
        dog.setHealth(12);dog.setOrderedToSit(true);
        h.assertTrue(!LyaBowlGoal.drinkOrEat(dog,p,l,water,PetBowlBlock.Content.WATER),"Dog ignored sit command");
        dog.setOrderedToSit(false);dog.setInSittingPose(false);
        LyaState.data(p).putInt("Food",14);dog.setHealth(12);
        dog.setPos(food.getX()+.5,food.getY()+.25,food.getZ()+.5);
        for(int i=0;i<620;i++)dog.observeIdle(p);
        var goal=new LyaBowlGoal(dog);
        h.assertTrue(goal.canUse(),"Idle goal failed to choose nearby food");
        goal.start();goal.tick();goal.stop();
        h.assertTrue(LyaProgress.food(p)==18&&dog.getHealth()==17&&l.getBlockState(food).getValue(PetBowlBlock.PORTIONS)==2,"Idle goal did not consume its selected portion");
        LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void charmRenewal(GameTestHelper h){
        var p=player(h);var l=h.getLevel();var hand=InteractionHand.MAIN_HAND;
        BlockPos bed=testPos(h,1,1,1),food=testPos(h,1,1,2),water=testPos(h,2,1,1);
        placeHome(h,bed,food,water);
        p.setItemInHand(hand,new ItemStack(LyaMod.DORMANT_CHARM.get()));
        h.assertTrue(LyaHome.activate(p,l,bed,hand),"Initial activation failed");
        ItemStack old=p.getItemInHand(hand).copy();
        var dog=LyaState.active(p);var uuid=dog.getUUID();
        LyaProgress.award(p,42);long level=LyaProgress.level(p);int xp=LyaProgress.experience(p);
        LyaState.data(p).putInt("Food",11);
        p.setItemInHand(hand,new ItemStack(LyaMod.DORMANT_CHARM.get()));
        h.assertTrue(LyaHome.activate(p,l,bed,hand),"Replacement failed");
        ItemStack fresh=p.getItemInHand(hand);
        h.assertTrue(LyaCharmBinding.valid(p,fresh)&&!LyaCharmBinding.valid(p,old),"Old charm retained access");
        h.assertTrue(LyaState.active(p).getUUID().equals(uuid)&&LyaProgress.level(p)==level&&LyaProgress.experience(p)==xp&&LyaProgress.food(p)==11,"Replacement reset or duplicated dog");
        LyaPlayerData.charm(p,old);
        h.assertTrue(!LyaInventoryMenu.canOpen(p),"Invalid charm still opened inventory");
        LyaPlayerData.charm(p,fresh);
        h.assertTrue(LyaInventoryMenu.canOpen(p),"Fresh charm cannot open inventory");
        var stranger=player(h);adoptAdult(stranger);
        h.assertTrue(!LyaCharmBinding.valid(stranger,fresh),"Another owner used bound charm");
        var saved=p.saveWithoutId(new net.minecraft.nbt.CompoundTag());p.load(saved);
        h.assertTrue(LyaCharmBinding.valid(p,LyaPlayerData.charm(p))&&!LyaCharmBinding.valid(p,old),"Token stale after save/load");
        LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void legacyCharmMigration(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaProgress.award(p,18);
        long level=LyaProgress.level(p);int xp=LyaProgress.experience(p);
        var old=new ItemStack(LyaMod.CHARM.get());
        LyaPlayerData.charm(p,old);
        var equipped=LyaPlayerData.charm(p);
        h.assertTrue(LyaInventoryMenu.canOpen(p)&&LyaCharmBinding.valid(p,equipped),"Legacy charm did not migrate");
        h.assertTrue(LyaProgress.level(p)==level&&LyaProgress.experience(p)==xp,"Legacy progress changed");
        h.assertTrue(!LyaCharmBinding.valid(p,new ItemStack(LyaMod.CHARM.get())),"An unbound replacement bypassed recipe");
        h.succeed();
    }

    /** NeoForge's FakePlayerAdvancements intentionally ignores awards and recipe listeners.
     * Use an unconnected real ServerPlayer for native advancement API checks. */
    private static ServerPlayer nativeAdvancementPlayer(GameTestHelper h){
        var level=h.getLevel();
        var p=new ServerPlayer(level.getServer(),level,new GameProfile(UUID.randomUUID(),"LyaAdvTest"),
                net.minecraft.server.level.ClientInformation.createDefault()){
            @Override public void displayClientMessage(net.minecraft.network.chat.Component message,boolean overlay){}
        };
        Vec3 pos=Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3,1,3)));
        p.setPos(pos.x,pos.y,pos.z);
        return p;
    }
    private static net.minecraft.advancements.AdvancementHolder advancement(GameTestHelper h,LyaAdvancements.Milestone m){
        return h.getLevel().getServer().getAdvancements().get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(LyaMod.ID,m.id));
    }
    @GameTest(template="lyacompanion:pet_test")
    public static void advancementDefinitions(GameTestHelper h){
        h.assertTrue(LyaAdvancements.Milestone.values().length==21,"Wrong advancement count");
        var root=advancement(h,LyaAdvancements.Milestone.ROOT);
        h.assertTrue(root!=null&&root.value().parent().isEmpty()&&root.value().display().isPresent(),"Missing native tab root");
        h.assertTrue(root.value().criteria().containsKey("crafted")&&root.value().criteria().containsKey("earned"),"Crafted root criterion missing");
        var crafted=root.value().criteria().get("crafted").triggerInstance();
        h.assertTrue(crafted instanceof net.minecraft.advancements.critereon.RecipeCraftedTrigger.TriggerInstance recipe
            &&recipe.recipeId().equals(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"dormant_charm")),"Root tied to wrong recipe");
        var crafter=nativeAdvancementPlayer(h);
        net.minecraft.advancements.CriteriaTriggers.RECIPE_CRAFTED.trigger(crafter,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(LyaMod.ID,"dormant_charm"),java.util.List.of());
        h.assertTrue(crafter.getAdvancements().getOrStartProgress(root).isDone(),"Native recipe-crafted advancement did not unlock");
        crafter.getAdvancements().stopListening();
        var home=advancement(h,LyaAdvancements.Milestone.HOME);
        h.assertTrue(home.value().criteria().containsKey("adopted")&&home.value().parent().orElseThrow().equals(root.id()),"Existing home identity changed");
        int customCount=0,count=0;
        for(var m:LyaAdvancements.Milestone.values()){
            var a=advancement(h,m);
            h.assertTrue(a!=null&&a.value().display().isPresent()&&a.value().criteria().containsKey(m.criterion()),"Missing advancement "+m.id);
            var custom=a.value().display().get().getIcon().get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA);
            if(custom!=null){
                h.assertTrue(custom.value()>=22000&&a.value().display().get().getIcon().is(LyaMod.CHARM.get()),"Invalid custom icon "+m.id);customCount++;
            }
            var parent=a.value().parent();
            while(parent.isPresent()){
                var ancestor=h.getLevel().getServer().getAdvancements().get(parent.get());
                h.assertTrue(ancestor!=null&&ancestor.id().getNamespace().equals(LyaMod.ID),"Invalid parent");
                parent=ancestor.value().parent();
            }
            count++;
        }
        h.assertTrue(count==21&&customCount==14,"Invalid tree or icon count");
        LyaAdvancementLayout.apply(h.getLevel().getServer());
        var care=advancement(h,LyaAdvancements.Milestone.FEED).value().display().get();
        var explore=advancement(h,LyaAdvancements.Milestone.WALK).value().display().get();
        var combat=advancement(h,LyaAdvancements.Milestone.KILL).value().display().get();
        var skills=advancement(h,LyaAdvancements.Milestone.SKILL).value().display().get();
        var legend=advancement(h,LyaAdvancements.Milestone.MASTERIES).value().display().get();
        h.assertTrue(care.getX()==2&&care.getY()==0&&explore.getY()==1&&combat.getY()==2&&skills.getY()==3&&legend.getX()==7&&legend.getY()==3,"Approved layout was not applied");
        var teen=advancement(h,LyaAdvancements.Milestone.GROWN_TEEN);var adult=advancement(h,LyaAdvancements.Milestone.GROWN_ADULT);
        h.assertTrue(teen.value().parent().orElseThrow().equals(home.id())&&adult.value().parent().orElseThrow().equals(teen.id())
            &&teen.value().display().get().getY()==4&&adult.value().display().get().getX()==3,"Growth branch missing or moved old nodes");
        h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void adventureAdvancements(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaState.summon(p);var dog=LyaState.active(p);
        LyaAdvancements.tick(p);
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.ROOT)&&LyaAdvancements.has(p,LyaAdvancements.Milestone.HOME),"Existing owner did not get root");
        h.assertTrue(!LyaAdvancements.has(p,LyaAdvancements.Milestone.WALK),"Migration invented walk history");
        LyaProgress.walking(p,100);
        for(int i=0;i<499;i++)LyaProgress.walking(p,2);
        LyaProgress.walking(p,1);
        h.assertTrue(LyaAdvancements.distance(p)==999&&!LyaAdvancements.has(p,LyaAdvancements.Milestone.WALK),"Walk unlocked too soon");
        LyaProgress.walking(p,1);
        h.assertTrue(LyaAdvancements.distance(p)==1000&&LyaAdvancements.has(p,LyaAdvancements.Milestone.WALK),"1000-block milestone missing");
        dog.deliverTreasure(p,new ItemStack(net.minecraft.world.item.Items.COOKED_CHICKEN));
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.TREASURE)&&!LyaAdvancements.has(p,LyaAdvancements.Milestone.RARE),"Ordinary treasure incorrectly rare");
        dog.deliverTreasure(p,new ItemStack(net.minecraft.world.item.Items.DIAMOND));
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.RARE),"Rare treasure milestone missing");
        BlockPos discovery=testPos(h,1,1,1);var pos=Vec3.atCenterOf(discovery);
        dog.setPos(pos.x,pos.y,pos.z);
        p.setPos(pos.x+9,pos.y,pos.z);
        LyaAdvancements.guided(p,dog,discovery);
        LyaAdvancements.tick(p);
        h.assertTrue(!LyaAdvancements.has(p,LyaAdvancements.Milestone.GUIDE),"Awarded before owner arrived");
        p.setPos(pos.x+2,pos.y,pos.z);
        LyaAdvancements.tick(p);
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.GUIDE),"Arrival did not award guide");
        LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void combatAdvancements(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaState.summon(p);var dog=LyaState.active(p);
        var cow=net.minecraft.world.entity.EntityType.COW.create(h.getLevel());cow.setHealth(0);
        LyaAdvancements.combatHit(p,dog,cow,true,false,true);
        h.assertTrue(!LyaAdvancements.has(p,LyaAdvancements.Milestone.KILL)&&!LyaAdvancements.has(p,LyaAdvancements.Milestone.TEAM),"Passive animal awarded combat milestone");
        var zombie=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());
        var other=player(h);adoptAdult(other);
        LyaAdvancements.combatHit(other,dog,zombie,false,true,false);
        h.assertTrue(!LyaAdvancements.has(other,LyaAdvancements.Milestone.DEFEND),"Foreign dog awarded combat milestone");
        LyaAdvancements.combatHit(p,dog,zombie,false,true,false);
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.DEFEND)&&!LyaAdvancements.has(p,LyaAdvancements.Milestone.KILL),"Defensive hit confused with a kill");
        zombie.setHealth(0);
        LyaAdvancements.combatHit(p,dog,zombie,true,true,true);
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.KILL)&&LyaAdvancements.has(p,LyaAdvancements.Milestone.TEAM),"Joint hostile kill not recorded");
        LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void advancementMigration(GameTestHelper h){
        var p=player(h);adoptAdult(p);
        var d=LyaState.data(p);
        d.putInt("SkillProgressVersion",1);d.putLong("ExperienceLevel",136);d.putInt("ExperienceProgress",22);
        for(var skill:LyaSkill.values())LyaSkills.ranks(p).putInt(skill.key(),3);
        d.putInt("Masteries",15);d.putLong("XpCooldown_Feed",1);d.putLong("XpCooldown_Defense",1);
        LyaAdvancements.tick(p);
        for(var m:new LyaAdvancements.Milestone[]{LyaAdvancements.Milestone.ROOT,LyaAdvancements.Milestone.HOME,
                LyaAdvancements.Milestone.SKILL,LyaAdvancements.Milestone.MAX_SKILL,LyaAdvancements.Milestone.LEVEL_25,
                LyaAdvancements.Milestone.TREE,LyaAdvancements.Milestone.PRESTIGE,LyaAdvancements.Milestone.MASTERIES,
                LyaAdvancements.Milestone.FEED,LyaAdvancements.Milestone.DEFEND}){
            h.assertTrue(LyaAdvancements.has(p,m),"Could not migrate proven milestone "+m.id);
        }
        for(var m:new LyaAdvancements.Milestone[]{LyaAdvancements.Milestone.DRINK,LyaAdvancements.Milestone.WALK,LyaAdvancements.Milestone.RETURN,
                LyaAdvancements.Milestone.GUIDE,LyaAdvancements.Milestone.REST,LyaAdvancements.Milestone.TREASURE,LyaAdvancements.Milestone.RARE,
                LyaAdvancements.Milestone.KILL,LyaAdvancements.Milestone.TEAM})h.assertTrue(!LyaAdvancements.has(p,m),"Invented historical event "+m.id);
        h.assertTrue(LyaProgress.level(p)==136&&LyaProgress.experience(p)==22&&LyaSkills.masterMask(p)==15,"Migration reset old progression");
        var nativePlayer=nativeAdvancementPlayer(h);
        LyaState.copyOnClone(p,nativePlayer);
        LyaAdvancements.tick(nativePlayer);
        h.assertTrue(nativePlayer.getAdvancements().getOrStartProgress(advancement(h,LyaAdvancements.Milestone.HOME)).isDone()
            &&nativePlayer.getAdvancements().getOrStartProgress(advancement(h,LyaAdvancements.Milestone.MASTERIES)).isDone()
            &&!nativePlayer.getAdvancements().getOrStartProgress(advancement(h,LyaAdvancements.Milestone.RARE)).isDone(),"Vanilla advancement progress disagrees with proven milestones");
        nativePlayer.getAdvancements().stopListening();
        var saved=p.saveWithoutId(new net.minecraft.nbt.CompoundTag());p.load(saved);
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.MASTERIES)&&!LyaAdvancements.has(p,LyaAdvancements.Milestone.RARE),"Lost evidence after save/load");
        h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void orderAuthorizationAndStay(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaState.summon(p);var dog=LyaState.active(p);
        h.assertTrue(!LyaOrderPayload.activate(p,LyaOrder.STAY.ordinal()),"No equipped charm accepted");
        var other=player(h);adoptAdult(other);LyaState.summon(other);
        var otherCharm=LyaCharmBinding.issue(other);
        LyaPlayerData.charm(p,otherCharm);
        h.assertTrue(!LyaOrderPayload.activate(p,LyaOrder.STAY.ordinal()),"Foreign charm accepted");
        LyaPlayerData.charm(p,LyaCharmBinding.issue(p));
        h.assertTrue(!LyaOrderPayload.activate(p,99),"Invalid order accepted");
        h.assertTrue(LyaOrderPayload.activate(p,LyaOrder.STAY.ordinal())&&dog.isOrderedToSit()&&dog.currentOrder()==LyaOrder.STAY,"Stay order failed");
        h.assertTrue(!LyaOrderPayload.activate(p,LyaOrder.FOLLOW.ordinal()),"Packet cooldown bypassed");
        LyaState.data(p).remove("NextOrderPacket");
        h.assertTrue(LyaOrderPayload.activate(p,LyaOrder.FOLLOW.ordinal())&&!dog.isOrderedToSit()&&dog.currentOrder()==LyaOrder.FOLLOW,"Follow order failed");
        h.assertTrue(LyaState.active(other).currentOrder()==LyaOrder.FOLLOW,"Altered foreign companion");
        LyaState.store(other);LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void orderGuardAndRecall(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaState.summon(p);var dog=LyaState.active(p);
        h.assertTrue(dog.orders().command(p,LyaOrder.GUARD)&&LyaOrders.parked(p),"Guard did not persist");
        var guard=new LyaOrders(dog);guard.restore(p);
        h.assertTrue(guard.mode()==LyaOrder.GUARD,"Guard reload lost order");
        var zombie=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());
        zombie.setPos(dog.getX()+4,dog.getY(),dog.getZ());
        h.assertTrue(guard.allowsTarget(zombie),"Guard refused nearby target");
        zombie.setPos(dog.getX()+12,dog.getY(),dog.getZ());
        h.assertTrue(!guard.allowsTarget(zombie),"Guard chased beyond area");
        LyaGear.setStance(p,LyaGear.PEACEFUL);dog.setTarget(zombie);
        h.assertTrue(dog.getTarget()==null,"Guard ignored peaceful stance");
        var id=dog.getUUID();p.tickCount=200;LyaState.data(p).putLong("LastSpawn",LyaState.now(p)-200);
        Vec3 original=p.position();
        p.setPos(p.getX()+80,p.getY(),p.getZ());LyaState.tick(p);
        h.assertTrue(LyaState.current(p,dog)&&dog.getUUID().equals(id),"Guard was teleported to owner");
        p.setPos(original.x,original.y,original.z);
        LyaState.store(p);
        h.assertTrue(!LyaOrders.parked(p),"Recall failed to clear guard");
        h.assertTrue(LyaState.summon(p)&&!LyaState.active(p).isOrderedToSit(),"Recall did not resume following");
        LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void orderHome(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaState.summon(p);var dog=LyaState.active(p);
        h.assertTrue(!dog.orders().command(p,LyaOrder.HOME),"Accepted missing home");
        BlockPos bed=h.absolutePos(new BlockPos(2,1,2));
        h.getLevel().setBlockAndUpdate(bed,LyaMod.PET_BED.get().defaultBlockState());
        LyaState.setBed(p,h.getLevel(),bed);
        Vec3 at=Vec3.atBottomCenterOf(bed).add(0,.32,0);dog.setPos(at.x,at.y,at.z);
        h.assertTrue(dog.orders().command(p,LyaOrder.HOME),"Reachable own home refused");
        dog.orders().tickFor(p);
        h.assertTrue(dog.isOrderedToSit()&&dog.currentOrder()==LyaOrder.HOME&&LyaOrders.parked(p),"Did not stay at home");
        h.assertTrue(dog.orders().command(p,LyaOrder.FOLLOW)&&!LyaOrders.parked(p)&&!dog.isOrderedToSit(),"Cannot leave home");
        LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void orderFetchNoDuplication(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaState.summon(p);var dog=LyaState.active(p);
        dog.setPos(p.getX()+1,p.getY(),p.getZ());
        var other=player(h);
        var item=new net.minecraft.world.entity.item.ItemEntity(h.getLevel(),dog.getX(),dog.getY(),dog.getZ(),new ItemStack(net.minecraft.world.item.Items.STICK,3));
        item.setThrower(other);item.setNoPickUpDelay();
        h.getLevel().addFreshEntity(item);
        h.assertTrue(!LyaOrders.ownDrop(p,item)&&!dog.orders().pickUp(p,item),"Picked up other player's item");
        item.setThrower(p);item.setTarget(other.getUUID());
        h.assertTrue(!dog.orders().pickUp(p,item),"Picked up reserved item");
        item.setTarget(null);
        new LyaGear(p).setItem(LyaGear.MOUTH,new ItemStack(net.minecraft.world.item.Items.TORCH));
        h.assertTrue(!dog.orders().command(p,LyaOrder.FETCH)&&!dog.orders().pickUp(p,item),"Fetch overwrote torch");
        new LyaGear(p).setItem(LyaGear.MOUTH,ItemStack.EMPTY);
        h.assertTrue(dog.orders().command(p,LyaOrder.FETCH),"Own dropped item was not found");
        dog.orders().tickFor(p);
        h.assertTrue(item.getItem().getCount()==2&&new LyaGear(p).getItem(LyaGear.MOUTH).is(net.minecraft.world.item.Items.STICK),"Did not take exactly one real item");
        dog.orders().tickFor(p);
        h.assertTrue(new LyaGear(p).getItem(LyaGear.MOUTH).isEmpty()&&p.getInventory().countItem(net.minecraft.world.item.Items.STICK)==1,"Fetch did not return one item");
        h.assertTrue(!dog.orders().giveBack(p)&&item.getItem().getCount()==2,"Duplicated fetched item");
        item.discard();LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void orderFetchFullInventoryAndRecall(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaState.summon(p);var dog=LyaState.active(p);
        dog.setPos(p.getX()+1,p.getY(),p.getZ());
        for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(net.minecraft.world.item.Items.COBBLESTONE,64));
        p.getAbilities().instabuild=true; // Creative inventory overflow must not delete the fetched item.
        var item=new net.minecraft.world.entity.item.ItemEntity(h.getLevel(),dog.getX(),dog.getY(),dog.getZ(),new ItemStack(net.minecraft.world.item.Items.STICK));
        item.setThrower(p);item.setNoPickUpDelay();h.getLevel().addFreshEntity(item);
        h.assertTrue(dog.orders().command(p,LyaOrder.FETCH),"Fetch refused real item");
        dog.orders().tickFor(p);dog.orders().tickFor(p);
        h.assertTrue(item.isRemoved()&&new LyaGear(p).getItem(LyaGear.MOUTH).is(net.minecraft.world.item.Items.STICK),"Full inventory lost fetched item");
        LyaState.store(p);h.assertTrue(LyaState.summon(p),"Could not recall after fetching");
        h.assertTrue(LyaState.active(p).mouthItem().is(net.minecraft.world.item.Items.STICK),"Recall lost fetched item");
        LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void orderPetReaction(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaState.summon(p);var dog=LyaState.active(p);
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        dog.mobInteract(p,InteractionHand.MAIN_HAND);
        h.assertTrue(dog.happyPose(),"Petting did not trigger happy reaction");
        var zombie=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());
        dog.setTarget(zombie);
        h.assertTrue(!dog.happyPose(),"Combat did not interrupt happy reaction");
        LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void wheelDirectionsAndSearchCooldown(GameTestHelper h){
        h.assertTrue(LyaOrder.fromDirection(0,0)==null&&LyaOrder.fromDirection(10,10)==null&&LyaOrder.fromDirection(Double.NaN,0)==null,"Wheel dead zone failed");
        int[] xs={0,76,76,0,-76,-76},ys={-69,-31,31,69,31,-31};
        for(int i=0;i<6;i++)h.assertTrue(LyaOrder.fromDirection(xs[i],ys[i])==LyaOrder.fromId(i),"Wheel points to wrong command");
        var p=player(h);adoptAdult(p);LyaState.summon(p);var dog=LyaState.active(p);
        LyaState.data(p).putLong("NextSearch",LyaState.now(p)+100);
        h.assertTrue(!dog.orders().command(p,LyaOrder.SEARCH)&&!dog.guiding(),"Wheel bypassed search cooldown");
        h.assertTrue(LyaState.data(p).getLong("NextSearch")==LyaState.now(p)+100,"Wheel changed existing cooldown");
        LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void trackingRankCatalog(GameTestHelper h){
        var b=net.minecraft.world.level.block.Blocks.IRON_ORE.defaultBlockState();
        var gold=net.minecraft.world.level.block.Blocks.DEEPSLATE_GOLD_ORE.defaultBlockState();
        var diamond=net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState();
        var spawner=net.minecraft.world.level.block.Blocks.SPAWNER.defaultBlockState();
        h.assertTrue(LyaTrackTarget.ORES.matchesBlock(b,0)&&!LyaTrackTarget.IRON.matchesBlock(b,0)&&LyaTrackTarget.IRON.matchesBlock(b,1),"Common category/rank I mismatch");
        h.assertTrue(!LyaTrackTarget.ALL.matchesBlock(gold,1)&&LyaTrackTarget.ALL.matchesBlock(gold,2),"Rank II target leaked or failed");
        h.assertTrue(!LyaTrackTarget.ORES.matchesBlock(diamond,2)&&!LyaTrackTarget.ALL.matchesBlock(diamond,2)&&!LyaTrackTarget.LEGACY.matchesBlock(diamond,2),"Category/legacy bypassed rank III");
        h.assertTrue(LyaTrackTarget.DIAMOND.matchesBlock(diamond,3)&&LyaTrackTarget.ORES.matchesBlock(diamond,3),"Rank III diamond search unavailable");
        h.assertTrue(!LyaTrackTarget.BLOCKS.matchesBlock(spawner,2)&&LyaTrackTarget.BLOCKS.matchesBlock(spawner,3),"Spawner rank bypass");
        var origin=new BlockPos(0,0,0);
        h.assertTrue(LyaTracking.inRange(origin,new BlockPos(12,5,0),12,5)&&!LyaTracking.inRange(origin,new BlockPos(12,5,12),12,5)
            &&!LyaTracking.inRange(origin,new BlockPos(0,6,0),12,5)&&!LyaTracking.inRange(origin,new BlockPos(30_000_000,0,0),12,5),"Horizontal/vertical radius failed");
        h.assertTrue(LyaTrackTarget.categories().length==6&&LyaTrackTarget.ORES.children().size()==10,"Catalog mismatch");
        h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void trackingAuthorization(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaState.summon(p);var dog=LyaState.active(p);
        h.assertTrue(!LyaSearchPayload.activate(p,LyaTrackTarget.ALL.ordinal()),"Search without equipped charm");
        var other=player(h);adoptAdult(other);LyaState.summon(other);
        LyaPlayerData.charm(p,LyaCharmBinding.issue(other));
        h.assertTrue(!LyaSearchPayload.activate(p,LyaTrackTarget.ALL.ordinal()),"Search accepted foreign charm");
        LyaPlayerData.charm(p,LyaCharmBinding.issue(p));
        h.assertTrue(!LyaSearchPayload.activate(p,999)&&!LyaSearchPayload.activate(p,LyaTrackTarget.LEGACY.ordinal()),"Invalid target ID accepted");
        h.assertTrue(!LyaSearchPayload.activate(p,LyaTrackTarget.DIAMOND.ordinal())&&!LyaState.data(p).contains("NextSearch"),"Locked target consumed cooldown");
        LyaSkills.ranks(p).putInt(LyaSkill.SEARCH.key(),1);LyaGear.sync(p);
        h.assertTrue(dog.searchRank()==1,"Search rank not synchronized");
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        h.assertTrue(!LyaSearchPayload.activate(p,LyaTrackTarget.SAMPLE.ordinal()),"No sample accepted");
        long cooldown=LyaState.now(p)+120;
        LyaState.data(p).putLong("NextSearch",cooldown);
        h.assertTrue(!LyaSearchPayload.activate(p,LyaTrackTarget.IRON.ordinal())&&LyaState.data(p).getLong("NextSearch")==cooldown,"Target selection bypassed existing cooldown");
        LyaState.store(other);LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void trackingRealBlockAndOwnerArrival(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaState.summon(p);var dog=LyaState.active(p);
        LyaSkills.ranks(p).putInt(LyaSkill.SEARCH.key(),1);LyaGear.sync(p);
        LyaPlayerData.charm(p,LyaCharmBinding.issue(p));
        BlockPos at=testPos(h,3,1,2);
        h.getLevel().setBlockAndUpdate(at,net.minecraft.world.level.block.Blocks.IRON_ORE.defaultBlockState());
        openTrackingCell(h,at.south());
        Vec3 close=Vec3.atBottomCenterOf(at.south());
        dog.setPos(close.x,close.y,close.z);
        p.setPos(close.x,close.y,close.z+1);
        h.assertTrue(h.getLevel().hasChunkAt(at)&&LyaTrackTarget.IRON.matchesBlock(h.getLevel().getBlockState(at),1),"Placed iron ore not loaded/matching: "+h.getLevel().getBlockState(at));
        h.assertTrue(h.getLevel().getBlockState(at.south()).getCollisionShape(h.getLevel(),at.south()).isEmpty(),"Adjacent test position not empty: "+h.getLevel().getBlockState(at.south()));
        h.assertTrue(LyaTracking.inRange(dog.blockPosition(),at,dog.searchRadius(),dog.searchVertical()),"Dog out of range: "+dog.blockPosition()+" / "+at);
        var probe=LyaTracking.find(dog,p,LyaTrackTarget.IRON,null,1);
        h.assertTrue(probe!=null,"Tracking.find did not select exposed adjacent ore");
        h.assertTrue(LyaSearchPayload.activate(p,LyaTrackTarget.IRON.ordinal()),"Real reachable iron target not found");
        var hit=dog.trackingHit();
        h.assertTrue(hit!=null&&at.equals(hit.block())&&dog.currentOrder()==LyaOrder.SEARCH,"Wrong tracking target");
        var guide=dog.guideGoal();guide.start();
        Vec3 goal=Vec3.atBottomCenterOf(hit.goal());dog.setPos(goal.x,goal.y,goal.z);
        p.setPos(goal.x+8,goal.y,goal.z);
        guide.tickFor(p);
        h.assertTrue(dog.guiding()&&!LyaAdvancements.has(p,LyaAdvancements.Milestone.GUIDE)&&LyaProgress.experience(p)==0,"Guide finished before owner arrived");
        p.setPos(goal.x,goal.y,goal.z);
        guide.tickFor(p);
        h.assertTrue(!dog.guiding()&&LyaAdvancements.has(p,LyaAdvancements.Milestone.GUIDE)&&LyaProgress.experience(p)>0,"Actual arrival did not complete tracking");
        LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void guidePerTargetCooldown(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaState.summon(p);var dog=LyaState.active(p);
        LyaSkills.ranks(p).putInt(LyaSkill.SEARCH.key(),1);LyaGear.sync(p);
        BlockPos a=testPos(h,3,1,2),b=testPos(h,2,1,3);
        h.getLevel().setBlockAndUpdate(a,net.minecraft.world.level.block.Blocks.IRON_ORE.defaultBlockState());
        h.getLevel().setBlockAndUpdate(b,net.minecraft.world.level.block.Blocks.COPPER_ORE.defaultBlockState());
        openTrackingCell(h,a.south());
        Vec3 close=Vec3.atBottomCenterOf(a.south());
        for(var type:new LyaTrackTarget[]{LyaTrackTarget.IRON,LyaTrackTarget.COPPER,LyaTrackTarget.IRON}){
            dog.setPos(close.x,close.y,close.z);p.setPos(close.x,close.y,close.z);
            h.assertTrue(dog.beginSearch(p,type,null),"Guide did not find "+type);
            var hit=dog.trackingHit();
            h.assertTrue(hit.block().equals(type==LyaTrackTarget.IRON?a:b),"Wrong test target");
            Vec3 goal=Vec3.atBottomCenterOf(hit.goal());dog.setPos(goal.x,goal.y,goal.z);p.setPos(goal.x,goal.y,goal.z);
            var guide=dog.guideGoal();guide.start();guide.tickFor(p);
            h.assertTrue(!dog.guiding(),"Guide did not finish");
        }
        h.assertTrue(LyaProgress.level(p)==0&&LyaProgress.experience(p)==6,"A-B-A repeat earned more than six XP");
        var d=LyaState.data(p);
        String first=h.getLevel().dimension().location()+":"+a.asLong();
        String second=h.getLevel().dimension().location()+":"+b.asLong();
        long now=LyaState.now(p);
        h.assertTrue(!LyaGuideRewards.claim(p,first,now+LyaGuideRewards.COOLDOWN-1),"Same target unlocked too early");
        h.assertTrue(LyaGuideRewards.claim(p,first,now+LyaGuideRewards.COOLDOWN),"Same target did not unlock at exact expiry");
        h.assertTrue(!d.getCompound("GuideRewardCooldowns").contains(second),"Expired entries were not pruned");
        LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void guideCooldownMigrationAndPersistence(GameTestHelper h){
        var p=player(h);adoptAdult(p);
        var d=LyaState.data(p);long now=LyaState.now(p);
        d.putString("LastGuideReward","minecraft:overworld:123");
        d.putLong("NextSameGuideReward",now+500);
        h.assertTrue(LyaGuideRewards.claim(p,"minecraft:the_nether:123",now),"Different dimensions shared a cooldown");
        h.assertTrue(!LyaGuideRewards.claim(p,"minecraft:overworld:123",now),"Legacy cooldown was reset");
        var saved=LyaPlayerData.persistent(p).copy();var restored=player(h);
        LyaPlayerData.persistent(restored).merge(saved);
        h.assertTrue(!LyaGuideRewards.claim(restored,"minecraft:the_nether:123",now+100),"Cooldown did not survive saved player data");
        h.assertTrue(LyaGuideRewards.claim(restored,"minecraft:overworld:123",now+500),"Legacy cooldown failed to expire");
        h.assertTrue(!LyaState.data(restored).contains("LastGuideReward")&&!LyaState.data(restored).contains("NextSameGuideReward"),"Legacy keys not migrated");
        h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void trackingAnimalAndDroppedItem(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaState.summon(p);var dog=LyaState.active(p);
        dog.setPos(p.getX()+1,p.getY(),p.getZ());
        LyaSkills.ranks(p).putInt(LyaSkill.SEARCH.key(),1);LyaGear.sync(p);
        var cow=net.minecraft.world.entity.EntityType.COW.create(h.getLevel());
        cow.setPos(dog.getX(),dog.getY(),dog.getZ()+1);h.getLevel().addFreshEntity(cow);
        var found=LyaTracking.find(dog,p,LyaTrackTarget.COW,null,1);
        h.assertTrue(found!=null&&found.entity()==cow&&LyaTrackTarget.ANIMALS.matchesEntity(cow,p.getUUID(),0,null),"Actual animal not found");
        var drop=new net.minecraft.world.entity.item.ItemEntity(h.getLevel(),dog.getX(),dog.getY(),dog.getZ(),new ItemStack(net.minecraft.world.item.Items.STICK,3));
        drop.setTarget(UUID.randomUUID());h.getLevel().addFreshEntity(drop);
        h.assertTrue(!LyaTrackTarget.DROPS.matchesEntity(drop,p.getUUID(),0,null),"Foreign reserved item leaked");
        drop.setTarget(null);
        h.assertTrue(!LyaTrackTarget.SAMPLE.matchesEntity(drop,p.getUUID(),1,net.minecraft.world.item.Items.DIAMOND),"Wrong sample matched");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(net.minecraft.world.item.Items.STICK));
        LyaPlayerData.charm(p,LyaCharmBinding.issue(p));
        h.assertTrue(LyaSearchPayload.activate(p,LyaTrackTarget.SAMPLE.ordinal())&&dog.trackingHit().entity()==drop,"Real held-sample search failed");
        var guide=dog.guideGoal();guide.start();guide.tickFor(p);
        h.assertTrue(!dog.guiding()&&drop.getItem().getCount()==3&&!drop.isRemoved()&&p.getMainHandItem().getCount()==1,"Tracking altered dropped or sample item");
        h.assertTrue(LyaProgress.experience(p)<=1,"Dropped items farmed ordinary guide XP");
        cow.discard();drop.discard();LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void trackingLostTarget(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaState.summon(p);var dog=LyaState.active(p);
        BlockPos at=testPos(h,3,1,2);
        h.getLevel().setBlockAndUpdate(at,net.minecraft.world.level.block.Blocks.OBSIDIAN.defaultBlockState());
        openTrackingCell(h,at.south());
        Vec3 pos=Vec3.atBottomCenterOf(at.south());dog.setPos(pos.x,pos.y,pos.z);
        h.assertTrue(h.getLevel().hasChunkAt(at)&&LyaTrackTarget.BLOCKS.matchesBlock(h.getLevel().getBlockState(at),0),"Placed obsidian not loaded/matching");
        h.assertTrue(h.getLevel().getBlockState(at.south()).getCollisionShape(h.getLevel(),at.south()).isEmpty(),"Adjacent obsidian position not empty "+h.getLevel().getBlockState(at.south()));
        h.assertTrue(dog.beginSearch(p,LyaTrackTarget.BLOCKS,null)&&dog.trackingHit().block().equals(at),"Real target not found");
        h.getLevel().setBlockAndUpdate(at,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        var guide=dog.guideGoal();guide.start();guide.tickFor(p);
        h.assertTrue(!dog.guiding()&&LyaProgress.experience(p)==0&&!LyaAdvancements.has(p,LyaAdvancements.Milestone.GUIDE),"Lost target still rewarded");
        LyaState.store(p);h.succeed();
    }
    private static void openTrackingCell(GameTestHelper h,BlockPos pos){
        var level=h.getLevel();level.setBlockAndUpdate(pos.below(),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.above(),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void adaptivePawPlacement(GameTestHelper h){
        var panel=new LyaPawLayout.Rect(112,67,176,166);
        var book=new LyaPawLayout.Rect(216,128,20,18);
        var primary=new LyaPawLayout.Rect(239,128,18,18);
        var secondary=new LyaPawLayout.Rect(260,128,18,18);
        var busy=new java.util.ArrayList<LyaPawLayout.Rect>();
        busy.add(book);
        var first=LyaPawLayout.choose(400,300,panel,book,false,busy);
        h.assertTrue(first!=null&&first.bounds().equals(primary)&&!first.tab(),"Paw not adjacent to recipe book");
        busy.add(primary);
        var second=LyaPawLayout.choose(400,300,panel,book,false,busy);
        h.assertTrue(second!=null&&second.bounds().equals(secondary)&&!second.tab(),"No secondary positions");
        busy.add(secondary);
        var tab=LyaPawLayout.choose(400,300,panel,book,false,busy);
        h.assertTrue(tab!=null&&tab.tab()&&tab.y()==47&&busy.stream().noneMatch(r->r.overlaps(tab.bounds())),"Did not move to top tab");
        busy.add(tab.bounds());
        var next=LyaPawLayout.choose(400,300,panel,book,false,busy);
        h.assertTrue(next!=null&&next.tab()&&busy.stream().noneMatch(r->r.overlaps(next.bounds())),"Overlapped another mod tab");
        var narrow=new LyaPawLayout.Rect(86,37,147,166);
        var narrowTab=LyaPawLayout.choose(320,240,narrow,book,true,java.util.List.of(narrow));
        h.assertTrue(narrowTab!=null&&narrowTab.tab()&&!narrow.overlaps(narrowTab.bounds())&&narrowTab.x()>=0&&narrowTab.y()>=0,"Paw vanished when narrow recipe book open");
        h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void overlayMenuAuthorizationAndCodec(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaState.summon(p);
        h.assertTrue(!LyaInventoryPayload.canRequest(p),"No pendant allowed");
        LyaPlayerData.charm(p,LyaCharmBinding.issue(p));
        p.inventoryMenu.setCarried(new ItemStack(net.minecraft.world.item.Items.STICK));
        h.assertTrue(!LyaInventoryPayload.canRequest(p),"Open overlay while carrying cursor item");
        p.inventoryMenu.setCarried(ItemStack.EMPTY);
        h.assertTrue(LyaInventoryPayload.canRequest(p),"Valid equipped inventory did not authorize");
        var buf=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),p.registryAccess());
        try{
            LyaInventoryPayload.CODEC.encode(buf,new LyaInventoryPayload(true));
            h.assertTrue(LyaInventoryPayload.CODEC.decode(buf).fromInventory(),"Lost overlay flag in packet");
            LyaInventoryPayload.CODEC.encode(buf,new LyaInventoryPayload());
            h.assertTrue(!LyaInventoryPayload.CODEC.decode(buf).fromInventory(),"B packet became overlay");
            buf.writeVarInt(-1).writeBoolean(true);
            h.assertTrue(new LyaInventoryMenu(3,p.getInventory(),buf).fromInventory(),"Overlay flag lost to inventory constructor");
            buf.writeBoolean(true);
            h.assertTrue(new LyaSkillsMenu(4,p.getInventory(),buf).fromInventory(),"Overlay flag lost in skills constructor");
            h.assertTrue(!new LyaInventoryMenu(5,p.getInventory(),p,-1).fromInventory()&&!new LyaSkillsMenu(6,p.getInventory()).fromInventory(),"Standalone menu gained overlay flag");
        }finally{buf.release();}
        var provider=new LyaMenuProvider<>((id,inv,pl)->new LyaSkillsMenu(id,inv,true),net.minecraft.network.chat.Component.literal("Skills"),true);
        h.assertTrue(provider.getScreenOpeningData(p)&&((LyaSkillsMenu)provider.createMenu(7,p.getInventory(),p)).fromInventory(),"Tab transition would close the background");
        LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void overlayReturnConservesItems(GameTestHelper h){
        var p=player(h);adoptAdult(p);LyaState.summon(p);
        LyaPlayerData.charm(p,LyaCharmBinding.issue(p));
        var gear=new LyaGear(p);gear.setItem(LyaGear.MOUTH,new ItemStack(net.minecraft.world.item.Items.TORCH));
        p.inventoryMenu.getSlot(1).set(new ItemStack(net.minecraft.world.item.Items.OAK_PLANKS));
        var equipment=new LyaInventoryMenu(31,p.getInventory(),p,-1,true);
        p.containerMenu=equipment;
        equipment.setCarried(new ItemStack(net.minecraft.world.item.Items.STICK,3));
        h.assertTrue(!LyaInventoryPayload.canRequest(p)&&!LyaInventoryReturnPayload.close(p,30),"Stale or nested request accepted");
        h.assertTrue(LyaInventoryReturnPayload.close(p,31)&&p.containerMenu==p.inventoryMenu,"Authoritative overlay did not return");
        h.assertTrue(p.getInventory().countItem(net.minecraft.world.item.Items.STICK)==3&&equipment.getCarried().isEmpty(),"Cursor stack lost on return");
        h.assertTrue(p.inventoryMenu.getSlot(1).getItem().is(net.minecraft.world.item.Items.OAK_PLANKS),"Player crafting input lost");
        h.assertTrue(new LyaGear(p).getItem(LyaGear.MOUTH).is(net.minecraft.world.item.Items.TORCH),"Mouth slot changed");
        h.assertTrue(!LyaInventoryReturnPayload.close(p,31)&&p.getInventory().countItem(net.minecraft.world.item.Items.STICK)==3,"Repeated close duplicated carried stack");
        p.containerMenu=new LyaSkillsMenu(32,p.getInventory(),true);
        h.assertTrue(LyaInventoryReturnPayload.close(p,32)&&p.containerMenu==p.inventoryMenu,"Skills overlay failed to return");
        p.containerMenu=new LyaInventoryMenu(33,p.getInventory(),p,-1);
        h.assertTrue(!LyaInventoryReturnPayload.close(p,33),"Standalone B accepted modal return");
        p.containerMenu=p.inventoryMenu;
        LyaState.store(p);h.succeed();
    }
    @GameTest(template="lyacompanion:pet_test")
    public static void growthStagesAndPreservation(GameTestHelper h){
        var p=player(h);var l=h.getLevel();LyaState.adopt(p);LyaState.summon(p);
        var dog=LyaState.active(p);var data=LyaState.data(p);
        h.assertTrue(dog.ageStage()==LyaAge.PUPPY&&dog.getMaxHealth()==12
            &&dog.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)==2,"New adoption not puppy stats");
        h.assertTrue(dog.getBbHeight()<1.0&&dog.getBbWidth()<.75,"Puppy hitbox not smaller");
        var first=dog.getUUID();
        LyaSkills.ranks(p).putInt(LyaSkill.HEALTH.key(),1);LyaSkills.ranks(p).putInt(LyaSkill.BITE.key(),1);
        var gear=new LyaGear(p);gear.setItem(LyaGear.BAG,new ItemStack(LyaMod.SADDLEBAG_SMALL.get()));
        gear.setItem(LyaGear.FIRST,new ItemStack(net.minecraft.world.item.Items.STICK,3));
        dog.setHealth(8);
        BlockPos at=testPos(h,3,1,3);
        openTrackingCell(h,at);
        Vec3 pos=Vec3.atBottomCenterOf(at);
        dog.setPos(pos.x,pos.y+.08,pos.z);p.setPos(pos.x+1.5,pos.y,pos.z);
        data.putInt("SkillProgressVersion",1);data.putLong("ExperienceLevel",5);
        for(int i=0;i<124;i++)LyaProgress.walking(p,2);
        // No shortcuts via level alone, duplicate petting, storing, or elapsed wall time.
        h.assertTrue(!LyaGrowth.tryAdvance(p,dog),"Level alone grew puppy");
        dog.mobInteract(p,InteractionHand.MAIN_HAND);dog.mobInteract(p,InteractionHand.MAIN_HAND);
        h.assertTrue(LyaGrowth.careCount(p)==1,"Repeated petting bypassed shared care cooldown");
        for(int i=0;i<2;i++){data.putLong(LyaGrowth.NEXT_CARE,LyaState.now(p));dog.mobInteract(p,InteractionHand.MAIN_HAND);}
        h.assertTrue(LyaGrowth.careCount(p)==3&&!LyaGrowth.tryAdvance(p,dog),"Growth bypassed walk requirement");
        LyaProgress.walking(p,2);h.assertTrue(LyaGrowth.walked(p)==250,"Walk counter wrong");
        data.putLong("ExperienceLevel",4);
        h.assertTrue(!LyaGrowth.tryAdvance(p,dog),"Grew before required level");
        data.putLong("ExperienceLevel",5);
        dog.hurtTime=5;h.assertTrue(!LyaGrowth.tryAdvance(p,dog),"Grew during combat");dog.hurtTime=0;
        p.setPos(pos.x+12,pos.y,pos.z);h.assertTrue(!LyaGrowth.tryAdvance(p,dog),"Grew far from owner");p.setPos(pos.x+1.5,pos.y,pos.z);
        l.setBlockAndUpdate(at.above(),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        h.assertTrue(!LyaGrowth.tryAdvance(p,dog),"Grew into solid block");
        l.setBlockAndUpdate(at.above(),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        h.assertTrue(LyaGrowth.tryAdvance(p,dog)&&dog.ageStage()==LyaAge.TEEN&&first.equals(dog.getUUID()),"Failed in-place teen transition");
        h.assertTrue(dog.getMaxHealth()==22&&dog.getHealth()==14&&dog.bagCapacity()==4
            &&dog.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)==4.5,"Growth lost damage, skills, health or bag tier");
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.GROWN_TEEN)&&!LyaAdvancements.has(p,LyaAdvancements.Milestone.GROWN_ADULT),"Wrong stage advancements");
        h.assertTrue(!LyaGrowth.tryAdvance(p,dog),"Teen skipped adult requirements");
        data.putLong("ExperienceLevel",12);
        for(int i=0;i<375;i++)LyaProgress.walking(p,2);
        for(int i=0;i<5;i++){data.putLong(LyaGrowth.NEXT_CARE,LyaState.now(p));dog.mobInteract(p,InteractionHand.MAIN_HAND);}
        h.assertTrue(LyaGrowth.tryAdvance(p,dog)&&dog.ageStage()==LyaAge.ADULT&&first.equals(dog.getUUID()),"Failed in-place adult transition");
        h.assertTrue(dog.getMaxHealth()==28&&dog.getHealth()==20&&dog.bagCapacity()==4&&dog.getBbHeight()>1.1,"Adult attributes or bag incorrectly enlarged");
        h.assertTrue(LyaAdvancements.has(p,LyaAdvancements.Milestone.GROWN_ADULT)&&!LyaGrowth.tryAdvance(p,dog),"Adult growth advancement missing or repeated");
        h.assertTrue(new LyaGear(p).getItem(2).getCount()==3,"Growth lost cargo");
        long level=LyaProgress.level(p);int xp=LyaProgress.experience(p);
        LyaState.store(p);LyaState.summon(p);dog=LyaState.active(p);
        h.assertTrue(dog.ageStage()==LyaAge.ADULT&&dog.getHealth()==20&&dog.bagCapacity()==4&&LyaProgress.level(p)==level&&LyaProgress.experience(p)==xp,"Recall reset adult or progression");
        var saved=p.saveWithoutId(new net.minecraft.nbt.CompoundTag());p.load(saved);
        h.assertTrue(LyaGrowth.age(p)==LyaAge.ADULT&&LyaGrowth.careCount(p)==8&&LyaGrowth.walked(p)==1000,"Owner persistence lost growth");
        LyaState.died(p,dog);dog.discard();data=LyaState.data(p);data.putLong("RestUntil",LyaState.now(p)-1);
        p.tickCount=40;LyaState.tick(p);
        h.assertTrue(LyaState.status(p)==LyaState.STORED&&LyaGrowth.age(p)==LyaAge.ADULT,"Death reset stage");
        h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void growthBagAuthorization(GameTestHelper h){
        var p=player(h);LyaState.adopt(p);LyaPlayerData.charm(p,LyaCharmBinding.issue(p));
        var m=new LyaInventoryMenu(1,p.getInventory(),p,-1);
        ItemStack small=new ItemStack(LyaMod.SADDLEBAG_SMALL.get()),medium=new ItemStack(LyaMod.SADDLEBAG_MEDIUM.get()),large=new ItemStack(LyaMod.SADDLEBAG.get());
        var bag=m.slots.get(1);
        h.assertTrue(bag.mayPlace(small)&&!bag.mayPlace(medium)&&!bag.mayPlace(large),"Puppy wrong allowed size");
        p.getInventory().setItem(0,large.copy());
        h.assertTrue(m.quickMoveStack(p,41).isEmpty()&&p.getInventory().getItem(0).is(LyaMod.SADDLEBAG.get()),"Shift equipped oversized bag");
        m.setCarried(medium.copy());m.clicked(1,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
        h.assertTrue(!bag.hasItem()&&m.getCarried().is(LyaMod.SADDLEBAG_MEDIUM.get()),"Forged placement accepted oversized bag");
        m.setCarried(ItemStack.EMPTY);p.getInventory().setItem(0,small.copy());
        h.assertTrue(!m.quickMoveStack(p,41).isEmpty()&&m.cargoCapacity()==4,"Small bag failed");
        for(int i=2;i<14;i++)h.assertTrue(m.slots.get(i).isActive()==(i<6),"Puppy row lock incorrect");
        m.setCarried(new ItemStack(net.minecraft.world.item.Items.APPLE,5));m.clicked(6,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
        h.assertTrue(m.slots.get(6).getItem().isEmpty()&&m.getCarried().getCount()==5&&!m.canDragTo(m.slots.get(6)),"Locked row accepts forged click or drag");
        m.setCarried(ItemStack.EMPTY);m.slots.get(2).set(new ItemStack(net.minecraft.world.item.Items.STICK,2));
        h.assertTrue(!bag.mayPickup(p),"Loaded small bag removable");
        LyaState.data(p).putInt(LyaGrowth.STAGE,LyaAge.TEEN.ordinal());
        h.assertTrue(m.age()==LyaAge.TEEN&&m.cargoCapacity()==4&&bag.mayPlace(medium)&&!bag.mayPlace(large),"Teen age opened extra slots without upgrade");
        h.assertTrue(m.quickMoveStack(p,1).isEmpty(),"Nonempty bag shifted away");
        h.assertTrue(!m.quickMoveStack(p,2).isEmpty()&&!m.quickMoveStack(p,1).isEmpty(),"Could not empty and take bag");
        p.getInventory().setItem(0,medium.copy());
        h.assertTrue(!m.quickMoveStack(p,41).isEmpty()&&m.cargoCapacity()==8&&!m.slots.get(10).isActive(),"Medium failed or opened row three");
        LyaState.data(p).putInt(LyaGrowth.STAGE,LyaAge.ADULT.ordinal());
        h.assertTrue(m.cargoCapacity()==8&&bag.mayPlace(large)&&bag.mayPlace(small),"Adult bag capacity incorrect");
        m.quickMoveStack(p,1);p.getInventory().setItem(0,large.copy());
        h.assertTrue(!m.quickMoveStack(p,41).isEmpty()&&m.cargoCapacity()==12&&m.slots.get(13).isActive(),"Large failed");
        h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void growthLegacyAdultMigration(GameTestHelper h){
        var p=player(h);adoptAdult(p);
        var data=LyaState.data(p);h.assertTrue(!data.contains(LyaGrowth.STAGE),"Expected genuine pre-growth record");
        var gear=new LyaGear(p);gear.setItem(LyaGear.BAG,new ItemStack(LyaMod.SADDLEBAG.get()));
        gear.setItem(13,new ItemStack(net.minecraft.world.item.Items.DIAMOND,5));
        data.putFloat("Health",17);LyaProgress.award(p,18);
        h.assertTrue(LyaGrowth.age(p)==LyaAge.ADULT&&LyaState.summon(p),"Legacy pet not migrated adult");
        var dog=LyaState.active(p);h.assertTrue(dog.getHealth()==17&&dog.getMaxHealth()==24&&dog.bagCapacity()==12&&new LyaGear(p).getItem(13).getCount()==5,"Legacy health or full bag lost");
        LyaAdvancements.tick(p);
        h.assertTrue(!LyaAdvancements.has(p,LyaAdvancements.Milestone.GROWN_TEEN)&&!LyaAdvancements.has(p,LyaAdvancements.Milestone.GROWN_ADULT),"Migration fabricated actual growth milestones");
        LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void growthBagRecipes(GameTestHelper h){
        var l=h.getLevel();var recipes=l.getRecipeManager();
        var sm=new ItemStack(LyaMod.SADDLEBAG_SMALL.get());var md=new ItemStack(LyaMod.SADDLEBAG_MEDIUM.get());
        var small2=net.minecraft.world.item.crafting.CraftingInput.of(2,1,java.util.List.of(sm.copy(),sm.copy()));
        var small3=net.minecraft.world.item.crafting.CraftingInput.of(3,1,java.util.List.of(sm.copy(),sm.copy(),sm.copy()));
        var upgrade=net.minecraft.world.item.crafting.CraftingInput.of(2,1,java.util.List.of(sm.copy(),md.copy()));
        var leather=new ItemStack(net.minecraft.world.item.Items.LEATHER);
        var base=net.minecraft.world.item.crafting.CraftingInput.of(3,3,java.util.List.of(leather.copy(),leather.copy(),leather.copy(),leather.copy(),new ItemStack(net.minecraft.world.item.Items.STICK),leather.copy(),new ItemStack(net.minecraft.world.item.Items.STRING),ItemStack.EMPTY,new ItemStack(net.minecraft.world.item.Items.STRING)));
        for(var entry:java.util.List.of(java.util.Map.entry(small2,8),java.util.Map.entry(small3,12),java.util.Map.entry(upgrade,12),java.util.Map.entry(base,4))){
            var found=recipes.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING,entry.getKey(),l);
            h.assertTrue(found.isPresent()&&LyaBagItem.capacity(found.get().value().assemble(entry.getKey(),l.registryAccess()))==entry.getValue(),"Recipe did not yield correct size: "+entry.getValue());
        }
        h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void growthPuppyRecoveryAndEntitySave(GameTestHelper h){
        var p=player(h);var l=h.getLevel();BlockPos bed=testPos(h,1,1,1);
        l.setBlockAndUpdate(bed,LyaMod.PET_BED.get().defaultBlockState());
        LyaState.setBed(p,l,bed);LyaState.adopt(p);LyaState.summon(p);
        var dog=LyaState.active(p);
        new LyaGear(p).setItem(LyaGear.BAG,new ItemStack(LyaMod.SADDLEBAG_SMALL.get()));
        new LyaGear(p).setItem(2,new ItemStack(net.minecraft.world.item.Items.STICK,2));
        dog.setHealth(7);
        var clone=LyaMod.LYA.get().create(l);
        clone.load(dog.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
        h.assertTrue(clone.ageStage()==LyaAge.PUPPY&&clone.getBbHeight()<1.0&&clone.bagCapacity()==4
            &&clone.getHealth()==7&&clone.getMaxHealth()==12,"Entity NBT lost stage, dimensions, gear or health");
        clone.discard();
        dog.mobInteract(p,InteractionHand.MAIN_HAND);
        LyaState.died(p,dog);dog.discard();LyaState.data(p).putLong("RestUntil",LyaState.now(p)-1);
        p.tickCount=40;LyaState.tick(p);
        var recovered=LyaState.active(p);
        h.assertTrue(recovered!=null&&recovered.ageStage()==LyaAge.PUPPY&&recovered.blockPosition().equals(bed)&&recovered.getHealth()==12&&recovered.bagCapacity()==4,"Puppy recovery was not in bed or reset age/capacity");
        h.assertTrue(new LyaGear(p).getItem(2).getCount()==2,"Puppy recovery lost its cargo");
        LyaState.store(p);h.succeed();
    }

    @GameTest(template="lyacompanion:pet_test")
    public static void growthCareFromFoodWaterAndPet(GameTestHelper h){
        var p=player(h);var l=h.getLevel();
        BlockPos bed=testPos(h,1,1,1),food=testPos(h,1,1,2),water=testPos(h,2,1,1);
        placeHome(h,bed,food,water);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(LyaMod.DORMANT_CHARM.get()));
        h.assertTrue(LyaHome.activate(p,l,bed,InteractionHand.MAIN_HAND),"Puppy adoption failed");
        var dog=LyaState.active(p);p.setPos(bed.getX()+.5,bed.getY()+.3125,bed.getZ()+.5);
        dog.setPos(food.getX()+.5,food.getY()+.25,food.getZ()+.5);
        dog.setHealth(7);LyaState.data(p).putInt("Food",15);
        h.assertTrue(LyaBowlGoal.drinkOrEat(dog,p,l,food,PetBowlBlock.Content.FOOD)&&LyaGrowth.careCount(p)==1,"Actual bowl feeding did not count for growth");
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);dog.mobInteract(p,InteractionHand.MAIN_HAND);
        h.assertTrue(LyaGrowth.careCount(p)==1,"Pet interaction bypassed bowl care cooldown");
        LyaState.data(p).putLong(LyaGrowth.NEXT_CARE,LyaState.now(p));dog.mobInteract(p,InteractionHand.MAIN_HAND);
        h.assertTrue(LyaGrowth.careCount(p)==2,"Petting did not count after cooldown");
        dog.setHealth(8);dog.setPos(water.getX()+.5,water.getY()+.25,water.getZ()+.5);
        LyaState.data(p).putLong("NextBowlUse",0);
        h.assertTrue(LyaBowlGoal.drinkOrEat(dog,p,l,water,PetBowlBlock.Content.WATER)&&LyaGrowth.careCount(p)==2,"Water bypassed shared care cooldown");
        LyaState.data(p).putLong(LyaGrowth.NEXT_CARE,LyaState.now(p));LyaState.data(p).putLong("NextBowlUse",0);
        h.assertTrue(LyaBowlGoal.drinkOrEat(dog,p,l,water,PetBowlBlock.Content.WATER)&&LyaGrowth.careCount(p)==3,"Water care interaction not counted");
        LyaState.store(p);h.succeed();
    }


    @GameTest(template="lyacompanion:pet_test")
    public static void fabricPlayerNbtPersistence(GameTestHelper h){
        var original=player(h);
        LyaState.adopt(original);
        LyaPlayerData.charm(original,LyaCharmBinding.issue(original));
        LyaState.data(original).putInt("FabricPersistenceProbe",12345);
        var saved=new net.minecraft.nbt.CompoundTag();
        original.addAdditionalSaveData(saved);
        h.assertTrue(saved.contains("LyaPlayerPersistent")&&saved.contains("LyaCharmEquipment"),"Actual Player save hook lost Lya data");
        var level=h.getLevel();
        var restored=new ServerPlayer(level.getServer(),level,original.getGameProfile(),
            net.minecraft.server.level.ClientInformation.createDefault());
        restored.readAdditionalSaveData(saved);
        h.assertTrue(LyaState.status(restored)==LyaState.STORED&&LyaState.data(restored).getInt("FabricPersistenceProbe")==12345,"Actual Player read hook lost Lya state");
        h.assertTrue(LyaCharmBinding.valid(restored,LyaPlayerData.charm(restored)),"Equipped bound charm lost after NBT roundtrip");
        var clone=new ServerPlayer(level.getServer(),level,original.getGameProfile(),
            net.minecraft.server.level.ClientInformation.createDefault());
        net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.COPY_FROM.invoker().copyFromPlayer(original,clone,false);
        h.assertTrue(LyaState.data(clone).getInt("FabricPersistenceProbe")==12345&&LyaCharmBinding.valid(clone,LyaPlayerData.charm(clone)),"Fabric respawn copy callback lost companion or charm");
        restored.getAdvancements().stopListening();clone.getAdvancements().stopListening();
        h.succeed();
    }
}
