package cz.lyacompanion;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class LyaMod implements ModInitializer {
    public static final String ID = "lyacompanion";
    // Keep platform-neutral access shape compatible with existing source.
    public record Ref<T>(T value){ public T get(){return value;} }
    private static ResourceLocation id(String key){return ResourceLocation.fromNamespaceAndPath(ID,key);}
    private static <T extends Block> Ref<T> block(String key,T value){Registry.register(BuiltInRegistries.BLOCK,id(key),value);return new Ref<>(value);}
    private static <T extends Item> Ref<T> item(String key,T value){Registry.register(BuiltInRegistries.ITEM,id(key),value);return new Ref<>(value);}
    private static <T extends net.minecraft.world.inventory.AbstractContainerMenu> Ref<MenuType<T>> menu(String key,MenuType<T> value){Registry.register(BuiltInRegistries.MENU,id(key),value);return new Ref<>(value);}
    public static final Ref<MenuType<LyaInventoryMenu>> INVENTORY_MENU=menu("lya_inventory",new ExtendedScreenHandlerType<>(LyaInventoryMenu::new,LyaMenuOpenData.CODEC));
    public static final Ref<MenuType<LyaSkillsMenu>> SKILLS_MENU=menu("lya_skills",new ExtendedScreenHandlerType<>(LyaSkillsMenu::new,net.minecraft.network.codec.ByteBufCodecs.BOOL));
    public static final Ref<EntityType<LyaEntity>> LYA=new Ref<>(Registry.register(BuiltInRegistries.ENTITY_TYPE,id("lya"),
        EntityType.Builder.<LyaEntity>of(LyaEntity::new,MobCategory.CREATURE).sized(.75F,1.15F).clientTrackingRange(10).build(ID+":lya")));
    public static final Ref<PetBedBlock> PET_BED=block("pet_bed",new PetBedBlock(BlockBehaviour.Properties.of().strength(.5F).sound(SoundType.WOOL).noOcclusion()));
    public static final Ref<BlockItem> BED_ITEM=item("pet_bed",new BlockItem(PET_BED.get(),new Item.Properties()));
    public static final Ref<PetBowlBlock> PET_BOWL=block("pet_bowl",new PetBowlBlock(BlockBehaviour.Properties.of().strength(.6F).sound(SoundType.METAL).noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));
    public static final Ref<BlockItem> BOWL_ITEM=item("pet_bowl",new BlockItem(PET_BOWL.get(),new Item.Properties()));
    public static final Ref<Item> DORMANT_CHARM=item("dormant_charm",new DormantCharm(new Item.Properties().stacksTo(1)));
    public static final Ref<Item> EGG=item("lya_egg",new LyaEgg(new Item.Properties().stacksTo(1)));
    public static final Ref<Item> SADDLEBAG=item("dog_saddlebag",new LyaBagItem(new Item.Properties().stacksTo(1),12));
    public static final Ref<Item> SADDLEBAG_SMALL=item("dog_saddlebag_small",new LyaBagItem(new Item.Properties().stacksTo(1),4));
    public static final Ref<Item> SADDLEBAG_MEDIUM=item("dog_saddlebag_medium",new LyaBagItem(new Item.Properties().stacksTo(1),8));
    public static final Ref<LyaLightBlock> PET_LIGHT=block("pet_light",new LyaLightBlock(BlockBehaviour.Properties.of().noCollission().noOcclusion().replaceable().noLootTable().strength(-1,3600000).lightLevel(state->state.getValue(LyaLightBlock.LIGHT))));
    public static final Ref<Item> CHARM=item("lya_charm",new LyaCharm(new Item.Properties().stacksTo(1)));
    public static final Ref<CreativeModeTab> TAB=new Ref<>(Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,id("lya"),
        FabricItemGroup.builder().title(Component.translatable("itemGroup.lyacompanion")).icon(()->EGG.get().getDefaultInstance())
            .displayItems((p,out)->{out.accept(EGG.get());out.accept(DORMANT_CHARM.get());out.accept(BED_ITEM.get());out.accept(BOWL_ITEM.get());out.accept(SADDLEBAG_SMALL.get());out.accept(SADDLEBAG_MEDIUM.get());out.accept(SADDLEBAG.get());}).build()));
    @Override public void onInitialize(){
        FabricDefaultAttributeRegistry.register(LYA.get(),LyaEntity.createLyaAttributes());
        PayloadTypeRegistry.playC2S().register(LyaCharmKeyPayload.TYPE,LyaCharmKeyPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(LyaInventoryPayload.TYPE,LyaInventoryPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(LyaInventoryReturnPayload.TYPE,LyaInventoryReturnPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(LyaOrderPayload.TYPE,LyaOrderPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(LyaSearchPayload.TYPE,LyaSearchPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(LyaCharmKeyPayload.TYPE,LyaCharmKeyPayload::handle);
        ServerPlayNetworking.registerGlobalReceiver(LyaInventoryPayload.TYPE,LyaInventoryPayload::handle);
        ServerPlayNetworking.registerGlobalReceiver(LyaInventoryReturnPayload.TYPE,LyaInventoryReturnPayload::handle);
        ServerPlayNetworking.registerGlobalReceiver(LyaOrderPayload.TYPE,LyaOrderPayload::handle);
        ServerPlayNetworking.registerGlobalReceiver(LyaSearchPayload.TYPE,LyaSearchPayload::handle);
        ServerTickEvents.END_SERVER_TICK.register(server->{for(ServerPlayer p:server.getPlayerList().getPlayers())LyaState.tick(p);});
        ServerPlayerEvents.COPY_FROM.register((oldPlayer,newPlayer,alive)->{
            LyaState.copyOnClone(oldPlayer,newPlayer); LyaPlayerData.charm(newPlayer,LyaPlayerData.charm(oldPlayer).copy());
        });
        ServerPlayConnectionEvents.JOIN.register((handler,sender,server)->LyaOfflineDeaths.reconcile(handler.player));
        ServerLivingEntityEvents.AFTER_DEATH.register((entity,source)->{
            if(source.getEntity() instanceof ServerPlayer p){
                LyaEntity dog=LyaState.active(p);
                if(dog!=null&&dog.level()==entity.level()&&dog.distanceToSqr(entity)<=32*32)dog.rewardAssist(p,entity);
            }
        });
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity,source,baseDamage,damage,blocked)->{
            if(entity instanceof ServerPlayer p&&!blocked&&baseDamage>0f
              &&!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_EFFECTS)
              &&!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_RESISTANCE)
              &&p.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE)
              &&LyaState.now(p)<LyaState.data(p).getLong("LyaProtectionUntil")){
                LyaEntity dog=LyaState.active(p);
                if(dog!=null&&dog.level()==p.level()&&dog.distanceToSqr(p)<=256)LyaProgress.activity(p,"Protection",2,60);
            }
        });
        ServerLifecycleEvents.SERVER_STARTED.register(LyaAdvancementLayout::apply);
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server,resources,success)->{if(success)LyaAdvancementLayout.apply(server);});
    }
}
