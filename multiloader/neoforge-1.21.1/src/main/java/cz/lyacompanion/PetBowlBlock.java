package cz.lyacompanion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

public final class PetBowlBlock extends Block {
    public enum Content implements StringRepresentable {
        EMPTY("empty"), WATER("water"), FOOD("food");
        private final String name;
        Content(String name){this.name=name;}
        @Override public String getSerializedName(){return name;}
    }
    public static final EnumProperty<Content> CONTENT=EnumProperty.create("content",Content.class);
    public static final IntegerProperty PORTIONS=IntegerProperty.create("portions",0,4);
    public static final int CAPACITY=4;
    private static final VoxelShape SHAPE=Block.box(2,0,2,14,4,14);
    public PetBowlBlock(Properties props){
        super(props);registerDefaultState(stateDefinition.any().setValue(CONTENT,Content.EMPTY).setValue(PORTIONS,0));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){
        builder.add(CONTENT,PORTIONS);
    }
    @Override protected VoxelShape getShape(BlockState state,BlockGetter getter,BlockPos pos,CollisionContext ctx){return SHAPE;}
    static Content content(BlockState state){
        return state.is(LyaMod.PET_BOWL.get())&&state.getValue(PORTIONS)>0?state.getValue(CONTENT):Content.EMPTY;
    }
    static BlockState filled(BlockState state,Content content,int portions){
        if(portions<=0||content==Content.EMPTY)return state.setValue(CONTENT,Content.EMPTY).setValue(PORTIONS,0);
        return state.setValue(CONTENT,content).setValue(PORTIONS,Math.min(CAPACITY,portions));
    }
    static boolean has(ServerLevel level,BlockPos pos,Content expected){
        return level.hasChunkAt(pos)&&content(level.getBlockState(pos))==expected&&expected!=Content.EMPTY;
    }
    static boolean consume(ServerLevel level,BlockPos pos,Content expected){
        if(!has(level,pos,expected))return false;
        BlockState state=level.getBlockState(pos);
        return level.setBlockAndUpdate(pos,filled(state,expected,state.getValue(PORTIONS)-1));
    }
    static Content supplied(ItemStack stack){
        if(stack.is(Items.POTION)&&stack.getOrDefault(DataComponents.POTION_CONTENTS,PotionContents.EMPTY).is(Potions.WATER))return Content.WATER;
        if(stack.is(ItemTags.WOLF_FOOD))return Content.FOOD;
        return Content.EMPTY;
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        Content addition=supplied(stack);
        if(addition==Content.EMPTY)return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if(player instanceof ServerPlayer p&&level instanceof ServerLevel l)fill(p,l,pos,hand);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }
    static boolean fill(ServerPlayer p,ServerLevel l,BlockPos pos,InteractionHand hand){
        if(p.isSpectator()||!p.isAlive())return false;
        ItemStack stack=p.getItemInHand(hand);
        Content addition=supplied(stack);
        BlockState state=l.getBlockState(pos);
        if(addition==Content.EMPTY||!state.is(LyaMod.PET_BOWL.get()))return false;
        Content existing=content(state);
        if(existing!=Content.EMPTY&&existing!=addition){LyaState.message(p,"bowl_mixed");return false;}
        int count=existing==Content.EMPTY?0:state.getValue(PORTIONS);
        if(count>=CAPACITY){LyaState.message(p,"bowl_full");return false;}
        if(!l.setBlockAndUpdate(pos,filled(state,addition,count+1)))return false;
        if(!p.hasInfiniteMaterials()){
            if(addition==Content.WATER)p.setItemInHand(hand,ItemUtils.createFilledResult(stack,p,new ItemStack(Items.GLASS_BOTTLE)));
            else stack.shrink(1);
        }
        l.playSound(null,pos,addition==Content.WATER?SoundEvents.BOTTLE_EMPTY:SoundEvents.ITEM_PICKUP,SoundSource.BLOCKS,.7F,1F);
        LyaState.message(p,addition==Content.WATER?"bowl_water":"bowl_food",count+1,CAPACITY);
        return true;
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(player instanceof ServerPlayer p&&level instanceof ServerLevel l&&!p.isSpectator()){
            Content current=content(state);
            if(p.isShiftKeyDown()&&current!=Content.EMPTY){
                l.setBlockAndUpdate(pos,filled(state,Content.EMPTY,0));LyaState.message(p,"bowl_emptied");
            }else if(current==Content.EMPTY)LyaState.message(p,"bowl_empty");
            else LyaState.message(p,current==Content.WATER?"bowl_water":"bowl_food",state.getValue(PORTIONS),CAPACITY);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
