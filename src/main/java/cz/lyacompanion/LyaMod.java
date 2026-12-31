package cz.lyacompanion;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.*;
import net.minecraft.server.level.ServerPlayer;

@Mod(LyaMod.ID)
public final class LyaMod {
    public static final String ID = "lyacompanion";
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    public static final DeferredRegister<net.minecraft.world.inventory.MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ID);
    public static final DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<LyaInventoryMenu>> INVENTORY_MENU=MENUS.register("lya_inventory", ()->net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(LyaInventoryMenu::new));
    public static final DeferredHolder<net.minecraft.world.inventory.MenuType<?>,net.minecraft.world.inventory.MenuType<LyaSkillsMenu>> SKILLS_MENU=MENUS.register("lya_skills", ()->net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(LyaSkillsMenu::new));
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS=DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES,ID);
    public static final DeferredHolder<AttachmentType<?>,AttachmentType<ItemStack>> CHARM_EQUIPMENT=ATTACHMENTS.register("charm_equipment",
        () -> AttachmentType.builder(() -> ItemStack.EMPTY).serialize(ItemStack.OPTIONAL_CODEC).copyOnDeath().build());

    public static final DeferredHolder<EntityType<?>, EntityType<LyaEntity>> LYA = ENTITIES.register("lya",
        () -> EntityType.Builder.<LyaEntity>of(LyaEntity::new, MobCategory.CREATURE)
            .sized(0.75F, 1.15F).clientTrackingRange(10).build(ID + ":lya"));

    public static final DeferredBlock<PetBedBlock> PET_BED = BLOCKS.register("pet_bed",
        () -> new PetBedBlock(BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.WOOL).noOcclusion()));
    public static final DeferredItem<BlockItem> BED_ITEM = ITEMS.registerSimpleBlockItem("pet_bed", PET_BED);
    public static final DeferredBlock<PetBowlBlock> PET_BOWL = BLOCKS.register("pet_bowl",
        ()->new PetBowlBlock(BlockBehaviour.Properties.of().strength(.6F).sound(SoundType.METAL).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));
    public static final DeferredItem<BlockItem> BOWL_ITEM=ITEMS.registerSimpleBlockItem("pet_bowl",PET_BOWL);
    public static final DeferredItem<Item> DORMANT_CHARM=ITEMS.register("dormant_charm",()->new DormantCharm(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> EGG = ITEMS.register("lya_egg", () -> new LyaEgg(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> SADDLEBAG = ITEMS.register("dog_saddlebag", ()->new LyaBagItem(new Item.Properties().stacksTo(1),12));
    public static final DeferredItem<Item> SADDLEBAG_SMALL = ITEMS.register("dog_saddlebag_small", ()->new LyaBagItem(new Item.Properties().stacksTo(1),4));
    public static final DeferredItem<Item> SADDLEBAG_MEDIUM = ITEMS.register("dog_saddlebag_medium", ()->new LyaBagItem(new Item.Properties().stacksTo(1),8));
    public static final DeferredBlock<LyaLightBlock> PET_LIGHT=BLOCKS.register("pet_light",()->new LyaLightBlock(BlockBehaviour.Properties.of().noCollission().noOcclusion().replaceable().noLootTable().strength(-1,3600000).lightLevel(state->state.getValue(LyaLightBlock.LIGHT))));
    public static final DeferredItem<Item> CHARM = ITEMS.register("lya_charm", () -> new LyaCharm(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("lya",
        () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.lyacompanion"))
            .icon(() -> EGG.get().getDefaultInstance()).displayItems((p,out) -> {
                out.accept(EGG.get()); out.accept(DORMANT_CHARM.get()); out.accept(BED_ITEM.get()); out.accept(BOWL_ITEM.get()); out.accept(SADDLEBAG_SMALL.get()); out.accept(SADDLEBAG_MEDIUM.get()); out.accept(SADDLEBAG.get());
            }).build());

    public LyaMod(IEventBus bus) {
        ENTITIES.register(bus); BLOCKS.register(bus); ITEMS.register(bus); TABS.register(bus); ATTACHMENTS.register(bus); MENUS.register(bus);
        bus.addListener(this::attributes);
        bus.addListener(this::payloads);
        NeoForge.EVENT_BUS.addListener(this::tickPlayer);
        NeoForge.EVENT_BUS.addListener(this::clonePlayer);
        NeoForge.EVENT_BUS.addListener(this::loginPlayer);
        NeoForge.EVENT_BUS.addListener(this::assist);
        NeoForge.EVENT_BUS.addListener(this::protectionXp);
        NeoForge.EVENT_BUS.addListener(this::serverStarted);
        NeoForge.EVENT_BUS.addListener(this::datapackSync);
    }

    private void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("11").playToServer(LyaCharmKeyPayload.TYPE,LyaCharmKeyPayload.CODEC,LyaCharmKeyPayload::handle)
            .playToServer(LyaInventoryPayload.TYPE,LyaInventoryPayload.CODEC,LyaInventoryPayload::handle)
            .playToServer(LyaInventoryReturnPayload.TYPE,LyaInventoryReturnPayload.CODEC,LyaInventoryReturnPayload::handle)
            .playToServer(LyaOrderPayload.TYPE,LyaOrderPayload.CODEC,LyaOrderPayload::handle)
            .playToServer(LyaSearchPayload.TYPE,LyaSearchPayload.CODEC,LyaSearchPayload::handle);
    }
    private void attributes(EntityAttributeCreationEvent event) {
        event.put(LYA.get(), LyaEntity.createLyaAttributes().build());
    }
    private void tickPlayer(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) LyaState.tick(player);
    }
    private void assist(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event){
        if(event.getSource().getEntity() instanceof ServerPlayer p){
            LyaEntity dog=LyaState.active(p);
            if(dog!=null&&dog.level()==event.getEntity().level()&&dog.distanceToSqr(event.getEntity())<=32*32)
                dog.rewardAssist(p,event.getEntity());
        }
    }
    private void protectionXp(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event){
        if(event.getEntity() instanceof ServerPlayer p&&event.getReduction(net.neoforged.neoforge.common.damagesource.DamageContainer.Reduction.MOB_EFFECTS)>0
            &&p.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE)
            &&LyaState.now(p)<LyaState.data(p).getLong("LyaProtectionUntil")){
            LyaEntity dog=LyaState.active(p);
            if(dog!=null&&dog.level()==p.level()&&dog.distanceToSqr(p)<=256)
                LyaProgress.activity(p,"Protection",2,60);
        }
    }
    private void serverStarted(net.neoforged.neoforge.event.server.ServerStartedEvent event){
        LyaAdvancementLayout.apply(event.getServer());
    }
    private void datapackSync(net.neoforged.neoforge.event.OnDatapackSyncEvent event){
        LyaAdvancementLayout.apply(event.getPlayerList().getServer());
    }
    private void loginPlayer(PlayerEvent.PlayerLoggedInEvent event){
        if(event.getEntity() instanceof ServerPlayer player)LyaOfflineDeaths.reconcile(player);
    }
    private void clonePlayer(PlayerEvent.Clone event) {
        LyaState.copyOnClone(event.getOriginal(),event.getEntity());
    }
}
