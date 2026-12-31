package cz.lyacompanion;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.registries.*;
import net.minecraft.server.level.ServerPlayer;

@Mod(LyaMod.ID)
public final class LyaMod {
    public static final String ID = "lyacompanion";
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS,ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS,ID);
    public static final DeferredRegister<net.minecraft.world.inventory.MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ID);
    public static final RegistryObject<net.minecraft.world.inventory.MenuType<LyaInventoryMenu>> INVENTORY_MENU=MENUS.register("lya_inventory", ()->net.minecraftforge.common.extensions.IForgeMenuType.create(LyaInventoryMenu::new));
    public static final RegistryObject<net.minecraft.world.inventory.MenuType<LyaSkillsMenu>> SKILLS_MENU=MENUS.register("lya_skills", ()->net.minecraftforge.common.extensions.IForgeMenuType.create(LyaSkillsMenu::new));
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);


    public static final RegistryObject<EntityType<LyaEntity>> LYA = ENTITIES.register("lya",
        () -> EntityType.Builder.<LyaEntity>of(LyaEntity::new, MobCategory.CREATURE)
            .sized(0.75F, 1.15F).clientTrackingRange(10).build(ID + ":lya"));

    public static final RegistryObject<PetBedBlock> PET_BED = BLOCKS.register("pet_bed",
        () -> new PetBedBlock(BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.WOOL).noOcclusion()));
    public static final RegistryObject<BlockItem> BED_ITEM = ITEMS.register("pet_bed",()->new BlockItem(PET_BED.get(),new Item.Properties()));
    public static final RegistryObject<PetBowlBlock> PET_BOWL = BLOCKS.register("pet_bowl",
        ()->new PetBowlBlock(BlockBehaviour.Properties.of().strength(.6F).sound(SoundType.METAL).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));
    public static final RegistryObject<BlockItem> BOWL_ITEM=ITEMS.register("pet_bowl",()->new BlockItem(PET_BOWL.get(),new Item.Properties()));
    public static final RegistryObject<Item> DORMANT_CHARM=ITEMS.register("dormant_charm",()->new DormantCharm(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> EGG = ITEMS.register("lya_egg", () -> new LyaEgg(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SADDLEBAG = ITEMS.register("dog_saddlebag", ()->new LyaBagItem(new Item.Properties().stacksTo(1),12));
    public static final RegistryObject<Item> SADDLEBAG_SMALL = ITEMS.register("dog_saddlebag_small", ()->new LyaBagItem(new Item.Properties().stacksTo(1),4));
    public static final RegistryObject<Item> SADDLEBAG_MEDIUM = ITEMS.register("dog_saddlebag_medium", ()->new LyaBagItem(new Item.Properties().stacksTo(1),8));
    public static final RegistryObject<LyaLightBlock> PET_LIGHT=BLOCKS.register("pet_light",()->new LyaLightBlock(BlockBehaviour.Properties.of().noCollission().noOcclusion().replaceable().noLootTable().strength(-1,3600000).lightLevel(state->state.getValue(LyaLightBlock.LIGHT))));
    public static final RegistryObject<Item> CHARM = ITEMS.register("lya_charm", () -> new LyaCharm(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("lya",
        () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.lyacompanion"))
            .icon(() -> EGG.get().getDefaultInstance()).displayItems((p,out) -> {
                out.accept(EGG.get()); out.accept(DORMANT_CHARM.get()); out.accept(BED_ITEM.get()); out.accept(BOWL_ITEM.get()); out.accept(SADDLEBAG_SMALL.get()); out.accept(SADDLEBAG_MEDIUM.get()); out.accept(SADDLEBAG.get());
            }).build());

    public LyaMod() {
        IEventBus bus=FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus); BLOCKS.register(bus); ITEMS.register(bus); TABS.register(bus); MENUS.register(bus);
        bus.addListener(this::attributes);
        LyaNetwork.register();
        bus.addListener(LyaCharmStorage::register);
        MinecraftForge.EVENT_BUS.addGenericListener(net.minecraft.world.entity.Entity.class,LyaCharmStorage::attach);
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,()->()->new cz.lyacompanion.client.LyaClient(bus));
        MinecraftForge.EVENT_BUS.addListener(this::tickPlayer);
        MinecraftForge.EVENT_BUS.addListener(this::clonePlayer);
        MinecraftForge.EVENT_BUS.addListener(this::loginPlayer);
        MinecraftForge.EVENT_BUS.addListener(this::assist);
        MinecraftForge.EVENT_BUS.addListener(this::crafted);
        MinecraftForge.EVENT_BUS.addListener(this::protectionXp);
        MinecraftForge.EVENT_BUS.addListener(this::serverStarted);
        MinecraftForge.EVENT_BUS.addListener(this::datapackSync);
    }

    private void attributes(EntityAttributeCreationEvent event) {
        event.put(LYA.get(), LyaEntity.createLyaAttributes().build());
    }
    private void tickPlayer(TickEvent.PlayerTickEvent event) {
        if (event.phase==TickEvent.Phase.END && event.player instanceof ServerPlayer player) LyaState.tick(player);
    }
    private void crafted(PlayerEvent.ItemCraftedEvent event){
        if(event.getEntity() instanceof ServerPlayer player && event.getCrafting().is(DORMANT_CHARM.get()))LyaAdvancements.crafted(player);
    }
    private void assist(net.minecraftforge.event.entity.living.LivingDeathEvent event){
        if(event.getSource().getEntity() instanceof ServerPlayer p){
            LyaEntity dog=LyaState.active(p);
            if(dog!=null&&dog.level()==event.getEntity().level()&&dog.distanceToSqr(event.getEntity())<=32*32)
                dog.rewardAssist(p,event.getEntity());
        }
    }
    private void protectionXp(net.minecraftforge.event.entity.living.LivingDamageEvent event){
        if(event.getEntity() instanceof ServerPlayer p&&event.getAmount()>0 && !event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_RESISTANCE) && !event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_EFFECTS)
            &&p.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE)
            &&LyaState.now(p)<LyaState.data(p).getLong("LyaProtectionUntil")){
            LyaEntity dog=LyaState.active(p);
            if(dog!=null&&dog.level()==p.level()&&dog.distanceToSqr(p)<=256)
                LyaProgress.activity(p,"Protection",2,60);
        }
    }
    private void serverStarted(net.minecraftforge.event.server.ServerStartedEvent event){
        LyaAdvancementLayout.apply(event.getServer());
    }
    private void datapackSync(net.minecraftforge.event.OnDatapackSyncEvent event){
        LyaAdvancementLayout.apply(event.getPlayerList().getServer());
    }
    private void loginPlayer(PlayerEvent.PlayerLoggedInEvent event){
        if(event.getEntity() instanceof ServerPlayer player)LyaOfflineDeaths.reconcile(player);
    }
    private void clonePlayer(PlayerEvent.Clone event) {
        LyaState.copyOnClone(event.getOriginal(),event.getEntity());
        LyaCharmStorage.clonePlayer(event.getOriginal(),event.getEntity());
    }
}
