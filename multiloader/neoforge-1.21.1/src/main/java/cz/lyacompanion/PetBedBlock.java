package cz.lyacompanion;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

public final class PetBedBlock extends Block {
    private static final VoxelShape SHAPE=Block.box(0,0,0,16,5,16);
    public PetBedBlock(Properties props) { super(props); }
    @Override protected VoxelShape getShape(BlockState state,BlockGetter getter,BlockPos pos,CollisionContext ctx) {
        return SHAPE;
    }
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){
        if(level instanceof ServerLevel l&&placer instanceof ServerPlayer p)PetBedOwners.claim(l,pos,p.getUUID());
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState replacement,boolean moved){
        if(!replacement.is(this)&&level instanceof ServerLevel l)PetBedOwners.remove(l,pos);
        super.onRemove(state,level,pos,replacement,moved);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        if(stack.is(LyaMod.DORMANT_CHARM.get())){
            if(player instanceof ServerPlayer p&&level instanceof ServerLevel l)LyaHome.activate(p,l,pos,hand);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack,state,level,pos,player,hand,hit);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level level,BlockPos pos,Player player,BlockHitResult hit) {
        if(player instanceof ServerPlayer p && level instanceof ServerLevel l) LyaState.setBed(p,l,pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
