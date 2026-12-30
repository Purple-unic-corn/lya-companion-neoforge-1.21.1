package cz.lyacompanion;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;

/** Expiring, non-solid light source. Only placed in air, never replaces terrain. */
public final class LyaLightBlock extends Block {
    public static final IntegerProperty LIGHT=BlockStateProperties.LEVEL;
    public LyaLightBlock(BlockBehaviour.Properties properties){
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIGHT,1));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(LIGHT);}
    @Override protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state,net.minecraft.world.level.BlockGetter level,BlockPos pos,net.minecraft.world.phys.shapes.CollisionContext context){
        return net.minecraft.world.phys.shapes.Shapes.empty();
    }
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.INVISIBLE;}
    @Override protected void tick(BlockState state,ServerLevel level,BlockPos pos,RandomSource random){
        int max=0;
        for(LyaEntity dog:level.getEntitiesOfClass(LyaEntity.class,new AABB(pos).inflate(3), LyaEntity::isAlive)){
            if(pos.equals(dog.lightPosition())) max=Math.max(max,dog.mouthLight());
        }
        if(max<=0) level.removeBlock(pos,false);
        else {
            if(state.getValue(LIGHT)!=max) level.setBlock(pos,state.setValue(LIGHT,max),Block.UPDATE_CLIENTS);
            level.scheduleTick(pos,this,8);
        }
    }
}
